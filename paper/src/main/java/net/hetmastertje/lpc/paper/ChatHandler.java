package net.hetmastertje.lpc.paper;

import net.hetmastertje.lpc.Lpc;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Listener;

/** The part that depends on what the server can do. */
interface ChatHandler extends Listener {

	Lpc lpc();

	/** Sends a text that came out of {@link #lpc}. */
	void send(CommandSender to, String text);
}
