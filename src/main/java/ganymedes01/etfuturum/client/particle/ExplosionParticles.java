package ganymedes01.etfuturum.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The smoke of explosions fills the hole evenly, and there is only so much of it however many blocks break.
 */
public final class ExplosionParticles {

	private static final int MAX_PER_TICK = 512;

	private static final List<Smoke> explosions = new ArrayList<>();
	private static int blocks;

	private ExplosionParticles() {
	}

	public static void add(double x, double y, double z, float size, int destroyedBlocks) {
		if (destroyedBlocks > 0) {
			explosions.add(new Smoke(x, y, z, size, destroyedBlocks));
			blocks += destroyedBlocks;
		}
	}

	/**
	 * @param show If the particles aren't reduced in the options
	 */
	public static void tick(World world, boolean show) {
		if (explosions.isEmpty()) {
			return;
		}
		if (show) {
			for (int i = Math.min(blocks, MAX_PER_TICK); i > 0; i--) {
				int block = world.rand.nextInt(blocks);
				for (Smoke smoke : explosions) {
					block -= smoke.blocks;
					if (block < 0) {
						smoke.spawn(world, world.rand);
						break;
					}
				}
			}
		}
		explosions.clear();
		blocks = 0;
	}

	private static final class Smoke {

		private final double x;
		private final double y;
		private final double z;
		private final float size;
		private final int blocks;

		private Smoke(double x, double y, double z, float size, int blocks) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.size = size;
			this.blocks = blocks;
		}

		private void spawn(World world, Random rand) {
			double directionX = rand.nextFloat() * 2 - 1;
			double directionY = rand.nextFloat() * 2 - 1;
			double directionZ = rand.nextFloat() * 2 - 1;
			double length = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
			if (length < 1.0E-5D) {
				return;
			}
			directionX /= length;
			directionY /= length;
			directionZ /= length;
			double part = Math.cbrt(rand.nextFloat());
			double distance = part * size;
			int blockX = MathHelper.floor_double(x + directionX * distance);
			int blockY = MathHelper.floor_double(y + directionY * distance);
			int blockZ = MathHelper.floor_double(z + directionZ * distance);
			if (world.getBlock(blockX, blockY, blockZ).getMaterial() != Material.air) {
				return;
			}
			double speed = 0.5D / (part + 0.1D) * rand.nextFloat() * rand.nextFloat() + 0.3D;
			boolean cloud = rand.nextBoolean();
			if (cloud) {
				distance /= 2;
			}
			world.spawnParticle(cloud ? "explode" : "smoke", x + directionX * distance, y + directionY * distance, z + directionZ * distance, directionX * speed, directionY * speed, directionZ * speed);
		}
	}
}
