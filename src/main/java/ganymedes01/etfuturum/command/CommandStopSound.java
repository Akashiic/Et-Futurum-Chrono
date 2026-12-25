package ganymedes01.etfuturum.command;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.StopSoundMessage;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.List;

class CommandStopSound extends ModernCommand {

	private static final String ALL = "*";

	CommandStopSound() {
		super("stopsound", null, new String[]{ALL, "master", "music", "record", "weather", "block", "hostile", "neutral", "player", "ambient"});
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 1);
		List<EntityPlayerMP> players = EntityTargets.findPlayers(sender, args[0]);
		String category = args.length > 1 && !args[1].equals(ALL) ? args[1] : "";
		String sound = args.length > 2 ? args[2] : "";
		for (EntityPlayerMP player : players) {
			EtFuturum.networkWrapper.sendTo(new StopSoundMessage(category, sound), player);
		}
		succeed(sender, "success", describe(players));
	}
}
