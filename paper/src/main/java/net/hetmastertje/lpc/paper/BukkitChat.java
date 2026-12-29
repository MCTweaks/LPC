package net.hetmastertje.lpc.paper;

import net.hetmastertje.lpc.Lpc;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/** Spigot, and Paper before 1.16.5. Only section sign codes get through here, so no click and hover. */
@SuppressWarnings("deprecation")
final class BukkitChat implements ChatHandler {

	private final LpcPlugin plugin;
	private final Lpc lpc;

	BukkitChat(LpcPlugin plugin) {
		this.plugin = plugin;
		this.lpc = Lpc.legacy(plugin.getDataFolder().toPath(), hex(), plugin.luckPerms(), plugin::log);
	}

	/** 1.16 and up: this method is there to make hex colors. */
	private static boolean hex() {
		try {
			Class.forName("net.md_5.bungee.api.ChatColor").getMethod("of", String.class);
			return true;
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}

	@Override
	public Lpc lpc() {
		return lpc;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onChat(AsyncPlayerChatEvent event) {
		// The whole line is the format: the server runs it through String.format
		event.setFormat(plugin.line(lpc, event.getPlayer(), event.getPlayer().getDisplayName(), event.getMessage()).replace("%", "%%"));
	}

	@Override
	public void send(CommandSender to, String text) {
		to.sendMessage(text);
	}
}
