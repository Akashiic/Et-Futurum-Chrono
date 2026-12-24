package ganymedes01.etfuturum.command;

import cpw.mods.fml.common.event.FMLServerStartingEvent;
import net.minecraft.command.CommandKill;
import net.minecraft.command.ICommand;

import java.util.Map;

/**
 * Commands of newer versions. The title command is in GTNHLib.
 */
public class ModernCommands {

	private ModernCommands() {
	}

	@SuppressWarnings("unchecked")
	public static void register(FMLServerStartingEvent event) {
		Map<String, ICommand> existing = event.getServer().getCommandManager().getCommands();
		ICommand[] commands = {new CommandClone(), new CommandDamage(), new CommandExecute(), new CommandParticle(), new CommandRandom(), new CommandRide(), new CommandRotate(),
				new CommandStopSound(), new CommandTag()};
		for (ICommand command : commands) {
			if (!existing.containsKey(command.getCommandName())) {
				event.registerServerCommand(command);
			}
		}
		ICommand kill = existing.get("kill");
		if (kill == null || kill.getClass() == CommandKill.class) {
			event.registerServerCommand(new CommandKillTargets());
		}
	}
}
