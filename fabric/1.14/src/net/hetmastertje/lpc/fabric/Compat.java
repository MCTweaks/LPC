package net.hetmastertje.lpc.fabric;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.level.dimension.DimensionType;

/** What differs between Minecraft versions: 1.14 to 1.15.2. */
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
		return DimensionType.getName(player.dimension).getPath();
	}

	static boolean isOp(ServerPlayer player) {
		return player.getServer().getPlayerList().isOp(player.getGameProfile());
	}

	static void send(ServerPlayer to, Component text) {
		to.displayClientMessage(text, false);
	}
}
