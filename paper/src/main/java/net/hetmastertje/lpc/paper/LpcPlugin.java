package net.hetmastertje.lpc.paper;

import me.clip.placeholderapi.PlaceholderAPI;
import net.hetmastertje.lpc.Lpc;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Bukkit servers from 1.7.10 up: Spigot, Paper and Folia. Java 8, and only API that all of them have, except in
 * {@link PaperChat}. Sending a message is safe from any thread, so nothing here needs a scheduler.
 */
public final class LpcPlugin extends JavaPlugin {

	private ChatHandler chat;
	private boolean papi;

	@Override
	public void onEnable() {
		papi = getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
		chat = handler();
		getServer().getPluginManager().registerEvents(chat, this);
		for (String name : Arrays.asList("EssentialsChat", "VentureChat", "HeroChat", "DeluxeChat", "ChatManager", "ChatEx", "UltraChat", "TownyChat")) {
			if (getServer().getPluginManager().getPlugin(name) != null) {
				getLogger().warning("Detected " + name + ", which may also format chat. Turn off chat formatting there to avoid duplicates.");
			}
		}
	}

	private ChatHandler handler() {
		try {
			PaperChat.check();
			return new PaperChat(this);
		} catch (ReflectiveOperationException e) {
			return new BukkitChat(this);
		}
	}

	boolean luckPerms() {
		return getServer().getPluginManager().isPluginEnabled("LuckPerms");
	}

	void log(String message, Throwable error) {
		getLogger().log(error == null ? Level.INFO : Level.SEVERE, message, error);
	}

	/** A player's chat line, in the form the handler's texts have. */
	String line(Lpc lpc, Player player, String displayName, String message) {
		return lpc.chat(player.getUniqueId(), player.getName(), displayName, player.getWorld().getName(), message,
				player::hasPermission, format -> papi ? PlaceholderAPI.setPlaceholders(player, format) : format);
	}

	private void send(CommandSender to, String text) {
		chat.send(to, chat.lpc().text(text));
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		String name = args.length == 0 ? "" : args[0];
		if (permission(name) == null || args.length != ("debug".equals(name) ? 2 : 1)) return false;
		if (!sender.hasPermission(permission(name))) {
			send(sender, "&cYou don't have permission to do that.");
			return true;
		}
		if ("reload".equals(name)) {
			send(sender, chat.lpc().reload() ? "&aLPC has been reloaded." : "&cconfig.yml has a mistake, see the console.");
		} else if ("clear".equals(name)) {
			String message = chat.lpc().clearMessage();
			for (Player player : getServer().getOnlinePlayers()) {
				for (int i = 0; i < 100; i++) player.sendMessage("");
				chat.send(player, message);
			}
			chat.send(getServer().getConsoleSender(), message);
		} else {
			Player target = getServer().getPlayer(args[1]);
			if (target == null) {
				send(sender, "&cPlayer not found.");
				return true;
			}
			chat.lpc().debug(target.getUniqueId(), target.getName(), target::hasPermission).forEach(line -> send(sender, line));
			send(sender, "&7PAPI: " + (papi ? "&ahooked" : "&cnot found"));
		}
		return true;
	}

	/** Null when there is no such subcommand. */
	private static String permission(String subcommand) {
		switch (subcommand) {
			case "reload": return "lpc.reload";
			case "clear": return "lpc.clearchat";
			case "debug": return "lpc.debug";
			default: return null;
		}
	}

	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
		Stream<String> options = args.length == 1 ? Stream.of("clear", "debug", "reload").filter(name -> sender.hasPermission(permission(name)))
				: args.length == 2 && "debug".equals(args[0]) && sender.hasPermission("lpc.debug")
				? getServer().getOnlinePlayers().stream().map(Player::getName) : Stream.empty();
		String typed = args[args.length - 1].toLowerCase();
		return options.filter(option -> option.toLowerCase().startsWith(typed)).sorted().collect(Collectors.toList());
	}
}
