package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.blocks.BlockBanner;
import ganymedes01.etfuturum.blocks.BlockBarrier;
import ganymedes01.etfuturum.blocks.BlockCactusFlower;
import ganymedes01.etfuturum.blocks.BlockHoney;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import ganymedes01.etfuturum.blocks.BlockUncarvedPumpkin;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockMelon;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * What fences, walls and panes connect to in the newest version: every full side, and gates only at their ends.
 */
public final class BlockConnections {

	/** The bit of the post of a wall. The two bits before it, for each of the four facings, are the height of the arm. */
	private static final int POST = 1 << 8;
	private static final int LOW = 1;
	private static final int TALL = 2;

	private BlockConnections() {
	}

	/**
	 * @param x         Position of the neighbor
	 * @param y         Position of the neighbor
	 * @param z         Position of the neighbor
	 * @param direction The direction from the fence, wall or pane to the neighbor
	 * @param original  What the block itself connects to
	 */
	public static boolean canConnect(Block block, IBlockAccess world, int x, int y, int z, ForgeDirection direction, boolean original) {
		if (!ConfigFunctions.enableModernBlockPlacement) {
			return original;
		}
		Block neighbor = world.getBlock(x, y, z);
		if (neighbor instanceof BlockFenceGate) {
			return !(block instanceof BlockPane) && isAlongGate(world.getBlockMetadata(x, y, z), direction);
		} else if (neighbor instanceof BlockWall) {
			return !(block instanceof BlockFence);
		} else if (neighbor instanceof BlockPane) {
			return !(block instanceof BlockFence);
		} else if (neighbor instanceof BlockFence) {
			return block instanceof BlockFence && original;
		} else if (neighbor instanceof BlockPumpkin || neighbor instanceof BlockMelon || neighbor instanceof BlockBarrier || neighbor instanceof BlockShulkerBox || neighbor instanceof BlockUncarvedPumpkin || neighbor.getMaterial() == Material.leaves) {
			return false;
		}
		int flags = BlockSupport.getFlags(world, x, y, z);
		if (flags == BlockSupport.UNKNOWN) {
			return original || neighbor.isSideSolid(world, x, y, z, direction.getOpposite());
		}
		return BlockSupport.isFull(flags, direction.getOpposite());
	}

	public static ForgeDirection getDirection(int offsetX, int offsetZ) {
		return offsetX < 0 ? ForgeDirection.WEST : offsetX > 0 ? ForgeDirection.EAST : offsetZ < 0 ? ForgeDirection.NORTH : ForgeDirection.SOUTH;
	}

	/** Gates that face north or south go from west to east */
	private static boolean isAlongGate(int meta, ForgeDirection direction) {
		return (meta & 1) == 0 ? direction.offsetX != 0 : direction.offsetZ != 0;
	}

	/**
	 * @return If the gate is lower, because there is a wall next to it
	 */
	public static boolean isGateInWall(IBlockAccess world, int x, int y, int z) {
		if ((world.getBlockMetadata(x, y, z) & 1) == 0) {
			return world.getBlock(x - 1, y, z) instanceof BlockWall || world.getBlock(x + 1, y, z) instanceof BlockWall;
		}
		return world.getBlock(x, y, z - 1) instanceof BlockWall || world.getBlock(x, y, z + 1) instanceof BlockWall;
	}

	private static boolean isWallConnected(BlockWall wall, IBlockAccess world, int x, int y, int z, ForgeDirection direction) {
		int neighborX = x + direction.offsetX;
		int neighborZ = z + direction.offsetZ;
		return canConnect(wall, world, neighborX, y, neighborZ, direction, wall.canConnectWallTo(world, neighborX, y, neighborZ));
	}

	/**
	 * @return The post and the arms that the wall at the position has. See {@link #hasPost}, {@link #hasArm} and {@link #hasTallArm}.
	 */
	public static int getWall(BlockWall wall, IBlockAccess world, int x, int y, int z) {
		int state = 0;
		int tall = 0;
		Block above = world.getBlock(x, y + 1, z);
		boolean airAbove = above.isAir(world, x, y + 1, z);
		int aboveWall = above instanceof BlockWall wallAbove ? getWall(wallAbove, world, x, y + 1, z) : 0;
		for (int facing = 0; facing < 4; facing++) {
			ForgeDirection direction = HorizontalFacing.getDirection(facing);
			if (isWallConnected(wall, world, x, y, z, direction)) {
				boolean covered = !airAbove && (above instanceof BlockWall ? hasArm(aboveWall, facing) : isArmCovered(above, world, x, y + 1, z, direction));
				state |= (covered ? TALL : LOW) << facing * 2;
				if (covered) {
					tall |= 1 << facing;
				}
			}
		}
		if (hasPost(aboveWall) || hasArm(state, 0) != hasArm(state, 2) || hasArm(state, 1) != hasArm(state, 3) || state == 0) {
			return state | POST;
		} else if ((tall & 0b0101) == 0b0101 || (tall & 0b1010) == 0b1010) {
			return state;
		}
		return !airAbove && isPostCovered(above, world, x, y + 1, z) ? state | POST : state;
	}

	public static boolean hasPost(int wall) {
		return (wall & POST) != 0;
	}

	public static boolean hasArm(int wall, int facing) {
		return (wall >> facing * 2 & 3) != 0;
	}

	public static boolean hasTallArm(int wall, int facing) {
		return (wall >> facing * 2 & 3) == TALL;
	}

	private static boolean isFullBelow(Block block, IBlockAccess world, int x, int y, int z) {
		return block instanceof BlockHoney || block.isLeaves(world, x, y, z) || block.isSideSolid(world, x, y, z, ForgeDirection.DOWN);
	}

	private static boolean isArmCovered(Block above, IBlockAccess world, int x, int y, int z, ForgeDirection direction) {
		if (above instanceof BlockFence fence) {
			int neighborX = x + direction.offsetX;
			int neighborZ = z + direction.offsetZ;
			return canConnect(fence, world, neighborX, y, neighborZ, direction, fence.canConnectFenceTo(world, neighborX, y, neighborZ));
		} else if (above instanceof BlockPane pane) {
			return pane.canPaneConnectTo(world, x + direction.offsetX, y, z + direction.offsetZ, direction);
		} else if (above instanceof BlockFenceGate) {
			int meta = world.getBlockMetadata(x, y, z);
			return !BlockFenceGate.isFenceGateOpen(meta) && isAlongGate(meta, direction);
		}
		return isFullBelow(above, world, x, y, z);
	}

	private static boolean isPostCovered(Block above, IBlockAccess world, int x, int y, int z) {
		if (above instanceof BlockTorch || above instanceof BlockSign || above instanceof BlockTripWire || above instanceof BlockBasePressurePlate || above instanceof BlockMushroom || above instanceof BlockBanner || above instanceof BlockCactusFlower) {
			return true;
		} else if (above instanceof BlockFenceGate) {
			return !BlockFenceGate.isFenceGateOpen(world.getBlockMetadata(x, y, z));
		}
		return BlockSupport.canHangFrom(world, x, y, z) || isFullBelow(above, world, x, y, z);
	}
}
