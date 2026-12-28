package ganymedes01.etfuturum.tileentities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.world.structure.StructureOrientation;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import java.util.ArrayList;
import java.util.List;

/**
 * Base for blocks that show the outline of a structure next to them.
 */
public abstract class TileEntityStructureArea extends TileEntitySynced implements IEditableTile {

	protected static final int OUTLINE_COLOR = 0xE5E5E5;
	private static final double RENDER_DISTANCE = 96;

	/**
	 * @return The color of the outline as RGB, or -1 if there is none
	 */
	public abstract int getOutlineColor();

	/**
	 * @return If blocks that can't be seen are marked
	 */
	public abstract boolean showsInvisibleBlocks();

	protected abstract int[] getOffset();

	protected abstract int[] getSize();

	protected abstract StructureOrientation getOrientation();

	/**
	 * @return The first and the last block of the structure, relative to this block, or null if the size isn't known
	 */
	public int[] getArea() {
		int[] offset = getOffset();
		int[] size = getSize();
		if (size[0] < 1 || size[1] < 1 || size[2] < 1) {
			return null;
		}
		int endX = getOrientation().getX(size[0] - 1, size[2] - 1);
		int endZ = getOrientation().getZ(size[0] - 1, size[2] - 1);
		return new int[]{offset[0] + Math.min(0, endX), offset[1], offset[2] + Math.min(0, endZ), offset[0] + Math.max(0, endX), offset[1] + size[1] - 1, offset[2] + Math.max(0, endZ)};
	}

	/**
	 * The list of the world only has the tile entities that update, so it looks for them in the chunks that are loaded.
	 */
	protected <T extends TileEntity> List<T> findTiles(Class<T> type, int minX, int minZ, int maxX, int maxZ) {
		List<T> result = new ArrayList<>();
		for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
			for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
				if (!worldObj.getChunkProvider().chunkExists(chunkX, chunkZ)) {
					continue;
				}
				for (Object object : worldObj.getChunkFromChunkCoords(chunkX, chunkZ).chunkTileEntityMap.values()) {
					TileEntity tile = (TileEntity) object;
					if (type.isInstance(tile) && !tile.isInvalid() && tile.xCoord >= minX && tile.xCoord <= maxX && tile.zCoord >= minZ && tile.zCoord <= maxZ) {
						result.add(type.cast(tile));
					}
				}
			}
		}
		return result;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public AxisAlignedBB getRenderBoundingBox() {
		return INFINITE_EXTENT_AABB;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared() {
		return RENDER_DISTANCE * RENDER_DISTANCE;
	}
}
