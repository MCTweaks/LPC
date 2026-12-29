package net.hetmastertje.lpc.fabric;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** What differs between Minecraft versions: 1.20.1 to 1.20.4. */
public final class Compat {

	public static final ResourceKey<ChatType> CHAT = ResourceKey.create(Registries.CHAT_TYPE, ResourceLocation.tryParse("lpc:chat"));

	private Compat() {
	}

	static Component read(String json) {
		return Component.Serializer.fromJson(json);
	}

	static String write(Component text) {
		return Component.Serializer.toJson(text);
	}

	static String world(ServerPlayer player) {
		return player.serverLevel().dimension().location().getPath();
	}

	static boolean isOp(ServerPlayer player) {
		return player.serverLevel().getServer().getPlayerList().isOp(player.getGameProfile());
	}
}
