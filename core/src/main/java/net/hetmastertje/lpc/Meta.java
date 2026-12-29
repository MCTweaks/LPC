package net.hetmastertje.lpc;

import java.util.Collections;
import java.util.Map;

/** What LuckPerms knows about a player; the prefixes and suffixes are sorted by weight, highest first. */
final class Meta {

	static final Meta NONE = new Meta("default", null, null, Collections.emptyMap(), Collections.emptyMap(), null, null);

	final String group;
	final String prefix;
	final String suffix;
	final Map<Integer, String> prefixes;
	final Map<Integer, String> suffixes;
	final String usernameColor;
	final String messageColor;

	Meta(String group, String prefix, String suffix, Map<Integer, String> prefixes, Map<Integer, String> suffixes,
		 String usernameColor, String messageColor) {
		this.group = group;
		this.prefix = prefix;
		this.suffix = suffix;
		this.prefixes = prefixes;
		this.suffixes = suffixes;
		this.usernameColor = usernameColor;
		this.messageColor = messageColor;
	}
}
