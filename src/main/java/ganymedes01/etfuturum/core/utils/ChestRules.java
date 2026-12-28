package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.shapes.WireConnections;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

/**
 * What keeps chests closed, and for whom.
 */
public final class ChestRules {

	/** Offsets of the other half of a double chest, in the order in which the game looks for it */
	private static final int[][] SIDES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

	private ChestRules() {
	}

	/**
	 * Only a full block keeps the lid closed, not a slab or something else with a full bottom.
	 */
	public static boolean isBlockedByBlock(World world, int x, int y, int z) {
		Block above = world.getBlock(x, y + 1, z);
		return WireConnections.isConductor(above, above.isNormalCube(world, x, y + 1, z));
	}

	public static boolean isBlocked(World world, int x, int y, int z) {
		if (isBlockedByBlock(world, x, y, z)) {
			return true;
		}
		for (EntityOcelot ocelot : world.getEntitiesWithinAABB(EntityOcelot.class, AxisAlignedBB.getBoundingBox(x, y + 1, z, x + 1, y + 2, z + 1))) {
			if (ocelot.isSitting()) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Hoppers reach into chests that can't be opened.
	 *
	 * @return null if it isn't one of the chests of the game or this mod
	 */
	public static IInventory getInventoryOfClosed(BlockChest block, World world, int x, int y, int z) {
		if (block instanceof BlockCopperChest copperChest) {
			return copperChest.getInventory(world, x, y, z, true);
		}
		if (block != Blocks.chest && block != Blocks.trapped_chest || !(world.getTileEntity(x, y, z) instanceof TileEntityChest chest)) {
			return null;
		}
		for (int[] side : SIDES) {
			Block neighbor = world.getBlock(x + side[0], y, z + side[1]);
			if (neighbor == block && world.getTileEntity(x + side[0], y, z + side[1]) instanceof TileEntityChest other) {
				boolean otherFirst = side[0] + side[1] < 0;
				return new InventoryLargeChest("container.chestDouble", otherFirst ? other : chest, otherFirst ? chest : other);
			}
		}
		return chest;
	}
}
