package net.hetmastertje.lpc.fabric.mixin;

import net.hetmastertje.lpc.fabric.Compat;
import net.hetmastertje.lpc.fabric.LpcMod;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** As signed's PlayerListMixin. Not in PlayerList here: in 1.19 /say and /me take the same way through it. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ChatMixin {

	private static final String CHAT = "broadcastChatMessage(Lnet/minecraft/server/network/FilteredText;)V";
	private static final String SEND = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/server/network/FilteredText;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/resources/ResourceKey;)V";

	@Shadow
	public ServerPlayer player;

	@ModifyArg(method = CHAT, at = @At(value = "INVOKE", target = SEND), index = 0)
	private FilteredText<PlayerChatMessage> lpc$format(FilteredText<PlayerChatMessage> message) {
		return message.map(this::lpc$line);
	}

	private PlayerChatMessage lpc$line(PlayerChatMessage message) {
		return message.withUnsignedContent(LpcMod.chat(player, message.serverContent().getString()));
	}

	/** Our own chat type is just the text: vanilla's puts the name in front. */
	@ModifyArg(method = CHAT, at = @At(value = "INVOKE", target = SEND), index = 2)
	private ResourceKey<ChatType> lpc$type(ResourceKey<ChatType> type) {
		return Compat.CHAT;
	}
}
