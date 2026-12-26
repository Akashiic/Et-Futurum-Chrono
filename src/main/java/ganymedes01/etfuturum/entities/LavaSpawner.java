package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.eventhandler.Event.Result;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.WeightedRandom;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The spawner of 1.7.10 only puts animals on solid blocks. This one does the same for the striders in the list of animals of a biome, but in lava.
 */
public final class LavaSpawner {

	/** Like the other animals. */
	private static final int INTERVAL = 400;
	private static final int CHUNK_RADIUS = 7;
	private static final int CHUNKS_PER_CAP = 256;
	private static final int SPREAD = 6;
	private static final double MIN_DISTANCE = 24;
	private static final int NEW_CHUNK_TRIES = 4;
	private static final int NEW_CHUNK_SPREAD = 5;

	private LavaSpawner() {
	}

	/**
	 * Has to be called once in each tick of the world.
	 */
	public static void tick(WorldServer world) {
		if (!world.provider.isHellWorld || world.playerEntities.isEmpty() || world.getTotalWorldTime() % INTERVAL != 0 || !world.getGameRules().getGameRuleBooleanValue("doMobSpawning")
				|| !world.func_73046_m().getCanSpawnAnimals()) {
			return;
		}
		spawn(world);
	}

	/**
	 * @return How many striders have spawned, without the babies on their backs
	 */
	public static int spawn(WorldServer world) {
		Set<ChunkCoordIntPair> chunks = new LinkedHashSet<>();
		for (EntityPlayer player : world.playerEntities) {
			int chunkX = MathHelper.floor_double(player.posX) >> 4;
			int chunkZ = MathHelper.floor_double(player.posZ) >> 4;
			for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
				for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
					chunks.add(new ChunkCoordIntPair(chunkX + x, chunkZ + z));
				}
			}
		}
		int free = EnumCreatureType.creature.getMaxNumberOfCreature() * chunks.size() / CHUNKS_PER_CAP + 1 - world.countEntities(EnumCreatureType.creature, true);
		int spawned = 0;
		// otherwise the chunks in the northwest would always get them
		List<ChunkCoordIntPair> shuffledChunks = new ArrayList<>(chunks);
		Collections.shuffle(shuffledChunks, world.rand);
		for (ChunkCoordIntPair chunk : shuffledChunks) {
			if (spawned >= free) {
				break;
			}
			int x = (chunk.chunkXPos << 4) + world.rand.nextInt(16);
			int z = (chunk.chunkZPos << 4) + world.rand.nextInt(16);
			if (world.getChunkProvider().chunkExists(chunk.chunkXPos, chunk.chunkZPos)) {
				int y = getSurface(world, x, world.rand.nextInt(world.provider.getActualHeight()), z);
				if (y > 0) {
					spawned += spawnGroup(world, x, y, z);
				}
			}
		}
		return spawned;
	}

	/**
	 * Puts striders on the lava of a new chunk, for generators. Has to be called when the chunk and those around it have their blocks, like other animals.
	 * Only does something if the biome has striders in its list of animals.
	 *
	 * @param rand The one of the chunk
	 * @return How many striders have spawned, without the babies on their backs
	 */
	public static int spawnInNewChunk(WorldServer world, int chunkX, int chunkZ, Random rand) {
		if (!world.getGameRules().getGameRuleBooleanValue("doMobSpawning") || !world.func_73046_m().getCanSpawnAnimals()) {
			return 0;
		}
		int minX = chunkX << 4;
		int minZ = chunkZ << 4;
		BiomeGenBase biome = world.getBiomeGenForCoords(minX + 8, minZ + 8);
		List<BiomeGenBase.SpawnListEntry> entries = new ArrayList<>();
		for (Object entry : biome.getSpawnableList(EnumCreatureType.creature)) {
			if (((BiomeGenBase.SpawnListEntry) entry).itemWeight > 0) {
				entries.add((BiomeGenBase.SpawnListEntry) entry);
			}
		}
		if (entries.isEmpty()) {
			return 0;
		}
		int spawned = 0;
		while (rand.nextFloat() < biome.getSpawningChance()) {
			BiomeGenBase.SpawnListEntry entry = (BiomeGenBase.SpawnListEntry) WeightedRandom.getRandomItem(rand, entries);
			if (EntityStrider.class.isAssignableFrom(entry.entityClass)) {
				spawned += spawnNewGroup(world, minX, minZ, MathHelper.getRandomIntegerInRange(rand, entry.minGroupCount, entry.maxGroupCount), rand);
			}
		}
		return spawned;
	}

	private static int spawnNewGroup(WorldServer world, int minX, int minZ, int size, Random rand) {
		int startX = rand.nextInt(16);
		int startZ = rand.nextInt(16);
		int x = startX;
		int z = startZ;
		int spawned = 0;
		IEntityLivingData data = null;
		for (int i = 0; i < size; i++) {
			boolean hasSpawned = false;
			for (int tries = 0; tries < NEW_CHUNK_TRIES && !hasSpawned; tries++) {
				int y = getHighestSurface(world, minX + x, minZ + z);
				if (y > 0) {
					EntityStrider strider = new EntityStrider(world);
					double half = strider.width;
					strider.setLocationAndAngles(minX + MathHelper.clamp_double(x, half, 16 - half), y + EntityStrider.LAVA_HEIGHT, minZ + MathHelper.clamp_double(z, half, 16 - half), rand.nextFloat() * 360, 0);
					if (strider.getCanSpawnHere() && world.spawnEntityInWorld(strider)) {
						data = strider.onSpawnWithEgg(data);
						hasSpawned = true;
						spawned++;
					}
				}
				do {
					x = startX + rand.nextInt(NEW_CHUNK_SPREAD) - rand.nextInt(NEW_CHUNK_SPREAD);
					z = startZ + rand.nextInt(NEW_CHUNK_SPREAD) - rand.nextInt(NEW_CHUNK_SPREAD);
				} while (x < 0 || x > 15 || z < 0 || z > 15);
			}
		}
		return spawned;
	}

	/**
	 * @return The height of the first thing below the highest air under the ceiling, or -1 if it is not lava
	 */
	private static int getHighestSurface(WorldServer world, int x, int z) {
		int y = world.provider.getActualHeight() - 1;
		while (y > 0 && !world.isAirBlock(x, y, z)) {
			y--;
		}
		while (y > 0 && world.isAirBlock(x, y, z)) {
			y--;
		}
		return y > 0 && world.getBlock(x, y, z).getMaterial() == Material.lava ? y : -1;
	}

	private static int spawnGroup(WorldServer world, int x, int y, int z) {
		BiomeGenBase.SpawnListEntry entry = world.spawnRandomCreature(EnumCreatureType.creature, x, y, z);
		if (entry == null || !EntityStrider.class.isAssignableFrom(entry.entityClass)) {
			return 0;
		}
		int size = MathHelper.getRandomIntegerInRange(world.rand, entry.minGroupCount, entry.maxGroupCount);
		int spawned = 0;
		IEntityLivingData data = null;
		for (int i = 0; i < size; i++) {
			if (i > 0) {
				x += world.rand.nextInt(SPREAD) - world.rand.nextInt(SPREAD);
				z += world.rand.nextInt(SPREAD) - world.rand.nextInt(SPREAD);
			}
			if (!world.blockExists(x, y, z) || getSurface(world, x, y, z) != y || isTooClose(world, x, y, z)) {
				continue;
			}
			EntityLiving entity = new EntityStrider(world);
			entity.setLocationAndAngles(x + 0.5D, y + EntityStrider.LAVA_HEIGHT, z + 0.5D, world.rand.nextFloat() * 360, 0);
			Result result = ForgeEventFactory.canEntitySpawn(entity, world, x + 0.5F, y, z + 0.5F);
			if ((result == Result.ALLOW || result == Result.DEFAULT && entity.getCanSpawnHere()) && world.spawnEntityInWorld(entity)) {
				spawned++;
				if (!ForgeEventFactory.doSpecialSpawn(entity, world, x + 0.5F, y, z + 0.5F)) {
					data = entity.onSpawnWithEgg(data);
				}
			}
		}
		return spawned;
	}

	/**
	 * @return The height of the highest lava block above, or -1 if there is no lava with air on top of it
	 */
	private static int getSurface(WorldServer world, int x, int y, int z) {
		if (world.getBlock(x, y, z).getMaterial() != Material.lava) {
			return -1;
		}
		while (world.getBlock(x, y + 1, z).getMaterial() == Material.lava) {
			y++;
		}
		return world.isAirBlock(x, y + 1, z) ? y : -1;
	}

	private static boolean isTooClose(WorldServer world, int x, int y, int z) {
		ChunkCoordinates spawn = world.getSpawnPoint();
		return spawn.getDistanceSquared(x, y, z) < MIN_DISTANCE * MIN_DISTANCE || world.getClosestPlayer(x + 0.5D, y, z + 0.5D, MIN_DISTANCE) != null;
	}
}
