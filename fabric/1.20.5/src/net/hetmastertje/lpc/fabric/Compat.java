package net.hetmastertje.lpc.fabric;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** What differs between Minecraft versions: 1.20.5 to 1.21.8. */
public final class Compat {

	public static final ResourceKey<ChatType> CHAT = ResourceKey.create(Registries.CHAT_TYPE, ResourceLocation.tryParse("lpc:chat"));

	private Compat() {
	}

	static Component read(String json) {
		return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
	}

	static String write(Component text) {
		return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text).getOrThrow().toString();
	}

	static String world(ServerPlayer player) {
		return player.serverLevel().dimension().location().getPath();
	}

	static boolean isOp(ServerPlayer player) {
		return player.serverLevel().getServer().getPlayerList().isOp(player.getGameProfile());
	}

	static void send(ServerPlayer to, Component text) {
		to.sendSystemMessage(text, false);
	}
}
