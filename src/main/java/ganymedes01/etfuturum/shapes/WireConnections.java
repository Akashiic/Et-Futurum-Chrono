package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCopperBulb;
import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * The blocks that redstone power goes through, and the sides that redstone wire is connected to and gives its power to.
 * The number of a side is the one of {@link HorizontalFacing}, and {@link BlockRedstoneWire#isPowerProviderOrWire}
 * wants the opposite one.
 */
public class WireConnections {

	private static final int ALL_SIDES = 15;
	private static final int NORTH_SOUTH = 1 | 1 << 2;
	private static final int WEST_EAST = 1 << 1 | 1 << 3;

	private static Set<Block> conductors;
	private static Set<Block> insulators;

	private static void init() {
		Set<Block> conducting = Collections.newSetFromMap(new IdentityHashMap<>());
		Set<Block> insulating = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Object object : Block.blockRegistry) {
			Block block = (Block) object;
			if (block instanceof BlockShulkerBox) {
				conducting.add(block);
			} else if (block instanceof BlockCopperBulb || block instanceof BlockCopperGrate) {
				insulating.add(block);
			}
		}
		for (ModBlocks block : new ModBlocks[]{ModBlocks.MANGROVE_ROOTS, ModBlocks.SLIME, ModBlocks.TARGET, ModBlocks.TEST_BLOCK, ModBlocks.TRIAL_SPAWNER, ModBlocks.VAULT}) {
			if (block.isEnabled()) {
				conducting.add(block.get());
			}
		}
		if (ModBlocks.OBSERVER.isEnabled()) {
			insulating.add(ModBlocks.OBSERVER.get());
		}
		insulating.add(Blocks.end_portal_frame);
		conductors = conducting;
		insulators = insulating;
	}

	/**
	 * @return If the block passes power on and cuts off redstone wire that goes down behind it
	 */
	public static boolean isConductor(Block block, boolean normalCube) {
		if (!ConfigFunctions.enableModernRedstone) {
			return normalCube;
		}
		if (insulators == null) {
			init();
		}
		return normalCube ? !insulators.contains(block) : conductors.contains(block);
	}

	public static boolean isConductor(IBlockAccess world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return isConductor(block, block.isNormalCube());
	}

	/**
	 * @return The bits 0 to 3 are the sides that the wire at the position is connected to, and the bits 4 to 7 are the sides it climbs up at
	 */
	public static int get(IBlockAccess world, int x, int y, int z) {
		boolean canClimb = !isConductor(world, x, y + 1, z);
		int sides = 0;
		for (int side = 0; side < 4; side++) {
			ForgeDirection direction = HorizontalFacing.getDirection(side);
			int sideX = x + direction.offsetX;
			int sideZ = z + direction.offsetZ;
			boolean conductor = isConductor(world, sideX, y, sideZ);
			if (canClimb && BlockRedstoneWire.isPowerProviderOrWire(world, sideX, y + 1, sideZ, -1) && canHoldWire(world, sideX, y, sideZ, conductor)) {
				sides |= 1 << side;
				if (conductor || world.getBlock(sideX, y, sideZ).isSideSolid(world, sideX, y, sideZ, direction.getOpposite())) {
					sides |= 1 << side + 4;
				}
			} else if (BlockRedstoneWire.isPowerProviderOrWire(world, sideX, y, sideZ, side + 2 & 3)
					|| !conductor && BlockRedstoneWire.isPowerProviderOrWire(world, sideX, y - 1, sideZ, -1)) {
				sides |= 1 << side;
			}
		}
		return sides;
	}

	private static boolean canHoldWire(IBlockAccess world, int x, int y, int z, boolean conductor) {
		if (conductor || !ConfigFunctions.enableModernRedstone) {
			return conductor;
		}
		Block block = world.getBlock(x, y, z);
		return block instanceof BlockTrapDoor || block == Blocks.hopper || block.isSideSolid(world, x, y, z, ForgeDirection.UP);
	}

	/**
	 * @return The sides that the wire gives its power to: the ones it is connected to and, at the end of a line, the one in front of it
	 */
	public static int getPoweredSides(IBlockAccess world, int x, int y, int z) {
		int sides = get(world, x, y, z) & ALL_SIDES;
		return ((sides & NORTH_SOUTH) == 0 ? WEST_EAST : 0) | ((sides & WEST_EAST) == 0 ? NORTH_SOUTH : 0) | sides;
	}
}
