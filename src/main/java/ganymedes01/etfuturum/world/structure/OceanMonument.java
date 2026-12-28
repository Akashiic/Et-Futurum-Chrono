package ganymedes01.etfuturum.world.structure;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.EntityElderGuardian;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiomeManager;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class OceanMonument {

	private static final List<BiomeGenBase> validBiomes = Arrays.asList(BiomeGenBase.ocean, BiomeGenBase.deepOcean, BiomeGenBase.river, BiomeGenBase.frozenOcean, BiomeGenBase.frozenRiver);
	private static final Long2IntOpenHashMap map = new Long2IntOpenHashMap(26000);

	public static final int WIDTH = 58;
	public static final int HEIGHT = 23;
	/** How many chunks it can reach beyond the one it belongs to. */
	public static final int CHUNKS = 5;
	private static final int SPACING = 32;
	private static final int SEPARATION = 5;
	private static final int WATER = 6;
	/** In the room at the top and in both wings. */
	private static final int[][] ELDERS = {{28, 14, 29}, {12, 3, 40}, {45, 3, 40}};
	private static final int ELDER_SPACE = 2;
	/** Only every one of this many blocks is looked at to recognize a monument. */
	private static final int SAMPLE_STEP = 97;
	private static final float MIN_MATCH = 0.4F;

	public static void makeMap() {
		try {
			InputStream is = EtFuturum.class.getResourceAsStream("/assets/ocean_monument.txt");
			BufferedReader br = new BufferedReader(new InputStreamReader(is));

			String s;
			while ((s = br.readLine()) != null) {
				String[] data = s.split("-");
				data[0] = data[0].trim();
				data[0] = data[0].substring(1, data[0].length() - 1);

				data[1] = data[1].trim();

				String[] coords = data[0].split(",");

				final int x = Integer.parseInt(coords[0].trim());
				final int y = Integer.parseInt(coords[1].trim());
				final int z = Integer.parseInt(coords[2].trim());
				final long key = CoordinatePacker.pack(x, y, z);
				final int value = Integer.parseInt(data[1]);

				map.put(key, value);
			}

			br.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void buildTemple(World world, int x, int y, int z) {
		if (world.isRemote)
			return;

		for (Long2IntMap.Entry entry : map.long2IntEntrySet()) {
			final long pos = entry.getLongKey();
			final int value = entry.getIntValue();
			final int posX = CoordinatePacker.unpackX(pos);
			final int posY = CoordinatePacker.unpackY(pos);
			final int posZ = CoordinatePacker.unpackZ(pos);

			Block block = null;
			int meta = 0;
			switch (value) {
				case 0:
				case 1:
				case 2:
					block = ModBlocks.PRISMARINE_BLOCK.get();
					meta = value;
					break;
				case 3:
					block = ModBlocks.SEA_LANTERN.get();
					break;
				case 4:
					block = Blocks.gold_block;
					break;
				case 5:
					block = ConfigBlocksItems.enableSponge ? ModBlocks.SPONGE.get() : Blocks.sponge;
					meta = 1;
					break;
				case WATER:
					block = Blocks.water;
					break;
			}

			if (block != null)
				world.setBlock(posX + x, posY + y, posZ + z, block, meta, 2);
		}

		for (int i = 0; i < 7; i++) {
			generatePillar(world, x + 5 * i + 4 * i, y, z, ModBlocks.PRISMARINE_BLOCK.get(), 1);
			generatePillar(world, x, y, z + 5 * i + 4 * i, ModBlocks.PRISMARINE_BLOCK.get(), 1);
			generatePillar(world, x + 54, y, z + 5 * i + 4 * i, ModBlocks.PRISMARINE_BLOCK.get(), 1);
			if (i != 3)
				generatePillar(world, x + 5 * i + 4 * i, y, z + 54, ModBlocks.PRISMARINE_BLOCK.get(), 1);
		}
	}

	/**
	 * Only for a monument that was just built.
	 */
	public static void spawnElders(World world, int x, int y, int z) {
		for (int[] place : ELDERS) {
			clearSpace(world, x, y, z, place);
			EntityElderGuardian elder = new EntityElderGuardian(world);
			elder.setLocationAndAngles(x + place[0] + 0.5D, y + place[1], z + place[2] + 0.5D, 0, 0);
			elder.onSpawnWithEgg(null);
			world.spawnEntityInWorld(elder);
		}
	}

	/**
	 * Some blocks in the rooms are not a part of the building, so there can be sand or stone from the bottom of the ocean.
	 */
	private static void clearSpace(World world, int x, int y, int z, int[] place) {
		for (int i = place[0] - ELDER_SPACE; i <= place[0] + ELDER_SPACE; i++) {
			for (int j = place[1]; j <= place[1] + ELDER_SPACE; j++) {
				for (int k = place[2] - ELDER_SPACE; k <= place[2] + ELDER_SPACE; k++) {
					if (!map.containsKey(CoordinatePacker.pack(i, j, k))) {
						world.setBlock(x + i, y + j, z + k, Blocks.water, 0, 2);
					}
				}
			}
		}
	}

	private static void generatePillar(World world, int x, int y, int z, Block block, int meta) {
		for (int i = 1; i <= 5; i++)
			generatePillarSection(world, x, y - i, z, block, meta);
		y -= 5;

		for (; y >= 0; y--) {
			generatePillarSection(world, x, y, z, block, meta);
			for (int i = 0; i < 4; i++)
				for (int k = 0; k < 4; k++)
					if (world.getBlock(x + i, y, z).getMaterial() != Material.water && y > 3) {
						generatePillarSection(world, x, y - 1, z, block, meta);
						generatePillarSection(world, x, y - 2, z, block, meta);
						return;
					}
		}
	}

	private static void generatePillarSection(World world, int x, int y, int z, Block block, int meta) {
		for (int i = 0; i < 4; i++)
			for (int k = 0; k < 4; k++)
				if (world.getBlock(x + i, y, z).getBlockHardness(world, x + i, y, z + k) > 0)
					world.setBlock(x + i, y, z + k, block, meta, 2);
	}

	public static void generateFile(World world, int x, int y, int z, String path) {
		try {
			BufferedWriter bw = new BufferedWriter(new FileWriter(new File(path)));

			for (int i = 0; i < 58; i++)
				for (int j = 0; j < 31 - 9; j++)
					for (int k = 0; k < 58; k++) {
						Block b = world.getBlock(x + i, y + j, z + k);
						int meta = world.getBlockMetadata(x + i, y + j, z + k);

						String s = "(" + i + ", " + j + ", " + k + ") - ";
						if (b == ModBlocks.PRISMARINE_BLOCK.get())
							s += meta;
						else if (b == ModBlocks.SEA_LANTERN.get())
							s += 3;
						else if (b == Blocks.gold_block)
							s += 4;
						else if (b == Blocks.sponge)
							s += 5;
						else if (b == Blocks.stained_glass)
							s += 6;
						else
							s = null;

						if (s != null) {
							bw.write(s);
							bw.newLine();
						}
					}

			bw.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static boolean canSpawnAt(World worldObj, int chunkX, int chunkZ) {
		return canSpawnAt(worldObj, chunkX, chunkZ, false);
	}

	public static boolean canLocateAt(World world, int chunkX, int chunkZ) {
		return canSpawnAt(world, chunkX, chunkZ, true);
	}

	private static boolean canSpawnAt(World worldObj, int chunkX, int chunkZ, boolean locating) {
		int cellX = getCell(chunkX);
		int cellZ = getCell(chunkZ);
		Random random = locating ? getRandom(worldObj, cellX, cellZ) : worldObj.setRandomSeed(cellX, cellZ, 10387313);
		ChunkCoordIntPair chunk = getChunkInCell(random, cellX, cellZ);
		return chunk.chunkXPos == chunkX && chunk.chunkZPos == chunkZ && hasValidBiomes(worldObj, chunk);
	}

	/**
	 * Every square of this many chunks can have one monument.
	 */
	public static int getCell(int chunk) {
		return Math.floorDiv(chunk, SPACING);
	}

	/**
	 * @return The chunk of that cell where a monument is generated, or null if there is none
	 */
	public static ChunkCoordIntPair getChunkInCell(World world, int cellX, int cellZ) {
		ChunkCoordIntPair chunk = getChunkInCell(getRandom(world, cellX, cellZ), cellX, cellZ);
		return hasValidBiomes(world, chunk) ? chunk : null;
	}

	/**
	 * Draws the same numbers as {@link World#setRandomSeed} without changing the random of the world. The one of Crucible is of a class of its own, whose numbers are others.
	 */
	private static Random getRandom(World world, int cellX, int cellZ) {
		Random random = createLike(world.rand);
		random.setSeed(cellX * 341873128712L + cellZ * 132897987541L + world.getWorldInfo().getSeed() + 10387313L);
		return random;
	}

	private static Random createLike(Random random) {
		if (random.getClass() != Random.class) {
			try {
				return random.getClass().getConstructor().newInstance();
			} catch (ReflectiveOperationException e) {
				//Then its numbers can't be known
			}
		}
		return new Random();
	}

	private static ChunkCoordIntPair getChunkInCell(Random random, int cellX, int cellZ) {
		int range = SPACING - SEPARATION;
		int x = cellX * SPACING + (random.nextInt(range) + random.nextInt(range)) / 2;
		int z = cellZ * SPACING + (random.nextInt(range) + random.nextInt(range)) / 2;
		return new ChunkCoordIntPair(x, z);
	}

	private static boolean isDeepOcean(BiomeGenBase biome) {
		return biome == BiomeGenBase.deepOcean || biome instanceof OverworldBiome own && own.name.startsWith("deep_") && own.name.endsWith("_ocean");
	}

	private static List<BiomeGenBase> getValidBiomes() {
		if (OverworldBiomeManager.getNewBiomes().isEmpty()) {
			return validBiomes;
		}
		List<BiomeGenBase> biomes = new ArrayList<>(validBiomes);
		for (OverworldBiome biome : OverworldBiomeManager.getNewBiomes()) {
			if (biome.name.endsWith("_ocean")) {
				biomes.add(biome);
			}
		}
		return biomes;
	}

	private static boolean hasValidBiomes(World world, ChunkCoordIntPair chunk) {
		int x = chunk.chunkXPos * 16 + 8;
		int z = chunk.chunkZPos * 16 + 8;
		return isDeepOcean(world.getWorldChunkManager().getBiomeGenAt(x, z)) && world.getWorldChunkManager().areBiomesViable(x, z, 29, getValidBiomes());
	}

	/**
	 * @return If a monument that belongs to that chunk would be loaded completely
	 */
	public static boolean isLoaded(World world, ChunkCoordIntPair chunk) {
		for (int x = 0; x <= CHUNKS; x++) {
			for (int z = 0; z <= CHUNKS; z++) {
				if (!world.getChunkProvider().chunkExists(chunk.chunkXPos + x, chunk.chunkZPos + z)) {
					return false;
				}
			}
		}
		return world.getChunkFromChunkCoords(chunk.chunkXPos, chunk.chunkZPos).isTerrainPopulated;
	}

	/**
	 * The exact place of a monument in its chunk is random, so this looks for the blocks. It still finds monuments that are partly torn down.
	 *
	 * @return Its lowest corner, or null if there is no monument
	 */
	public static BlockPos findOrigin(World world, ChunkCoordIntPair chunk) {
		LongList solid = new LongArrayList();
		LongList water = new LongArrayList();
		int index = 0;
		for (Long2IntMap.Entry entry : map.long2IntEntrySet()) {
			if (index++ % SAMPLE_STEP == 0) {
				if (entry.getIntValue() == WATER) {
					water.add(entry.getLongKey());
				} else if (entry.getIntValue() < 3) {
					solid.add(entry.getLongKey());
				}
			}
		}
		BlockPos best = null;
		int bestScore = (int) (solid.size() * MIN_MATCH);
		for (int x = chunk.chunkXPos * 16 + 8; x < chunk.chunkXPos * 16 + 24; x++) {
			for (int z = chunk.chunkZPos * 16 + 8; z < chunk.chunkZPos * 16 + 24; z++) {
				int top = world.getChunkFromBlockCoords(x, z).getTopFilledSegment() + 15;
				while (top > 0 && !isPrismarine(world, x, top, z)) {
					top--;
				}
				if (top < 1) {
					continue;
				}
				// The wall around it is two blocks high
				int score = countPrismarine(world, x, top - 1, z, solid);
				if (score > bestScore) {
					score -= countPrismarine(world, x, top - 1, z, water);
				}
				if (score > bestScore) {
					bestScore = score;
					best = new BlockPos(x, top - 1, z);
				}
			}
		}
		return best;
	}

	private static int countPrismarine(World world, int x, int y, int z, LongList positions) {
		int count = 0;
		for (int i = 0; i < positions.size(); i++) {
			long pos = positions.getLong(i);
			if (isPrismarine(world, x + CoordinatePacker.unpackX(pos), y + CoordinatePacker.unpackY(pos), z + CoordinatePacker.unpackZ(pos))) {
				count++;
			}
		}
		return count;
	}

	private static boolean isPrismarine(World world, int x, int y, int z) {
		return world.getBlock(x, y, z) == ModBlocks.PRISMARINE_BLOCK.get();
	}
}
