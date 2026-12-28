package ganymedes01.etfuturum.entities.villager.routine;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Random places on the ground to walk to.
 */
final class RandomPlaces {

	private static final int ATTEMPTS = 10;
	private static final double RIGHT_ANGLE = Math.PI / 2;

	private RandomPlaces() {
	}

	/**
	 * @return null if there was none after a few attempts
	 */
	static ChunkCoordinates findOnLand(VillagerMind mind, int range, int height) {
		return findOnLand(mind.villager.worldObj, mind.getBlock(), mind.random, range, height);
	}

	static ChunkCoordinates findOnLand(World world, ChunkCoordinates from, Random random, int range, int height) {
		for (int i = 0; i < ATTEMPTS; i++) {
			ChunkCoordinates pos = checkLand(world, from.posX + getOffset(random, range), from.posY + getOffset(random, height), from.posZ + getOffset(random, range));
			if (pos != null) {
				return pos;
			}
		}
		return null;
	}

	private static int getOffset(Random random, int range) {
		return random.nextInt(2 * range + 1) - range;
	}

	/**
	 * In the direction away from there, at most a right angle off.
	 */
	static ChunkCoordinates findAwayFrom(VillagerMind mind, int range, int height, double x, double z) {
		for (int i = 0; i < ATTEMPTS; i++) {
			ChunkCoordinates pos = getInDirection(mind.villager, range, height, mind.villager.posX - x, mind.villager.posZ - z);
			pos = pos == null ? null : checkLand(mind.villager.worldObj, pos.posX, pos.posY, pos.posZ);
			if (pos != null) {
				return pos;
			}
		}
		return null;
	}

	static ChunkCoordinates findTowards(VillagerMind mind, int range, int height, ChunkCoordinates target) {
		return findTowards(mind.villager, range, height, target);
	}

	/**
	 * Also in water, because the way may lead through it.
	 */
	static ChunkCoordinates findTowards(EntityLiving entity, int range, int height, ChunkCoordinates target) {
		World world = entity.worldObj;
		for (int i = 0; i < ATTEMPTS; i++) {
			ChunkCoordinates pos = getInDirection(entity, range, height, target.posX + 0.5D - entity.posX, target.posZ + 0.5D - entity.posZ);
			if (pos != null && world.blockExists(pos.posX, 0, pos.posZ) && isStable(world, pos.posX, pos.posY, pos.posZ) && !isDangerous(world, pos.posX, pos.posY, pos.posZ)) {
				return pos;
			}
		}
		return null;
	}

	private static ChunkCoordinates getInDirection(EntityLiving entity, int range, int height, double x, double z) {
		Random random = entity.getRNG();
		double angle = Math.atan2(z, x) + (2 * random.nextFloat() - 1) * RIGHT_ANGLE;
		double distance = Math.sqrt(random.nextDouble()) * Math.sqrt(2) * range;
		double offsetX = distance * Math.cos(angle);
		double offsetZ = distance * Math.sin(angle);
		if (Math.abs(offsetX) > range || Math.abs(offsetZ) > range) {
			return null;
		}
		return new ChunkCoordinates(MathHelper.floor_double(entity.posX + offsetX), Target.blockOf(entity).posY + getOffset(random, height), MathHelper.floor_double(entity.posZ + offsetZ));
	}

	private static ChunkCoordinates checkLand(World world, int x, int y, int z) {
		if (!world.blockExists(x, 0, z) || !isStable(world, x, y, z)) {
			return null;
		}
		while (y < world.getHeight() && world.getBlock(x, y, z).getMaterial().isSolid()) {
			y++;
		}
		return world.getBlock(x, y, z).getMaterial() == Material.water || isDangerous(world, x, y, z) ? null : new ChunkCoordinates(x, y, z);
	}

	private static boolean isStable(World world, int x, int y, int z) {
		Block ground = world.getBlock(x, y - 1, z);
		return ground.isOpaqueCube() && ground.getMaterial() != Material.leaves; //Leaves are opaque on servers only
	}

	private static boolean isDangerous(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.getMaterial() == Material.lava || block.getMaterial() == Material.fire || block.getMaterial() == Material.cactus;
	}
}
