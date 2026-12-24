package ganymedes01.etfuturum.command;

import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import java.util.Random;

class CommandRandom extends ModernCommand {

	private static final Random RANDOM = new Random();

	CommandRandom() {
		super("random", new String[]{"value", "roll"});
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 2);
		boolean isRoll = args[0].equals("roll");
		int dots = args[1].indexOf("..");
		if (!isRoll && !args[0].equals("value") || dots <= 0) {
			throw wrongUsage();
		}
		long min = parseInt(sender, args[1].substring(0, dots));
		long max = parseInt(sender, args[1].substring(dots + 2));
		if (max - min < 1 || max - min >= Integer.MAX_VALUE) {
			throw new CommandException(getKey("badRange"));
		}
		long result = min + RANDOM.nextInt((int) (max - min + 1));
		if (isRoll) {
			IChatComponent message = new ChatComponentTranslation(getKey("roll"), sender.func_145748_c_/*getDisplayName*/(), result, min, max);
			MinecraftServer.getServer().getConfigurationManager().sendChatMsg(message);
		} else {
			sender.addChatMessage(new ChatComponentTranslation(getKey("value"), result));
		}
	}
}
