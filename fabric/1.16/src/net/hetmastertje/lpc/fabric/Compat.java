package net.hetmastertje.lpc.fabric;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** What differs between Minecraft versions: 1.16 to 1.18.2. */
public final class Compat {

	private Compat() {
	}

	static Component read(String json) {
		return Component.Serializer.fromJson(json);
	}

	static String write(Component text) {
		return Component.Serializer.toJson(text);
	}

	static String world(ServerPlayer player) {
		return player.getCommandSenderWorld().dimension().location().getPath();
	}

	static boolean isOp(ServerPlayer player) {
		return player.getServer().getPlayerList().isOp(player.getGameProfile());
	}

	static void send(ServerPlayer to, Component text) {
		to.displayClientMessage(text, false);
	}
}
