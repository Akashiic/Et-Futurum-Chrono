package ganymedes01.etfuturum.blocks;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A plant that hangs from the block above it.
 */
public class BlockHangingPlant extends BlockSmallPlant {

	/**
	 * @param minY The height of the lower end, in pixels
	 */
	public BlockHangingPlant(String name, SoundType sound, boolean replaceable, int width, int minY) {
		super(name, sound, replaceable, width, 16);
		setBlockBounds((float) minX, minY / 16.0F, (float) minZ, (float) maxX, 1, (float) maxZ);
	}

	@Override
	public boolean canPlaceBlockAt(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).isReplaceable(world, x, y, z) && canBlockStay(world, x, y, z);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN);
	}
}
