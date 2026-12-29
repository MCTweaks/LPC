package net.hetmastertje.lpc.paper;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.hetmastertje.lpc.Lpc;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

/** Paper (1.16.5 and up) and Folia with their own chat event: everything works, click and hover too. */
final class PaperChat implements ChatHandler {

	private final LpcPlugin plugin;
	private final Lpc lpc;

	@SuppressWarnings("deprecation") // getUnsafe is the only way to the data version
	PaperChat(LpcPlugin plugin) {
		this.plugin = plugin;
		this.lpc = Lpc.json(plugin.getDataFolder().toPath(), plugin.getServer().getUnsafe().getDataVersion(), plugin.luckPerms(), plugin::log);
	}

	/** Throws when this server is too old for it. */
	static void check() throws ReflectiveOperationException {
		Class.forName("io.papermc.paper.chat.ChatRenderer").getMethod("viewerUnaware", Class.forName("io.papermc.paper.chat.ChatRenderer$ViewerUnaware"));
	}

	@Override
	public Lpc lpc() {
		return lpc;
	}

	@EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
	public void onChat(AsyncChatEvent event) {
		// The renderer is handed the message as it is once every plugin had its say.
		event.renderer(ChatRenderer.viewerUnaware((player, displayName, message) -> component(plugin.line(lpc, player,
				GsonComponentSerializer.gson().serialize(displayName), lpc.plain(GsonComponentSerializer.gson().serialize(message))))));
	}

	private Component component(String json) {
		return lpc.toNative(json, GsonComponentSerializer.gson()::deserialize, Component::text);
	}

	@Override
	public void send(CommandSender to, String text) {
		to.sendMessage(component(text));
	}
}
