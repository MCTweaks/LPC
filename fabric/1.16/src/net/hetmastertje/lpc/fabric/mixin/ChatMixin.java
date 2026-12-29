package net.hetmastertje.lpc.fabric.mixin;

import net.hetmastertje.lpc.fabric.Game;
import net.hetmastertje.lpc.fabric.LpcMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Function;

/** The method that sends chat isn't the same one in every version, so this looks in all of them. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ChatMixin {

	private static final String TO_ALL = "Lnet/minecraft/server/players/PlayerList;broadcastMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/ChatType;Ljava/util/UUID;)V";
	private static final String TO_EACH = "Lnet/minecraft/server/players/PlayerList;broadcastMessage(Lnet/minecraft/network/chat/Component;Ljava/util/function/Function;Lnet/minecraft/network/chat/ChatType;Ljava/util/UUID;)V";

	@Shadow
	public ServerPlayer player;

	/** Chat before 1.17. */
	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = TO_ALL), index = 0)
	private Component lpc$format(Component line) {
		return Game.chat(player, line);
	}

	/** From 1.17 on: this one goes to the console... */
	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = TO_EACH), index = 0, require = 0)
	private Component lpc$formatLog(Component line) {
		return Game.chat(player, line);
	}

	/** ...and this one, with or without the words Mojang filters, to each player. */
	@ModifyArg(method = "*", at = @At(value = "INVOKE", target = TO_EACH), index = 1, require = 0)
	private Function<ServerPlayer, Component> lpc$formatEach(Function<ServerPlayer, Component> lines) {
		return LpcMod.once(lines, line -> Game.chat(player, line));
	}
}
