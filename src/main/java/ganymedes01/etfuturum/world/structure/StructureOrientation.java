package ganymedes01.etfuturum.world.structure;

import ganymedes01.etfuturum.blocks.BlockBell;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockBigDripleafStem;
import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.blocks.BlockChiseledBookshelf;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.blocks.BlockCoralFan;
import ganymedes01.etfuturum.blocks.BlockCrafter;
import ganymedes01.etfuturum.blocks.BlockDecoratedPot;
import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.blocks.BlockDriedGhast;
import ganymedes01.etfuturum.blocks.BlockGrindstone;
import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.blocks.BlockJigsaw;
import ganymedes01.etfuturum.blocks.BlockLeafLitter;
import ganymedes01.etfuturum.blocks.BlockLectern;
import ganymedes01.etfuturum.blocks.BlockMobHead;
import ganymedes01.etfuturum.blocks.BlockPaleMossCarpet;
import ganymedes01.etfuturum.blocks.BlockShelf;
import ganymedes01.etfuturum.blocks.BlockShelfMushroom;
import ganymedes01.etfuturum.blocks.BlockVault;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.BlockPistonExtension;
import net.minecraft.block.BlockPistonMoving;
import net.minecraft.block.BlockQuartz;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Arrays;
import java.util.List;

/**
 * How a structure is placed: first it is mirrored, then it is rotated around its first corner. The metadata of blocks from other mods only changes if
 * they extend a class of the game that has a direction.
 */
public final class StructureOrientation {

	public static final int ROTATIONS = 4;
	public static final int NO_MIRROR = 0;
	/** Swaps north and south. */
	public static final int MIRROR_LEFT_RIGHT = 1;
	/** Swaps west and east. */
	public static final int MIRROR_FRONT_BACK = 2;
	public static final int MIRRORS = 3;

	public static final StructureOrientation NONE = new StructureOrientation(0, NO_MIRROR);

	private static final int AXIS_X = 4;
	private static final int AXIS_Z = 8;
	private static final int AXIS_MASK = 12;
	private static final int QUARTZ_PILLAR_X = 3;
	private static final int QUARTZ_PILLAR_Z = 4;
	private static final int DOOR_UPPER_HALF = 8;
	private static final int DOOR_HINGE = 1;
	private static final int SIGN_ROTATIONS = 16;
	private static final int FULL_TURN = 360;

	/** The direction for each metadata. */
	private static final ForgeDirection[] SIDES = ForgeDirection.VALID_DIRECTIONS;
	private static final ForgeDirection[] STAIRS = {ForgeDirection.EAST, ForgeDirection.WEST, ForgeDirection.SOUTH, ForgeDirection.NORTH};
	private static final ForgeDirection[] TORCHES = {ForgeDirection.UNKNOWN, ForgeDirection.EAST, ForgeDirection.WEST, ForgeDirection.SOUTH, ForgeDirection.NORTH};
	private static final ForgeDirection[] SOUTH_WEST_NORTH_EAST = {ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH, ForgeDirection.EAST};
	private static final ForgeDirection[] NORTH_EAST_SOUTH_WEST = {ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};
	private static final ForgeDirection[] AFTER_FLOOR = {ForgeDirection.UNKNOWN, ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST};
	private static final ForgeDirection[] DOORS = {ForgeDirection.EAST, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH};
	private static final ForgeDirection[] TRAPDOORS = {ForgeDirection.SOUTH, ForgeDirection.NORTH, ForgeDirection.EAST, ForgeDirection.WEST};
	private static final ForgeDirection[][] RAILS = {
			{ForgeDirection.NORTH, ForgeDirection.SOUTH}, {ForgeDirection.WEST, ForgeDirection.EAST},
			{ForgeDirection.EAST}, {ForgeDirection.WEST}, {ForgeDirection.NORTH}, {ForgeDirection.SOUTH},
			{ForgeDirection.SOUTH, ForgeDirection.EAST}, {ForgeDirection.SOUTH, ForgeDirection.WEST}, {ForgeDirection.NORTH, ForgeDirection.WEST}, {ForgeDirection.NORTH, ForgeDirection.EAST}};
	private static final int FIRST_CURVED_RAIL = 6;
	/** Blocks with the number of {@link ganymedes01.etfuturum.core.utils.HorizontalFacing} in the first two bits. */
	private static final List<Class<? extends Block>> HORIZONTAL_BLOCKS = Arrays.asList(BlockBell.class, BlockBigDripleaf.class, BlockBigDripleafStem.class, BlockCampfire.class,
			BlockChiseledBookshelf.class, BlockCopperGolemStatue.class, BlockCrafter.class, BlockDecoratedPot.class, BlockDriedGhast.class, BlockGrindstone.class, BlockJigsaw.class,
			BlockLectern.class, BlockShelf.class, BlockShelfMushroom.class, BlockVault.class);

	private final int rotation;
	private final int mirror;

