package ganymedes01.etfuturum.entities.ai;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Looks for blocks around mobs. That is not cheap, so it needs a cooldown.
 */
public final class NearbyBlocks {

	@FunctionalInterface
	public interface BlockFilter {
		boolean matches(Block block, World world, int x, int y, int z);
	}

	private NearbyBlocks() {
	}

	/**
	 * It reads the sections of the chunks directly, because a mob looks at more than two thousand blocks at once.
	 *
	 * @param filter It never gets to see air
	 * @return The nearest block that matches, or null if there is none
	 */
	public static ChunkCoordinates findNearest(Entity entity, int range, int height, BlockFilter filter) {
		World world = entity.worldObj;
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		if (!world.checkChunksExist(x - range, y, z - range, x + range, y, z + range)) {
			return null;
		}
		ChunkCoordinates nearest = null;
		int nearestDistance = Integer.MAX_VALUE;
		for (int chunkX = x - range >> 4; chunkX <= x + range >> 4; chunkX++) {
			for (int chunkZ = z - range >> 4; chunkZ <= z + range >> 4; chunkZ++) {
				ExtendedBlockStorage[] sections = world.getChunkFromChunkCoords(chunkX, chunkZ).getBlockStorageArray();
				int startX = Math.max(x - range, chunkX << 4);
				int endX = Math.min(x + range, (chunkX << 4) + 15);
				int startZ = Math.max(z - range, chunkZ << 4);
				int endZ = Math.min(z + range, (chunkZ << 4) + 15);
				for (int blockY = y - height; blockY <= y + height; blockY++) {
					// Other mods can add blocks below or above the sections of the chunk
					boolean hasSection = blockY >= 0 && blockY >> 4 < sections.length;
					ExtendedBlockStorage section = hasSection ? sections[blockY >> 4] : null;
					if (hasSection && (section == null || section.isEmpty())) {
						blockY |= 15;
						continue;
					}
					for (int blockZ = startZ; blockZ <= endZ; blockZ++) {
						for (int blockX = startX; blockX <= endX; blockX++) {
							Block block = hasSection ? section.getBlockByExtId(blockX & 15, blockY & 15, blockZ & 15) : world.getBlock(blockX, blockY, blockZ);
							if (block == Blocks.air || !filter.matches(block, world, blockX, blockY, blockZ)) {
								continue;
							}
							int distance = getDistance(blockX - x, blockY - y, blockZ - z);
							if (distance < nearestDistance) {
								nearest = new ChunkCoordinates(blockX, blockY, blockZ);
								nearestDistance = distance;
							}
						}
					}
				}
			}
		}
		return nearest;
	}

	private static int getDistance(int x, int y, int z) {
		return x * x + y * y + z * z;
	}
}
