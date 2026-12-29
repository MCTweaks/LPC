package net.hetmastertje.lpc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.minimessage.tag.standard.StandardTags;

import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Legacy codes and MiniMessage tags mixed in one text: the codes become tags, then MiniMessage reads it all. */
final class Colors {

	private static final MiniMessage FORMAT = MiniMessage.miniMessage();

	// What a player may use: nothing that runs commands, opens links or hides text behind a hover.
	private static final MiniMessage CHAT = MiniMessage.builder().tags(TagResolver.resolver(
			StandardTags.color(), StandardTags.decorations(), StandardTags.gradient(), StandardTags.rainbow(),
			StandardTags.transition(), StandardTags.reset(),
			Placeholder.unparsed("lpc_lt", "<"), Placeholder.unparsed("lpc_bs", "\\"))).build();

	private static final Pattern SPIGOT_HEX = Pattern.compile("[&§][xX]((?:[&§][0-9a-fA-F]){6})");
	private static final Pattern HEX = Pattern.compile("[&§]#([0-9a-fA-F]{6})");
	private static final Pattern CODE = Pattern.compile("[&§]([0-9a-fk-orA-FK-OR])");
	private static final String CODES = "0123456789abcdefklmnor";
	private static final String[] TAGS = {"black", "dark_blue", "dark_green", "dark_aqua", "dark_red", "dark_purple",
			"gold", "gray", "dark_gray", "blue", "green", "aqua", "red", "light_purple", "yellow", "white",
			"obfuscated", "bold", "strikethrough", "underlined", "italic", "reset"};

	private Colors() {
	}

	static Component format(String text, TagResolver... values) {
		return FORMAT.deserialize(dropSections(codesToTags(hexToTags(text))), values);
	}

	/** A player's message: what they may not use is removed (codes) or shown as typed (tags). */
	static Component message(String text, boolean codes, boolean rgb, boolean tags) {
		if (!tags) text = text.replace("\\", "<lpc_bs>").replaceAll("<(?!lpc_bs>)", "<lpc_lt>");
		text = rgb ? hexToTags(text) : HEX.matcher(SPIGOT_HEX.matcher(text).replaceAll("")).replaceAll("");
		text = codes ? codesToTags(text) : CODE.matcher(text).replaceAll("");
		return CHAT.deserialize(dropSections(text));
	}

	// A legacy color also ends bold, italic, ..., which is what <reset> does.
	private static String hexToTags(String text) {
		text = replace(SPIGOT_HEX, text, m -> "<reset><#" + m.group(1).replaceAll("[&§]", "") + ">");
		return HEX.matcher(text).replaceAll("<reset><#$1>");
	}

	private static String codesToTags(String text) {
		return replace(CODE, text, m -> {
			int index = CODES.indexOf(Character.toLowerCase(m.group(1).charAt(0)));
			return (index < 16 ? "<reset><" : "<") + TAGS[index] + ">";
		});
	}

	// Matcher.replaceAll(Function) isn't in Java 8
	private static String replace(Pattern pattern, String text, Function<Matcher, String> replacement) {
		Matcher matcher = pattern.matcher(text);
		StringBuffer out = new StringBuffer();
		while (matcher.find()) matcher.appendReplacement(out, replacement.apply(matcher));
		return matcher.appendTail(out).toString();
	}

	// MiniMessage throws on section signs, and one left over here means nothing.
	private static String dropSections(String text) {
		return text.replace("§", "");
	}
}