	/**
	 * @param rotation How often it is rotated clockwise, by 90 degrees
	 * @param mirror   {@link #NO_MIRROR}, {@link #MIRROR_LEFT_RIGHT} or {@link #MIRROR_FRONT_BACK}
	 */
	public StructureOrientation(int rotation, int mirror) {
		this.rotation = rotation;
		this.mirror = mirror;
	}

	public boolean isNone() {
		return rotation == 0 && mirror == NO_MIRROR;
	}

	/**
	 * @return The new position on the X axis, from the position in the structure
	 */
	public int getX(int x, int z) {
		int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
		int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
		return switch (rotation) {
			case 1 -> -mirroredZ;
			case 2 -> -mirroredX;
			case 3 -> mirroredZ;
			default -> mirroredX;
		};
	}

	public int getZ(int x, int z) {
		int mirroredX = mirror == MIRROR_FRONT_BACK ? -x : x;
		int mirroredZ = mirror == MIRROR_LEFT_RIGHT ? -z : z;
		return switch (rotation) {
			case 1 -> mirroredX;
			case 2 -> -mirroredZ;
			case 3 -> -mirroredX;
			default -> mirroredZ;
		};
	}

	/**
	 * The same for positions that are not on the block grid.
	 */
	public double getExactX(double x, double z) {
		double mirroredX = mirror == MIRROR_FRONT_BACK ? 1 - x : x;
		double mirroredZ = mirror == MIRROR_LEFT_RIGHT ? 1 - z : z;
		return switch (rotation) {
			case 1 -> 1 - mirroredZ;
			case 2 -> 1 - mirroredX;
			case 3 -> mirroredZ;
			default -> mirroredX;
		};
	}

	public double getExactZ(double x, double z) {
		double mirroredX = mirror == MIRROR_FRONT_BACK ? 1 - x : x;
		double mirroredZ = mirror == MIRROR_LEFT_RIGHT ? 1 - z : z;
		return switch (rotation) {
			case 1 -> mirroredX;
			case 2 -> 1 - mirroredZ;
			case 3 -> 1 - mirroredX;
			default -> mirroredZ;
		};
	}

	public ForgeDirection getDirection(ForgeDirection direction) {
		if (direction.offsetX == 0 && direction.offsetZ == 0) {
			return direction;
		}
		int x = getX(direction.offsetX, direction.offsetZ);
		int z = getZ(direction.offsetX, direction.offsetZ);
		for (ForgeDirection other : NORTH_EAST_SOUTH_WEST) {
			if (other.offsetX == x && other.offsetZ == z) {
				return other;
			}
		}
		return direction;
	}

	/**
	 * @param yaw The rotation of an entity, 0 is south and 90 west
	 */
	public float getYaw(float yaw) {
		float mirrored = switch (mirror) {
			case MIRROR_LEFT_RIGHT -> FULL_TURN / 2.0F - yaw;
			case MIRROR_FRONT_BACK -> -yaw;
			default -> yaw;
		};
		return (mirrored + rotation * 90) % FULL_TURN;
	}

	/**
	 * For rotations as numbers from 0 to 15, 0 is south and 4 west.
	 */
	public int getSignRotation(int signRotation) {
		int mirrored = switch (mirror) {
			case MIRROR_LEFT_RIGHT -> SIGN_ROTATIONS / 2 - signRotation;
			case MIRROR_FRONT_BACK -> -signRotation;
			default -> signRotation;
		};
		return mirrored + rotation * SIGN_ROTATIONS / 4 & SIGN_ROTATIONS - 1;
	}

	/**
	 * For the direction of paintings and item frames, 0 is south and 1 west.
	 */
	public int getHangingDirection(int direction) {
		return turn(direction & 3, 3, SOUTH_WEST_NORTH_EAST);
	}

	private int turn(int meta, int mask, ForgeDirection[] directions) {
		int index = meta & mask;
		if (index >= directions.length || directions[index] == ForgeDirection.UNKNOWN) {
			return meta;
		}
		ForgeDirection direction = getDirection(directions[index]);
		for (int i = 0; i < directions.length; i++) {
			if (directions[i] == direction) {
				return meta & ~mask | i;
			}
		}
		return meta;
	}

	private int turnBits(int meta, ForgeDirection[] directions) {
		int result = meta & -1 << directions.length;
		for (int i = 0; i < directions.length; i++) {
			if ((meta & 1 << i) != 0) {
				result |= 1 << turn(i, 3, directions);
			}
		}
		return result;
	}

	private int turnRail(int meta, int mask) {
		int index = meta & mask;
		if (index >= (mask == 7 ? FIRST_CURVED_RAIL : RAILS.length)) {
			return meta;
		}
		ForgeDirection[] rail = RAILS[index];
		for (int i = 0; i < RAILS.length; i++) {
			if (RAILS[i].length == rail.length && i >= FIRST_CURVED_RAIL == index >= FIRST_CURVED_RAIL && isSameRail(rail, RAILS[i])) {
				return meta & ~mask | i;
			}
		}
		return meta;
	}

