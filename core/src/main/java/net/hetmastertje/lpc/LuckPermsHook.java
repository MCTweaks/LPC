package net.hetmastertje.lpc;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import net.luckperms.api.util.Tristate;

import java.util.UUID;

/** The only class that touches LuckPerms, so it is never loaded on a server without it. */
final class LuckPermsHook {

	private LuckPermsHook() {
	}

	private static User user(UUID player) {
		try {
			return LuckPermsProvider.get().getUserManager().getUser(player);
		} catch (IllegalStateException e) {
			return null; // LuckPerms is still starting, or failed to
		}
	}

	static Meta meta(UUID player) {
		User user = user(player);
		if (user == null) return Meta.NONE;
		CachedMetaData data = user.getCachedData().getMetaData();
		String group = data.getPrimaryGroup();
		return new Meta(group != null ? group : user.getPrimaryGroup(), data.getPrefix(), data.getSuffix(),
				data.getPrefixes(), data.getSuffixes(), data.getMetaValue("username-color"), data.getMetaValue("message-color"));
	}

	/** Null when LuckPerms has no answer for this permission. */
	static Boolean permission(UUID player, String node) {
		User user = user(player);
		Tristate value = user == null ? Tristate.UNDEFINED : user.getCachedData().getPermissionData().checkPermission(node);
		return value == Tristate.UNDEFINED ? null : value.asBoolean();
	}
}
