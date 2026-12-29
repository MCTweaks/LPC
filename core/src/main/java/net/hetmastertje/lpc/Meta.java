package net.hetmastertje.lpc;

import java.util.Map;

/** What LuckPerms knows about a player; the prefixes and suffixes are sorted by weight, highest first. */
record Meta(String group, String prefix, String suffix, Map<Integer, String> prefixes, Map<Integer, String> suffixes,
			String usernameColor, String messageColor) {

	static final Meta NONE = new Meta("default", null, null, Map.of(), Map.of(), null, null);
}
