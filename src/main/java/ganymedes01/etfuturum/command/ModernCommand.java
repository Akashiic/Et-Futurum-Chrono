package ganymedes01.etfuturum.command;

import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

abstract class ModernCommand extends CommandBase {

	private static final int OPERATOR = 2;

	private final String name;
	/** The words that can be at each place, null for the names of players. */
	private final String[][] words;

	ModernCommand(String name, String[]... words) {
		this.name = name;
		this.words = words;
	}

	@Override
	public String getCommandName() {
		return name;
	}

	@Override
	public int getRequiredPermissionLevel() {
		return OPERATOR;
	}

	@Override
	public String getCommandUsage(ICommandSender sender) {
		return getKey("usage");
	}

	@Override
	@SuppressWarnings("rawtypes")
	public List addTabCompletionOptions(ICommandSender sender, String[] args) {
		if (args.length > words.length) {
			return null;
		}
		String[] options = words[args.length - 1];
		return getListOfStringsMatchingLastWord(args, options == null ? MinecraftServer.getServer().getAllUsernames() : options);
	}

	protected String getKey(String message) {
		return "commands.etfuturum." + name + "." + message;
	}

	protected void checkLength(String[] args, int min) {
		if (args.length < min) {
			throw wrongUsage();
		}
	}

	protected WrongUsageException wrongUsage() {
		return new WrongUsageException(getKey("usage"));
	}

	protected void succeed(ICommandSender sender, String message, Object... args) {
		func_152373_a/*notifyOperators*/(sender, this, getKey(message), args);
	}

	/**
	 * @return The name of the only target, or how many there are
	 */
	protected static Object describe(List<? extends Entity> targets) {
		return targets.size() == 1 ? targets.get(0).func_145748_c_/*getDisplayName*/() : targets.size();
	}

	protected static Vec3 parsePosition(ICommandSender sender, String[] args, int index) {
		Vec3 position = EntityTargets.getPosition(sender);
		return Vec3.createVectorHelper(func_110666_a/*clamp_coord*/(sender, position.xCoord, args[index]), parseHeight(sender, position.yCoord, args[index + 1]),
				func_110666_a/*clamp_coord*/(sender, position.zCoord, args[index + 2]));
	}

	/**
	 * Unlike x and z a whole number isn't moved to the middle of the block.
	 */
	private static double parseHeight(ICommandSender sender, double y, String text) {
		if (!text.startsWith("~")) {
			return parseDouble(sender, text);
		}
		return text.length() == 1 ? y : y + parseDouble(sender, text.substring(1));
	}

	static ChunkCoordinates parseBlockPosition(ICommandSender sender, String[] args, int index) {
		Vec3 position = parsePosition(sender, args, index);
		return new ChunkCoordinates(MathHelper.floor_double(position.xCoord), MathHelper.floor_double(position.yCoord), MathHelper.floor_double(position.zCoord));
	}

	/**
	 * @return The metadata at the index, or -1 for any
	 */
	static int parseMeta(ICommandSender sender, String[] args, int index) {
		return index < args.length ? parseIntBounded(sender, args[index], -1, 15) : -1;
	}

	static boolean isBlock(World world, int x, int y, int z, Block block, int meta) {
		return world.getBlock(x, y, z) == block && (meta < 0 || world.getBlockMetadata(x, y, z) == meta);
	}
}
