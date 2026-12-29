package net.hetmastertje.lpc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.json.JSONOptions;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Everything the platforms share, in Java 8 for the oldest servers. Texts come in and go out as strings, either JSON or
 * with section signs: the text library in here is our own relocated copy, so its classes mean nothing to the server.
 */
public final class Lpc {

	private static final class Settings {

		static final Settings DEFAULT = new Settings("{prefix}{name}&r: {message}", Collections.emptyMap(),
				"&7Chat has been cleared by a staff member.");

		final String chatFormat;
		final Map<String, String> groupFormats;
		final String clearMessage;

		Settings(String chatFormat, Map<String, String> groupFormats, String clearMessage) {
			this.chatFormat = chatFormat;
			this.groupFormats = groupFormats;
			this.clearMessage = clearMessage;
		}
	}

	private final ComponentSerializer<Component, ? extends Component, String> serializer;
	private final Path file;
	private final boolean luckPerms;
	private final BiConsumer<String, Throwable> log;
	private volatile Settings settings = Settings.DEFAULT;
	private volatile boolean warned;

	private Lpc(ComponentSerializer<Component, ? extends Component, String> serializer, Path folder, boolean luckPerms,
				BiConsumer<String, Throwable> log) {
		this.serializer = serializer;
		this.file = folder.resolve("config.yml");
		this.luckPerms = luckPerms;
		this.log = log;
		reload();
		log.accept(luckPerms ? "LuckPerms found: using its prefixes, suffixes and permissions."
				: "LuckPerms not found: no prefixes or suffixes.", null);
	}

	/**
	 * With texts as JSON.
	 *
	 * @param dataVersion Minecraft's own version number: click and hover events are written differently per version
	 * @param log         a message, and what went wrong or null
	 */
	public static Lpc json(Path folder, int dataVersion, boolean luckPerms, BiConsumer<String, Throwable> log) {
		return new Lpc(GsonComponentSerializer.builder().options(JSONOptions.byDataVersion().at(dataVersion)).build(),
				folder, luckPerms, log);
	}

	/**
	 * With texts as section sign codes: no click and hover.
	 *
	 * @param hex false before Minecraft 1.16: every color becomes the nearest of the 16 old ones
	 */
	public static Lpc legacy(Path folder, boolean hex, boolean luckPerms, BiConsumer<String, Throwable> log) {
		LegacyComponentSerializer.Builder builder = LegacyComponentSerializer.builder().character('§');
		return new Lpc((hex ? builder.hexColors().useUnusualXRepeatedCharacterHexFormat() : builder).build(), folder, luckPerms, log);
	}

	/** False when config.yml can't be read; the settings then stay as they were. */
	public boolean reload() {
		try {
			if (Files.notExists(file)) {
				Files.createDirectories(file.getParent());
				try (InputStream bundled = Lpc.class.getResourceAsStream("config.yml")) {
					Files.copy(bundled, file);
				}
			}
			try (Reader reader = Files.newBufferedReader(file)) {
				Map<?, ?> yaml = new Yaml(new SafeConstructor(new LoaderOptions())).load(reader);
				if (yaml == null) yaml = Collections.emptyMap();
				Map<String, String> groups = new HashMap<>();
				if (yaml.get("group-formats") instanceof Map) {
					((Map<?, ?>) yaml.get("group-formats")).forEach((group, format) -> {
						if (format != null) groups.put(String.valueOf(group), format.toString());
					});
				}
				settings = new Settings(string(yaml, "chat-format", Settings.DEFAULT.chatFormat), groups,
						string(yaml, "clear-chat-message", Settings.DEFAULT.clearMessage));
			}
			return true;
		} catch (IOException | RuntimeException e) {
			log.accept("Could not read " + file + ", keeping the settings from before", e);
			return false;
		}
	}

	private static String string(Map<?, ?> yaml, String key, String fallback) {
		Object value = yaml.get(key);
		return value == null ? fallback : value.toString();
	}

	public String clearMessage() {
		return text(settings.clearMessage);
	}

	/** Colors a text. */
	public String text(String text) {
		return serializer.serialize(Colors.format(text));
	}

