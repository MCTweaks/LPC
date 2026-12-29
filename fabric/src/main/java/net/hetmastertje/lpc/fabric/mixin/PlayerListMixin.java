package net.hetmastertje.lpc.fabric.mixin;

import net.hetmastertje.lpc.fabric.Compat;
import net.hetmastertje.lpc.fabric.LpcMod;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

/**
 * Public chat only (/say, /me and /msg take another way). The message keeps its signature and sender and goes out with the
 * formatted line as its text, so other mods still see a normal chat message with what the player typed.
 */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {

	private static final String CHAT = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V";
	private static final String SEND = "Lnet/minecraft/server/players/PlayerList;broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V";

	@ModifyArg(method = CHAT, at = @At(value = "INVOKE", target = SEND), index = 0)
	private PlayerChatMessage lpc$format(PlayerChatMessage message, Predicate<ServerPlayer> filtered, ServerPlayer sender, ChatType.Bound type) {
		return message.withUnsignedContent(LpcMod.chat(sender, message.decoratedContent().getString()));
	}

	/** Our own chat type is just the text: vanilla's puts the name in front. */
	@ModifyArg(method = CHAT, at = @At(value = "INVOKE", target = SEND), index = 3)
	private ChatType.Bound lpc$type(PlayerChatMessage message, Predicate<ServerPlayer> filtered, ServerPlayer sender, ChatType.Bound type) {
		return ChatType.bind(Compat.CHAT, sender);
	}
}
