package net.hetmastertje.lpc.fabric;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

/** As modern's: only commands answer in another way. */
final class Game {

	private Game() {
	}

	static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> LpcMod.register(dispatcher));
	}

	static Component literal(String text) {
		return Component.literal(text);
	}

	static void send(CommandSourceStack to, Component text) {
		to.sendSuccess(text, false);
	}
}