	private boolean isSameRail(ForgeDirection[] rail, ForgeDirection[] turned) {
		for (ForgeDirection end : rail) {
			ForgeDirection direction = getDirection(end);
			if (turned[0] != direction && turned[turned.length - 1] != direction) {
				return false;
			}
		}
		return true;
	}

	private boolean swapsAxes() {
		return (rotation & 1) != 0;
	}

	/**
	 * @return The metadata of the block after it was mirrored and rotated
	 */
	public int getMetadata(Block block, int meta) {
		if (isNone()) {
			return meta;
		}
		int modMeta = getChronoMetadata(block, meta);
		return modMeta >= 0 ? modMeta : getGameMetadata(block, meta);
	}

	/**
	 * @return -1 if it isn't a block of this mod with a direction of its own
	 */
	private int getChronoMetadata(Block block, int meta) {
		if (block instanceof BlockDirectionalCommandBlock) {
			return turn(meta, 7, SIDES);
		}
		if (block instanceof BlockCoralFan || block instanceof BlockMobHead) {
			return turn(meta, 7, AFTER_FLOOR);
		}
		if (block instanceof BlockHangingSign sign) {
			return sign.isAttachedInMiddle() ? getSignRotation(meta) : turn(meta, 3, NORTH_EAST_SOUTH_WEST);
		}
		if (block instanceof BlockLeafLitter) {
			return turn(meta >> 2, 3, NORTH_EAST_SOUTH_WEST) << 2 | meta & 3;
		}
		if (block instanceof BlockPaleMossCarpet) {
			return turnBits(meta, NORTH_EAST_SOUTH_WEST);
		}
		for (Class<? extends Block> type : HORIZONTAL_BLOCKS) {
			if (type.isInstance(block)) {
				return turn(meta, 3, NORTH_EAST_SOUTH_WEST);
			}
		}
		return -1;
	}

	private int getGameMetadata(Block block, int meta) {
		if (block instanceof BlockStairs) {
			return turn(meta, 3, STAIRS);
		}
		if (block instanceof BlockTorch || block instanceof BlockButton) {
			return turn(meta, 7, TORCHES);
		}
		if (block instanceof BlockLever) {
			return turnLever(meta);
		}
		if (block instanceof BlockLadder || block instanceof BlockChest || block instanceof BlockEnderChest || block instanceof BlockFurnace || block instanceof BlockDispenser || block instanceof BlockHopper
				|| block instanceof BlockPistonBase || block instanceof BlockPistonExtension || block instanceof BlockPistonMoving || block instanceof BlockSkull) {
			return turn(meta, 7, SIDES);
		}
		if (block instanceof BlockSign) {
			return isStandingSign(block) ? getSignRotation(meta) : turn(meta, 7, SIDES);
		}
		if (block instanceof BlockDirectional || block instanceof BlockTripWireHook || block instanceof BlockEndPortalFrame) {
			return turn(meta, 3, SOUTH_WEST_NORTH_EAST);
		}
		if (block instanceof BlockAnvil) {
			return swapsAxes() ? meta ^ 1 : meta;
		}
		if (block instanceof BlockDoor) {
			if ((meta & DOOR_UPPER_HALF) != 0) {
				return mirror == NO_MIRROR ? meta : meta ^ DOOR_HINGE;
			}
			return turn(meta, 3, DOORS);
		}
		if (block instanceof BlockTrapDoor) {
			return turn(meta, 3, TRAPDOORS);
		}
		if (block instanceof BlockRailBase rail) {
			return turnRail(meta, rail.isPowered() ? 7 : 15);
		}
		if (block instanceof BlockVine) {
			return turnBits(meta, SOUTH_WEST_NORTH_EAST);
		}
		if (block instanceof BlockQuartz) {
			return swapsAxes() && (meta == QUARTZ_PILLAR_X || meta == QUARTZ_PILLAR_Z) ? QUARTZ_PILLAR_X + QUARTZ_PILLAR_Z - meta : meta;
		}
		if (block instanceof BlockRotatedPillar) {
			int axis = meta & AXIS_MASK;
			return swapsAxes() && (axis == AXIS_X || axis == AXIS_Z) ? meta ^ AXIS_MASK : meta;
		}
		return meta;
	}

	private static boolean isStandingSign(Block block) {
		return block instanceof BlockWoodSign sign ? sign.standing : block == Blocks.standing_sign;
	}

	/**
	 * Levers on the ground and on the ceiling only have an axis.
	 */
	private int turnLever(int meta) {
		int position = meta & 7;
		if (position >= 1 && position <= 4) {
			return turn(meta, 7, TORCHES);
		}
		if (!swapsAxes()) {
			return meta;
		}
		int turned = switch (position) {
			case 5 -> 6;
			case 6 -> 5;
			case 7 -> 0;
			default -> 7;
		};
		return meta & 8 | turned;
	}
}
