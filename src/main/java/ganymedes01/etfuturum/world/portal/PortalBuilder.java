package ganymedes01.etfuturum.world.portal;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.WorldServer;

/**
 * Creates the portal on the other side.
 */
final class PortalBuilder {

	static final int RADIUS = 16;

	private static final int WIDTH = 2;
	private static final int HEIGHT = 3;
	private static final int MIN_FORCED_Y = 70;
	private static final int[][] SPIRAL = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

	private final WorldServer world;
	private final int axis;
	/** Along the portal. */
	private final int stepX;
	private final int stepZ;

	private PortalBuilder(WorldServer world, int axis) {
		this.world = world;
		this.axis = axis;
		stepX = axis == PortalRect.AXIS_X ? 1 : 0;
		stepZ = 1 - stepX;
	}

	/**
	 * Chunks that were not there before are generated.
	 *
	 * @param axis The one of the portal on the side it comes from
	 */
	static PortalRect create(WorldServer world, int x, int y, int z, int axis, int radius) {
		for (int chunkX = x - radius >> 4; chunkX <= x + radius >> 4; chunkX++) {
			for (int chunkZ = z - radius >> 4; chunkZ <= z + radius >> 4; chunkZ++) {
				world.theChunkProviderServer.loadChunk(chunkX, chunkZ);
			}
		}
		return new PortalBuilder(world, axis).create(x, y, z, radius);
	}

	private PortalRect create(int originX, int originY, int originZ, int radius) {
		int minY = CompatBelowCore.getMinY(world);
		int maxY = world.provider.getActualHeight() - 1;
		int[] free = null;
		int[] narrow = null;
		long freeDistance = Long.MAX_VALUE;
		long narrowDistance = Long.MAX_VALUE;

		// In a spiral, as the first one of several at the same distance is taken
		int x = originX;
		int z = originZ;
		int leg = 0;
		int steps = 0;
		for (int i = (2 * radius + 1) * (2 * radius + 1); i > 0; i--) {
			for (int y = Math.min(maxY, world.getPrecipitationHeight(x, z)); y >= minY; y--) {
				if (!isReplaceable(x, y, z)) {
					continue;
				}
				int top = y;
				while (y > minY && isReplaceable(x, y - 1, z)) {
					y--;
				}
				if (y + HEIGHT + 1 > maxY || top > y && top - y < HEIGHT || !hasSpace(x, y, z, 0)) {
					continue;
				}
				long distance = square(x - originX) + square(y - originY) + square(z - originZ);
				if (distance < freeDistance && hasSpace(x, y, z, -1) && hasSpace(x, y, z, 1)) {
					freeDistance = distance;
					free = new int[]{x, y, z};
				}
				if (free == null && distance < narrowDistance) {
					narrowDistance = distance;
					narrow = new int[]{x, y, z};
				}
			}
			x += SPIRAL[leg % 4][0];
			z += SPIRAL[leg % 4][1];
			if (++steps > leg / 2) {
				leg++;
				steps = 0;
			}
		}

		int[] corner = free == null ? narrow : free;
		if (corner == null) {
			corner = new int[]{originX - stepX, MathHelper.clamp_int(originY, MIN_FORCED_Y, maxY - 9), originZ - stepZ};
			buildPlatform(corner);
		}
		buildPortal(corner);
		return new PortalRect(corner[0], corner[1], corner[2], axis, WIDTH, HEIGHT);
	}

	private void buildPlatform(int[] corner) {
		for (int side = -1; side <= 1; side++) {
			for (int along = 0; along < WIDTH; along++) {
				for (int up = -1; up < HEIGHT; up++) {
					world.setBlock(corner[0] + along * stepX + side * stepZ, corner[1] + up, corner[2] + along * stepZ + side * stepX, up < 0 ? Blocks.obsidian : Blocks.air);
				}
			}
		}
	}

	private void buildPortal(int[] corner) {
		for (int along = -1; along <= WIDTH; along++) {
			for (int up = -1; up <= HEIGHT; up++) {
				if (along == -1 || along == WIDTH || up == -1 || up == HEIGHT) {
					world.setBlock(corner[0] + along * stepX, corner[1] + up, corner[2] + along * stepZ, Blocks.obsidian);
				}
			}
		}
		for (int along = 0; along < WIDTH; along++) {
			for (int up = 0; up < HEIGHT; up++) {
				world.setBlock(corner[0] + along * stepX, corner[1] + up, corner[2] + along * stepZ, Blocks.portal, axis, 2);
			}
		}
	}

	/**
	 * @param side How far in front of or behind the portal
	 */
	private boolean hasSpace(int x, int y, int z, int side) {
		for (int along = -1; along <= WIDTH; along++) {
			int blockX = x + along * stepX + side * stepZ;
			int blockZ = z + along * stepZ + side * stepX;
			if (!world.getBlock(blockX, y - 1, blockZ).getMaterial().isSolid()) {
				return false;
			}
			for (int up = 0; up <= HEIGHT; up++) {
				if (!isReplaceable(blockX, y + up, blockZ)) {
					return false;
				}
			}
		}
		return true;
	}

	private boolean isReplaceable(int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		Material material = block.getMaterial();
		return material == Material.air || !material.isLiquid() && block.isReplaceable(world, x, y, z);
	}

	private static long square(long value) {
		return value * value;
	}
}
