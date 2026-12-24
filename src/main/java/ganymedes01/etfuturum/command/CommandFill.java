package ganymedes01.etfuturum.command;

import net.minecraft.block.Block;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.Arrays;

public class CommandFill extends ModernCommand {

	private static final String[] MODES = {"replace", "destroy", "keep", "hollow", "outline"};

	public CommandFill() {
		super("fill");
	}

	@Override
	public void processCommand(ICommandSender sender, String[] args) {
		checkLength(args, 7);
		ChunkCoordinates a = parseBlockPosition(sender, args, 0);
		ChunkCoordinates b = parseBlockPosition(sender, args, 3);
		int fromX = Math.min(a.posX, b.posX);
		int fromY = Math.min(a.posY, b.posY);
		int fromZ = Math.min(a.posZ, b.posZ);
		int toX = Math.max(a.posX, b.posX);
		int toY = Math.max(a.posY, b.posY);
		int toZ = Math.max(a.posZ, b.posZ);
		Block block = getBlockByText(sender, args[6]);
		int meta = args.length > 7 ? parseIntBounded(sender, args[7], 0, 15) : 0;
		String mode = args.length > 8 ? args[8] : "";
		if (!mode.isEmpty() && !Arrays.asList(MODES).contains(mode)) {
			throw wrongUsage();
		}
		Block replaced = mode.equals("replace") && args.length > 9 ? getBlockByText(sender, args[9]) : null;
		int replacedMeta = parseMeta(sender, args, 10);
		World world = sender.getEntityWorld();
		if (!world.checkChunksExist(fromX, fromY, fromZ, toX, toY, toZ)) {
			throw new CommandException(getKey("outOfWorld"));
		}
		int count = 0;
		for (int z = fromZ; z <= toZ; z++) {
			for (int y = fromY; y <= toY; y++) {
				for (int x = fromX; x <= toX; x++) {
					boolean isInside = x > fromX && x < toX && y > fromY && y < toY && z > fromZ && z < toZ;
					if (isInside && mode.equals("outline") || mode.equals("keep") && !world.isAirBlock(x, y, z)
							|| replaced != null && !isBlock(world, x, y, z, replaced, replacedMeta)) {
						continue;
					}
					if (mode.equals("destroy")) {
						world.func_147480_a/*destroyBlock*/(x, y, z, true);
					}
					boolean isHollow = isInside && mode.equals("hollow");
					CommandClone.setBlock(world, x, y, z, isHollow ? Blocks.air : block, isHollow ? 0 : meta);
					count++;
				}
			}
		}
		succeed(sender, "success", count);
	}
}