	/** What LuckPerms says about a permission, null when it isn't installed or has no answer. */
	public Boolean permission(UUID player, String node) {
		return luckPerms ? LuckPermsHook.permission(player, node) : null;
	}

	private Meta meta(UUID player) {
		return luckPerms ? LuckPermsHook.meta(player) : Meta.NONE;
	}

	/**
	 * The whole chat line.
	 *
	 * @param displayName  in the same form as the texts that come out
	 * @param placeholders fills in another plugin's placeholders, before anything the player typed is in the text
	 */
	public String chat(UUID id, String name, String displayName, String world, String message,
					   Predicate<String> permission, UnaryOperator<String> placeholders) {
		return serializer.serialize(line(meta(id), name, serializer.deserialize(displayName), world, Colors.message(message,
				permission.test("lpc.colorcodes"), permission.test("lpc.rgbcodes"), permission.test("lpc.minimessage")), placeholders));
	}

	Component line(Meta meta, String name, Component displayName, String world, Component message, UnaryOperator<String> placeholders) {
		Settings settings = this.settings;
		String format = settings.groupFormats.getOrDefault(meta.group, settings.chatFormat)
				.replace("{prefix}", orEmpty(meta.prefix))
				.replace("{suffix}", orEmpty(meta.suffix))
				.replace("{prefixes}", String.join("", meta.prefixes.values()))
				.replace("{suffixes}", String.join("", meta.suffixes.values()))
				.replace("{username-color}", orEmpty(meta.usernameColor))
				.replace("{message-color}", orEmpty(meta.messageColor))
				// a name and a world have no characters that mean something in a tag, so "/msg {name}" in a click works too
				.replace("{name}", name)
				.replace("{world}", world);
		// The rest goes in as finished pieces: never read as tags, but still colored by a gradient around them.
		return Colors.format(placeholders.apply(format)
						.replace("{displayname}", "<lpc_displayname>")
						.replace("{message}", "<lpc_message>"),
				Placeholder.component("lpc_displayname", displayName), Placeholder.component("lpc_message", message));
	}

	private static String orEmpty(String value) {
		return value == null ? "" : value;
	}

	/** Without colors. */
	public String plain(String text) {
		return PlainTextComponentSerializer.plainText().serialize(serializer.deserialize(text));
	}

	/** Turns our JSON into the server's own text; plain text when this Minecraft version doesn't know something in it. */
	public <T> T toNative(String json, Function<String, T> read, Function<String, T> literal) {
		try {
			return read.apply(json);
		} catch (RuntimeException e) {
			if (!warned) {
				warned = true;
				log.accept("This Minecraft version can't show " + json + " (a sprite before 1.21.9?), sending it without colors", e);
			}
			return literal.apply(plain(json));
		}
	}

	/** The lines of /lpc debug, for {@link #text}. */
	public List<String> debug(UUID id, String name, Predicate<String> permission) {
		Meta meta = meta(id);
		List<String> lines = new ArrayList<>();
		lines.add("&6&lLPC Debug: &f" + name);
		lines.add("&7LuckPerms: " + (luckPerms ? "&ahooked" : "&cnot found"));
		lines.add("&7Primary Group: &f" + meta.group);
		lines.add("&7Prefix: &f" + orNone(meta.prefix));
		lines.add("&7Suffix: &f" + orNone(meta.suffix));
		lines.add("&7All Prefixes (by weight):");
		meta.prefixes.forEach((weight, prefix) -> lines.add("  &7[" + weight + "] &f" + prefix));
		lines.add("&7All Suffixes (by weight):");
		meta.suffixes.forEach((weight, suffix) -> lines.add("  &7[" + weight + "] &f" + suffix));
		lines.add("&7Username-color: &f" + orNone(meta.usernameColor));
		lines.add("&7Message-color: &f" + orNone(meta.messageColor));
		lines.add("&7Group format: &f" + (settings.groupFormats.containsKey(meta.group)
				? "group-formats." + meta.group : "chat-format (default)"));
		for (String node : Arrays.asList("lpc.colorcodes", "lpc.rgbcodes", "lpc.minimessage")) {
			lines.add("&7Has " + node + ": &f" + permission.test(node));
		}
		return lines;
	}

	private static String orNone(String value) {
		return value == null ? "&cnone" : value;
	}
}
