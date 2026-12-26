package ganymedes01.etfuturum.world.nether.spawn;

import ganymedes01.etfuturum.entities.EntityStrider;
import ganymedes01.etfuturum.world.nether.biome.utils.NetherBiomeManager;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Keeps the mobs of warped forests and soul sand valleys apart, like the spawn_costs of 26.4.1: each mob has a charge, and another one can only
 * spawn where the sum of all charges divided by their distances is low enough.
 */
final class NetherSpawnCosts {

	static final NetherSpawnCosts INSTANCE = new NetherSpawnCosts();

	private final Cost warpedForest = new Cost(1, 0.12);
	private final Cost soulSandValley = new Cost(0.7, 0.15);

	/** The charges are only collected in ticks in which something could spawn, and only once in each. */
	private World world;
	private int tick;
	private int count;
	private int[] positions = new int[3 * 64];
	private double[] charges = new double[64];

	private NetherSpawnCosts() {
	}

	/**
	 * Mobs of other mods get the cost of the biome too, otherwise they would take all the room that the others have to leave.
	 */
	void setMobs() {
		warpedForest.setMobs(NetherBiomeManager.warpedForest, EntityEnderman.class);
		soulSandValley.setMobs(NetherBiomeManager.soulSandValley, EntitySkeleton.class, EntityGhast.class, EntityEnderman.class, EntityStrider.class);
		clear();
	}

	void clear() {
		world = null;
		count = 0;
	}

	/**
	 * @return null if it has none there
	 */
	private Cost getCost(EntityLiving mob, int x, int z) {
		Class<?> type = mob.getClass();
		if (!warpedForest.mobs.contains(type) && !soulSandValley.mobs.contains(type) || mob instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() != 0) {
			return null;
		}
		BiomeGenBase biome = mob.worldObj.getBiomeGenForCoords(x, z);
		Cost cost = biome == NetherBiomeManager.warpedForest ? warpedForest : biome == NetherBiomeManager.soulSandValley ? soulSandValley : null;
		return cost != null && cost.mobs.contains(type) ? cost : null;
	}

	boolean canSpawn(EntityLiving mob, int x, int y, int z) {
		Cost cost = getCost(mob, x, z);
		if (cost == null) {
			return true;
		}
		if (world != mob.worldObj || tick != NetherSpawnHandler.getTick()) {
			collect(mob.worldObj);
		}
		double limit = cost.budget / cost.charge;
		double sum = 0;
		for (int i = 0, j = 0; i < count; i++) {
			double distanceX = positions[j++] - x;
			double distanceY = positions[j++] - y;
			double distanceZ = positions[j++] - z;
			sum += charges[i] / Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ); //Infinite at the same place
			if (sum > limit) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Has to be called for each mob that spawned after {@link #canSpawn}.
	 */
	void onSpawned(EntityLiving mob) {
		if (world == mob.worldObj && tick == NetherSpawnHandler.getTick()) {
			add(mob);
		}
	}

	private void collect(World newWorld) {
		world = newWorld;
		tick = NetherSpawnHandler.getTick();
		count = 0;
		for (Object object : newWorld.loadedEntityList) {
			if (object instanceof EntityLiving mob && !mob.isDead && !isPersistent(mob)) {
				add(mob);
			}
		}
	}

	private void add(EntityLiving mob) {
		int x = MathHelper.floor_double(mob.posX);
		int z = MathHelper.floor_double(mob.posZ);
		Cost cost = getCost(mob, x, z);
		if (cost == null) {
			return;
		}
		if (count == charges.length) {
			charges = Arrays.copyOf(charges, count * 2);
			positions = Arrays.copyOf(positions, count * 2 * 3);
		}
		positions[count * 3] = x;
		positions[count * 3 + 1] = MathHelper.floor_double(mob.posY);
		positions[count * 3 + 2] = z;
		charges[count++] = cost.charge;
	}

	private static boolean isPersistent(EntityLiving mob) {
		return mob.isNoDespawnRequired() || mob.ridingEntity != null || mob instanceof EntityEnderman enderman && enderman.func_146080_bZ().getMaterial() != Material.air;
	}

	private static final class Cost {
		final double charge;
		final double budget;
		Set<Class<?>> mobs = Collections.emptySet();

		Cost(double charge, double budget) {
			this.charge = charge;
			this.budget = budget;
		}

		@SafeVarargs
		final void setMobs(BiomeGenBase biome, Class<? extends Entity>... own) {
			mobs = new HashSet<>();
			if (biome != null) {
				mobs.addAll(Arrays.asList(own));
				for (EnumCreatureType type : new EnumCreatureType[]{EnumCreatureType.monster, EnumCreatureType.creature}) {
					NetherSpawnLists.getList(biome, type).forEach(entry -> mobs.add(entry.entityClass));
				}
			}
		}
	}
}
