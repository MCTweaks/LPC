package net.hetmastertje.lpc.fabric;

import com.google.gson.JsonParser;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.hetmastertje.lpc.Lpc;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/** Shared by every version, so in Java 8 and with only what they all have. */
public final class LpcMod implements ModInitializer {

	private static Lpc lpc;

	@Override
	public void onInitialize() {
		FabricLoader loader = FabricLoader.getInstance();
		Logger logger = LogManager.getLogger("LPC");
		lpc = Lpc.json(loader.getConfigDir().resolve("lpc"), dataVersion(), loader.isModLoaded("luckperms"), (message, error) -> {
			if (error == null) logger.info(message);
			else logger.error(message, error);
		});
		Game.init();
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("lpc")
				.executes(context -> {
					send(context.getSource(), "&cUsage: /lpc <clear|reload|debug <player>>");
					return 0;
				})
				.then(Commands.literal("reload").executes(only("lpc.reload", context -> {
					send(context.getSource(), lpc.reload() ? "&aLPC has been reloaded." : "&cconfig.yml has a mistake, see the console.");
					return 1;
				})))
				.then(Commands.literal("clear").executes(only("lpc.clearchat", context -> {
					Component message = component(lpc.clearMessage());
					for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
						for (int i = 0; i < 100; i++) Compat.send(player, Game.literal(""));
						Compat.send(player, message);
					}
					Game.send(context.getSource().getServer().createCommandSourceStack(), message);
					return 1;
				})))
				.then(Commands.literal("debug")
						.then(Commands.argument("player", EntityArgument.player())
								.executes(only("lpc.debug", context -> {
									ServerPlayer target = EntityArgument.getPlayer(context, "player");
									lpc.debug(target.getUUID(), target.getScoreboardName(), node -> has(target, node))
											.forEach(line -> send(context.getSource(), line));
									return 1;
								})))));
	}

	/** From the file inside Minecraft: the methods that return it aren't the same in every version. */
	@SuppressWarnings("deprecation") // the parser's newer methods aren't in the Gson of 1.14
	private static int dataVersion() {
		try (Reader reader = new InputStreamReader(CommandSourceStack.class.getResourceAsStream("/version.json"))) {
			return new JsonParser().parse(reader).getAsJsonObject().get("world_version").getAsInt();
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
			Entity player = context.getSource().getEntity();
			if (!(player instanceof ServerPlayer) || has((ServerPlayer) player, node)) return command.run(context);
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
		Game.send(to, component(lpc.text(text)));
	}

	private static Component component(String json) {
		return lpc.toNative(json, Compat::read, Game::literal);
	}

	public static Component chat(ServerPlayer player, String message) {
		return component(lpc.chat(player.getUUID(), player.getScoreboardName(), Compat.write(player.getDisplayName()),
				Compat.world(player), message, node -> has(player, node), format -> format));
	}

	/** Formats each different text once, instead of once per player. */
	public static <T> Function<ServerPlayer, T> once(Function<ServerPlayer, T> texts, UnaryOperator<T> format) {
		Map<T, T> done = new IdentityHashMap<>();
		return player -> {
			T text = texts.apply(player);
			return text == null ? null : done.computeIfAbsent(text, format);
		};
	}
}
