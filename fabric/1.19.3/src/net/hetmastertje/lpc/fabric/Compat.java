package net.hetmastertje.lpc.fabric;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** What differs between Minecraft versions: 1.19.3 to 1.20.4. */
public final class Compat {

	public static final ResourceKey<ChatType> CHAT = ResourceKey.create(Registries.CHAT_TYPE, new ResourceLocation("lpc", "chat"));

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
