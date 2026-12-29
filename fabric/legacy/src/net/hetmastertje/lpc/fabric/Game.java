package net.hetmastertje.lpc.fabric;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;

/** What changed with 1.19: before it. Needs no Fabric API, CommandsMixin adds the command. */
public final class Game {

	private Game() {
	}

	static void init() {
	}

	static Component literal(String text) {
		return new TextComponent(text);
	}

	static void send(CommandSourceStack to, Component text) {
		to.sendSuccess(text, false);
	}

	/** Our line for the game's own "{@literal <name> message}"; any other text (someone left, another mod's chat) stays as it is. */
	public static Component chat(ServerPlayer player, Component line) {
		if (!(line instanceof TranslatableComponent)) return line;
		TranslatableComponent chat = (TranslatableComponent) line;
		if (!"chat.type.text".equals(chat.getKey()) || chat.getArgs().length != 2) return line;
		Object message = chat.getArgs()[1];
		return LpcMod.chat(player, message instanceof Component ? ((Component) message).getString() : String.valueOf(message));
	}
}
