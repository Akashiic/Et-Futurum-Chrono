package ganymedes01.etfuturum.command;

import net.minecraft.block.Block;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Arrays;

class CommandExecute extends ModernCommand {

	private static final int MAX_DEPTH = 16;

	private int depth;

	CommandExecute() {
		super("execute", new String[]{"as", "at", "positioned", "in", "if", "unless", "run"});
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 2);
		if (depth >= MAX_DEPTH) {
			throw new CommandException(getKey("tooDeep"));
		}
		depth++;
		try {
			if (!run(sender, args, 0)) {
				throw new CommandException(getKey("failed"));
			}
		} finally {
			depth--;
		}
	}

	/**
	 * @return If it got to the end for any target
	 */
	private boolean run(ICommandSender sender, String[] args, int index) {
		if (index >= args.length) {
			return true;
		}
		switch (args[index]) {
			case "run":
				checkLength(args, index + 2);
				return MinecraftServer.getServer().getCommandManager().executeCommand(sender, String.join(" ", Arrays.copyOfRange(args, index + 1, args.length))) > 0;
			case "as":
			case "at":
				return runForTargets(sender, args, index);
			case "positioned":
				checkLength(args, index + 5);
				return run(new ExecuteSender(sender, EntityTargets.getEntity(sender), sender.getEntityWorld(), parsePosition(sender, args, index + 1)), args, index + 4);
			case "in":
				checkLength(args, index + 3);
				World world = MinecraftServer.getServer().worldServerForDimension(parseInt(sender, args[index + 1]));
				if (world == null) {
					throw new CommandException(getKey("noDimension"), args[index + 1]);
				}
				return run(new ExecuteSender(sender, EntityTargets.getEntity(sender), world, EntityTargets.getPosition(sender)), args, index + 2);
			case "if":
			case "unless":
				return runIf(sender, args, index);
			default:
				throw wrongUsage();
		}
	}

	private boolean runForTargets(ICommandSender sender, String[] args, int index) {
		checkLength(args, index + 3);
		boolean isAs = args[index].equals("as");
		boolean success = false;
		for (Entity target : EntityTargets.findAny(sender, args[index + 1])) {
			ExecuteSender next = isAs ? new ExecuteSender(sender, target, sender.getEntityWorld(), EntityTargets.getPosition(sender))
					: new ExecuteSender(sender, EntityTargets.getEntity(sender), target.worldObj, Vec3.createVectorHelper(target.posX, target.boundingBox.minY, target.posZ));
			success |= run(next, args, index + 2);
		}
		return success;
	}

	private boolean runIf(ICommandSender sender, String[] args, int index) {
		checkLength(args, index + 3);
		boolean result;
		int next;
		if (args[index + 1].equals("entity")) {
			result = !EntityTargets.findAny(sender, args[index + 2]).isEmpty();
			next = index + 3;
		} else if (args[index + 1].equals("block")) {
			checkLength(args, index + 6);
			ChunkCoordinates position = parseBlockPosition(sender, args, index + 2);
			Block block = getBlockByText(sender, args[index + 5]);
			next = index + 6;
			int meta = -1;
			if (next < args.length && args[next].matches("-?\\d+")) {
				meta = parseMeta(sender, args, next++);
			}
			World world = sender.getEntityWorld();
			result = world.blockExists(position.posX, position.posY, position.posZ) && isBlock(world, position.posX, position.posY, position.posZ, block, meta);
		} else {
			throw wrongUsage();
		}
		return result == args[index].equals("if") && run(sender, args, next);
	}
}
