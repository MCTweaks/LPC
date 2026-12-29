package net.hetmastertje.lpc.fabric;

import com.google.gson.JsonParser;
import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.hetmastertje.lpc.Lpc;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;

public final class LpcMod implements ModInitializer {

	private static Lpc lpc;

	@Override
	public void onInitialize() {
		FabricLoader loader = FabricLoader.getInstance();
		Logger logger = LoggerFactory.getLogger("LPC");
		lpc = Lpc.json(loader.getConfigDir().resolve("lpc"), dataVersion(), loader.isModLoaded("luckperms"), (message, error) -> {
			if (error == null) logger.info(message);
			else logger.error(message, error);
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> dispatcher.register(Commands.literal("lpc")
				.then(Commands.literal("reload").executes(only("lpc.reload", context -> {
					send(context.getSource(), lpc.reload() ? "&aLPC has been reloaded." : "&cconfig.yml has a mistake, see the console.");
					return 1;
				})))
				.then(Commands.literal("clear").executes(only("lpc.clearchat", context -> {
					PlayerList players = context.getSource().getServer().getPlayerList();
					for (ServerPlayer player : players.getPlayers()) {
						for (int i = 0; i < 100; i++) player.sendSystemMessage(Component.empty(), false);
					}
					players.broadcastSystemMessage(component(lpc.clearMessage()), false);
					return 1;
				})))
				.then(Commands.literal("debug")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(only("lpc.debug", context -> {
									ServerPlayer target = EntityArgument.getPlayer(context, "player");
									lpc.debug(target.getUUID(), target.getScoreboardName(), node -> has(target, node))
											.forEach(line -> send(context.getSource(), line));
									return 1;
								}))))));
	}

	/** From the file inside Minecraft: the methods that return it aren't the same in every version. */
	private static int dataVersion() {
		try (Reader reader = new InputStreamReader(CommandSourceStack.class.getResourceAsStream("/version.json"))) {
			return JsonParser.parseReader(reader).getAsJsonObject().get("world_version").getAsInt();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/**
	 * The console and command blocks may do everything. Checked when the command runs, not with requires():
	 * from 26.4 on that only takes the game's own kind of permission check.
	 */
	private static Command<CommandSourceStack> only(String node, Command<CommandSourceStack> command) {
		return context -> {
			ServerPlayer player = context.getSource().getPlayer();
			if (player == null || has(player, node)) return command.run(context);
			send(context.getSource(), "&cYou don't have permission to do that.");
			return 0;
		};
	}

	/** LuckPerms decides; without it, or when it has no answer, operators may. */
	private static boolean has(ServerPlayer player, String node) {
		Boolean value = lpc.permission(player.getUUID(), node);
		return value != null ? value : Compat.isOp(player);
	}

	private static void send(CommandSourceStack to, String text) {
		to.sendSystemMessage(component(lpc.text(text)));
	}

	private static Component component(String json) {
		return lpc.toNative(json, Compat::read, Component::literal);
	}

	public static Component chat(ServerPlayer player, String message) {
		return component(lpc.chat(player.getUUID(), player.getScoreboardName(), Compat.write(player.getDisplayName()),
				Compat.world(player), message, node -> has(player, node), format -> format));
	}
}
