package net.hetmastertje.lpc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class LpcTest {

	@TempDir
	Path folder;

	private static String plain(Component c) {
		return PlainTextComponentSerializer.plainText().serialize(c);
	}

	/** With &codes and &#hex, so colors can be compared as text. */
	private static String codes(Component c) {
		return LegacyComponentSerializer.builder().character('&').hexColors().build().serialize(c);
	}

	private Lpc lpc(String config) throws Exception {
		Files.writeString(folder.resolve("config.yml"), config);
		return Lpc.json(folder, 3465, false, (message, error) -> { });
	}

	private static Meta meta(String group, String prefix, String messageColor) {
		return new Meta(group, prefix, null, Map.of(), Map.of(), null, messageColor);
	}

	private static Component line(Lpc lpc, Meta meta, String message) {
		return lpc.line(meta, "Steve", Component.text("Steve"), "overworld", Component.text(message), s -> s);
	}

	@Test
	void everyColorNotationInAFormat() {
		assertEquals("&cHi", codes(Colors.format("&cHi")));
		assertEquals("&cHi", codes(Colors.format("§cHi")));
		assertEquals("&cHi", codes(Colors.format("<red>Hi")));
		for (String hex : new String[]{"&#adf3fd", "&x&a&d&f&3&f&d", "§x§A§D§F§3§F§D", "<#ADF3FD>"}) {
			assertEquals("&#adf3fdHi", codes(Colors.format(hex + "Hi")));
		}
		assertEquals("Tom & Jerry 5 <3", plain(Colors.format("Tom & Jerry §z5 <3").replaceText(b -> b.matchLiteral("z5").replacement("5"))));
	}

	@Test
	void messagePermissions() {
		String all = "&ca&#112233b<red>c";
		assertEquals("ab<red>c", codes(Colors.message(all, false, false, false)));
		assertEquals("&cab<red>c", codes(Colors.message(all, true, false, false)));
		assertEquals("a&#112233b<red>c", codes(Colors.message(all, false, true, false)));
		assertEquals("ab&cc", codes(Colors.message(all, false, false, true)));
		// a section sign is no way round the permissions
		assertEquals("abc", codes(Colors.message("§ca§x§1§1§2§2§3§3b§#112233c", false, false, false)));
	}

	@Test
	void playersCantSmuggleTags() {
		for (String typed : new String[]{"<red>x", "\\<red>x", "\\\\<red>x", "</red>", "a\\", "<lpc_lt>", "<lpc_bs>", "<<red>>", "<gradient:red:blue>x</gradient>"}) {
			String shown = plain(Colors.message(typed, false, false, false));
			if (!typed.contains("lpc_bs")) assertEquals(typed, shown);
		}
		String click = "<click:run_command:'/op me'><hover:show_text:x>hi</hover></click>";
		Component c = Colors.message(click, true, true, true);
		assertEquals(click, plain(c));
		assertNull(c.clickEvent());
	}

	@Test
	void gradientAndRainbow() {
		String s = codes(Colors.message("<gradient:#ff0000:#0000ff>abc</gradient><rainbow>xyz", false, false, true));
		assertEquals("&#ff0000a&#800080b&#0000ffc&#ff0000x&#00ff00y&#0000ffz", s);
	}

	@Test
	void gradientAroundThePlayersMessage() throws Exception {
		Component c = line(lpc("chat-format: '<gradient:#ff0000:#0000ff>{name}{message}</gradient>'"), Meta.NONE, "<b>x");
		assertEquals("Steve<b>x", plain(c));
		assertTrue(codes(c).startsWith("&#ff0000S") && codes(c).endsWith("&#0000ffx"), codes(c));
	}

	@Test
	void colorBeforeTheMessageCarriesIntoIt() throws Exception {
		Lpc lpc = lpc("chat-format: '{prefix}{name}&r: {message-color}{message}'");
		assertEquals("&#112233[VIP] Steve&r: &ahi", codes(line(lpc, meta("vip", "&#112233[VIP] ", "&a"), "hi")));
	}

	@Test
	void groupFormatsAndBrokenConfig() throws Exception {
		Lpc lpc = lpc("chat-format: 'd {message}'\ngroup-formats:\n  admin: 'A {message}'\n  7: 'seven {message}'");
		assertEquals("d hi", plain(line(lpc, Meta.NONE, "hi")));
		assertEquals("A hi", plain(line(lpc, meta("admin", null, null), "hi")));
		assertEquals("seven hi", plain(line(lpc, meta("7", null, null), "hi")));
		Files.writeString(folder.resolve("config.yml"), "chat-format: \"oops");
		assertFalse(lpc.reload());
		assertEquals("d hi", plain(line(lpc, Meta.NONE, "hi")));
	}

	@Test
	void bundledConfigIsWrittenAndRead() {
		Lpc lpc = Lpc.json(folder.resolve("new"), 3465, false, (message, error) -> { });
		assertTrue(Files.exists(folder.resolve("new/config.yml")));
		String json = lpc.chat(UUID.randomUUID(), "Steve", "{\"text\":\"Steve\"}", "world", "hi", node -> false, s -> s);
		assertEquals("Steve: hi", lpc.toNative(json, x -> { throw new IllegalArgumentException(); }, s -> s));
	}

	@Test
	void sectionSignsForOldServers() throws Exception {
		Files.writeString(folder.resolve("config.yml"), "chat-format: '<gradient:#ff0000:#0000ff>ab</gradient> {displayname}&r: &l{message}'");
		String[] expected = {"§x§f§f§0§0§0§0a§x§0§0§0§0§f§fb§r §cNick§r: §lhi 100%", "§4a§1b§r §cNick§r: §lhi 100%"};
		for (boolean hex : new boolean[]{true, false}) {
			String line = Lpc.legacy(folder, hex, false, (message, error) -> { })
					.chat(UUID.randomUUID(), "Steve", "§cNick", "world", "hi 100%", node -> false, s -> s);
			assertEquals(expected[hex ? 0 : 1], line);
		}
	}
}
