package net.lopymine.dl.client.command;

import net.lopymine.dl.DitheringLib;
import net.lopymine.dl.debug.DitheringDebug;
import net.lopymine.mossylib.loader.MossyLoader;
import net.lopymine.mossylib.utils.CommandUtils;

public class DitheringLibCommands {

	public static void register() {
		MossyLoader.registerCommands((dispatcher) -> dispatcher.register(CommandUtils.literal(DitheringLib.MOD_ID)
				.then(CommandUtils.literal("trace")
						.executes((context) -> {
							DitheringDebug.requestTrace();
							CommandUtils.sendMessage(DitheringLib.text("command.trace.requested"));
							return 1;
						}))));
	}
}
