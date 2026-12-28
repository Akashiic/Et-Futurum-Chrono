package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

/**
 * Turns blocks to the player that always looked the same when they were placed in 1.7.10.
 */
public final class PlacedFacing {

	/** The metadata of trapdoors for north, east, south and west */
	private static final int[] TRAPDOOR = {0, 3, 1, 2};
	private static final int OPEN_TRAPDOOR = 4;
	private static final int UPPER_TRAPDOOR = 8;
	private static final int FIRST_WALL = 2;
	private static final int BOTTOM = 0;
	private static final int NORTH_SOUTH_RAIL = 0;
	private static final int EAST_WEST_RAIL = 1;

	private PlacedFacing() {
	}

	/**
	 * @return The metadata that the block gets, the given one if it isn't turned to the player
	 */
	public static int getMetadata(Block block, World world, int x, int y, int z, int side, int meta, Entity player) {
		if (block instanceof BlockTrapDoor) {
			if (side < FIRST_WALL) {
				meta = TRAPDOOR[HorizontalFacing.getFacingTowards(player)] | (side == BOTTOM ? UPPER_TRAPDOOR : 0);
			}
			return world.isBlockIndirectlyGettingPowered(x, y, z) ? meta | OPEN_TRAPDOOR : meta;
		}
		if (block instanceof BlockRailBase) {
			return (HorizontalFacing.getFacingTowards(player) & 1) == 0 ? NORTH_SOUTH_RAIL : EAST_WEST_RAIL;
		}
		return meta;
	}
}
