package net.hetmastertje.lpc.paper;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import me.clip.placeholderapi.PlaceholderAPI;
import net.hetmastertje.lpc.Lpc;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** Paper and Folia. Sending a message is safe from any thread, so nothing here needs a scheduler. */
public final class LpcPlugin extends JavaPlugin implements Listener {

	private static final Map<String, String> COMMANDS =
			Map.of("reload", "lpc.reload", "clear", "lpc.clearchat", "debug", "lpc.debug");

	private Lpc lpc;
	private boolean papi;

	@Override
	public void onEnable() {
		lpc = new Lpc(getDataFolder().toPath(), getServer().getUnsafe().getDataVersion(),
				getServer().getPluginManager().isPluginEnabled("LuckPerms"), getSLF4JLogger());
		papi = getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");
		getServer().getPluginManager().registerEvents(this, this);
		for (String name : List.of("EssentialsChat", "VentureChat", "HeroChat", "DeluxeChat", "ChatManager", "ChatEx", "UltraChat", "TownyChat")) {
			if (getServer().getPluginManager().getPlugin(name) != null) {
				getLogger().warning("Detected " + name + ", which may also format chat. Turn off chat formatting there to avoid duplicates.");
			}
		}
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onChat(AsyncChatEvent event) {
		// The renderer is handed the message as it is once every plugin had its say.
		event.renderer(ChatRenderer.viewerUnaware((player, displayName, message) -> component(lpc.chat(player.getUniqueId(),
				player.getName(), GsonComponentSerializer.gson().serialize(displayName), player.getWorld().getName(),
				PlainTextComponentSerializer.plainText().serialize(message), player::hasPermission,
				format -> papi ? PlaceholderAPI.setPlaceholders(player, format) : format))));
	}

	private Component component(String json) {
		return lpc.toNative(json, GsonComponentSerializer.gson()::deserialize, Component::text);
	}

	private void send(CommandSender to, String text) {
		to.sendMessage(component(lpc.text(text)));
	}

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
		if (args.length == 0 || !COMMANDS.containsKey(args[0]) || args.length != ("debug".equals(args[0]) ? 2 : 1)) return false;
		if (!sender.hasPermission(COMMANDS.get(args[0]))) {
			send(sender, "&cYou don't have permission to do that.");
			return true;
		}
		switch (args[0]) {
			case "reload" -> send(sender, lpc.reload() ? "&aLPC has been reloaded." : "&cconfig.yml has a mistake, see the console.");
			case "clear" -> {
				for (Player player : getServer().getOnlinePlayers()) {
					for (int i = 0; i < 100; i++) player.sendMessage(Component.empty());
				}
				getServer().broadcast(component(lpc.clearMessage()));
			}
			default -> {
				Player target = getServer().getPlayer(args[1]);
				if (target == null) {
					send(sender, "&cPlayer not found.");
					return true;
				}
				lpc.debug(target.getUniqueId(), target.getName(), target::hasPermission).forEach(line -> send(sender, line));
				send(sender, "&7PAPI: " + (papi ? "&ahooked" : "&cnot found"));
			}
		}
		return true;
	}

	@Override
	public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
		Stream<String> options = args.length == 1 ? COMMANDS.keySet().stream().filter(name -> sender.hasPermission(COMMANDS.get(name)))
				: args.length == 2 && "debug".equals(args[0]) && sender.hasPermission("lpc.debug")
				? getServer().getOnlinePlayers().stream().map(Player::getName) : Stream.empty();
		String typed = args[args.length - 1].toLowerCase();
		return options.filter(option -> option.toLowerCase().startsWith(typed)).sorted().toList();
	}
}
