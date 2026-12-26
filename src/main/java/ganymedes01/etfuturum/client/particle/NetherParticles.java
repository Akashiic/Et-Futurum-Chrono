package ganymedes01.etfuturum.client.particle;

import ganymedes01.etfuturum.client.NetherAmbience;
import ganymedes01.etfuturum.core.utils.RandomXoshiro256StarStar;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The spores and ashes in the air of the biomes of the Nether.
 */
public class NetherParticles {

	/**
	 * How many random blocks are ticked for each of the two distances.
	 */
	private static final int TRIES = 667;
	private static final int NEAR = 16;
	private static final int FAR = 32;
	private static final float MAX_CHANCE = NetherAmbience.BASALT_DELTAS.particleChance;
	private static final double SKIP_FACTOR = 1 / Math.log(1 - MAX_CHANCE);

	private static final int DECREASED = 1;
	private static final int MINIMAL = 2;

	private final Random rand = new RandomXoshiro256StarStar();

	public void tick(Minecraft mc, World world, EntityLivingBase viewer) {
		if (viewer == null || mc.gameSettings.particleSetting == MINIMAL) {
			return;
		}
		spawnParticles(mc, world, viewer, NEAR);
		spawnParticles(mc, world, viewer, FAR);
	}

	/**
	 * Most tries would fail even with the highest chance of all biomes. Those are skipped without looking at the world, how many there are until
	 * the next one that doesn't is random too.
	 */
	private void spawnParticles(Minecraft mc, World world, EntityLivingBase viewer, int range) {
		int centerX = MathHelper.floor_double(viewer.posX);
		int centerY = MathHelper.floor_double(viewer.boundingBox.minY);
		int centerZ = MathHelper.floor_double(viewer.posZ);
		for (int i = getSkipped(); i < TRIES; i += 1 + getSkipped()) {
			int x = centerX + rand.nextInt(range) - rand.nextInt(range);
			int y = centerY + rand.nextInt(range) - rand.nextInt(range);
			int z = centerZ + rand.nextInt(range) - rand.nextInt(range);
			NetherAmbience ambience = NetherAmbience.of(world.getBiomeGenForCoords(x, z));
			if (rand.nextFloat() * MAX_CHANCE >= ambience.particleChance || mc.gameSettings.particleSetting == DECREASED && rand.nextInt(3) == 0) {
				continue;
			}
			double posX = x + rand.nextDouble();
			double posY = y + rand.nextDouble();
			double posZ = z + rand.nextDouble();
			if (viewer.getDistanceSq(posX, posY, posZ) <= FAR * FAR && !isFullBlock(world, x, y, z)) {
				spawnParticle(world, ambience, posX, posY, posZ);
			}
		}
	}

	private int getSkipped() {
		return (int) Math.min(Math.log(1 - rand.nextDouble()) * SKIP_FACTOR, TRIES);
	}

	private static boolean isFullBlock(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block.getMaterial() == Material.air) {
			return false;
		}
		if (block.isOpaqueCube()) {
			return true;
		}
		AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, x, y, z);
		return box != null && box.minX <= x && box.minY <= y && box.minZ <= z && box.maxX >= x + 1 && box.maxY >= y + 1 && box.maxZ >= z + 1;
	}

	private static void spawnParticle(World world, NetherAmbience ambience, double x, double y, double z) {
		switch (ambience) {
			case CRIMSON_FOREST -> CustomParticles.spawnCrimsonSpore(world, x, y, z);
			case WARPED_FOREST -> CustomParticles.spawnWarpedSpore(world, x, y, z);
			case SOUL_SAND_VALLEY -> CustomParticles.spawnAshParticle(world, x, y, z, false);
			case BASALT_DELTAS -> CustomParticles.spawnAshParticle(world, x, y, z, true);
			default -> {
			}
		}
	}
}
