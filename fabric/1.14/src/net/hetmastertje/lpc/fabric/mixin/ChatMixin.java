package net.hetmastertje.lpc.fabric.mixin;

import net.hetmastertje.lpc.fabric.Game;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class ChatMixin {

	@Shadow
	public ServerPlayer player;

	@ModifyArg(method = "handleChat", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastMessage(Lnet/minecraft/network/chat/Component;Z)V"), index = 0)
	private Component lpc$format(Component line) {
		return Game.chat(player, line);
	}
}
