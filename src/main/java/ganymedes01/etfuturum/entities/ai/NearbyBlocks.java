package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.Entity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Looks for blocks around mobs. That is not cheap, so it needs a cooldown.
 */
public final class NearbyBlocks {

	@FunctionalInterface
	public interface BlockFilter {
		boolean matches(World world, int x, int y, int z);
	}

	private NearbyBlocks() {
	}

	/**
	 * @return The nearest block that matches, or null if there is none
	 */
	public static ChunkCoordinates findNearest(Entity entity, int range, int height, BlockFilter filter) {
		World world = entity.worldObj;
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		ChunkCoordinates nearest = null;
		int nearestDistance = Integer.MAX_VALUE;
		if (!world.checkChunksExist(x - range, y, z - range, x + range, y, z + range)) {
			return null;
		}
		for (int i = -range; i <= range; i++) {
			for (int k = -range; k <= range; k++) {
				for (int j = -height; j <= height; j++) {
					int distance = i * i + j * j + k * k;
					if (distance < nearestDistance && filter.matches(world, x + i, y + j, z + k)) {
						nearest = new ChunkCoordinates(x + i, y + j, z + k);
						nearestDistance = distance;
					}
				}
			}
		}
		return nearest;
	}
}
