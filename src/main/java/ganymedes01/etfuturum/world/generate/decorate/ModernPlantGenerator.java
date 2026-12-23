package ganymedes01.etfuturum.world.generate.decorate;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockBigDripleaf;
import ganymedes01.etfuturum.blocks.BlockPaleHangingMoss;
import ganymedes01.etfuturum.blocks.BlockPaleMossCarpet;
import ganymedes01.etfuturum.blocks.BlockSmallDripleaf;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import ganymedes01.etfuturum.world.SurvivalSources;
import ganymedes01.etfuturum.world.generate.GenerationWindow;
import ganymedes01.etfuturum.world.generate.NaturalBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Generates the plants that newer versions added to old biomes, or to new biomes which have something similar here.
 */
public final class ModernPlantGenerator {

	private static final int MAX_SPREAD = 7;
	private static final int SHELF_MUSHROOM_GROWN = 4;
	private static final float HANGING_MOSS_CHANCE = 0.12F;
	private static final int MAX_HANGING_MOSS = 4;

	private ModernPlantGenerator() {
	}

	/**
	 * Adds the plants that can appear when bone meal is used on grass.
	 */
	public static void init() {
		if (ModBlocks.WILDFLOWERS.isEnabled()) {
			for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
				if (biome != null && isBirchForest(biome)) {
					for (int facing = 0; facing < 4; facing++) {
						biome.addFlower(ModBlocks.WILDFLOWERS.get(), facing * 4, 1);
					}
				}
			}
		}
	}

	private static boolean isBirchForest(BiomeGenBase biome) {
		int id = biome.biomeID % 128;
		return id == BiomeGenBase.birchForest.biomeID || id == BiomeGenBase.birchForestHills.biomeID;
	}

	public static void generate(World world, Random rand, int chunkX, int chunkZ) {
		if (!ConfigWorld.modernPlantWorldgen) {
			return;
		}
		int x = (chunkX << 4) + rand.nextInt(16) + 8;
		int z = (chunkZ << 4) + rand.nextInt(16) + 8;
		BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
		boolean cold = isType(biome, Type.SNOWY);
		boolean forest = isType(biome, Type.FOREST) && !isType(biome, Type.JUNGLE);
		boolean conifers = isType(biome, Type.CONIFEROUS);

		if (isType(biome, Type.SANDY) || isType(biome, Type.MESA)) {
			if (rand.nextInt(isType(biome, Type.MESA) ? 6 : 3) == 0) {
				patch(world, rand, x, z, 64, MAX_SPREAD, (px, py, pz) -> place(world, px, py, pz, rand.nextInt(4) == 0 ? ModBlocks.TALL_DRY_GRASS : ModBlocks.SHORT_DRY_GRASS, 0));
			}
			generateCactusFlowers(world, rand, chunkX, chunkZ);
			return;
		}
		if (!cold && !isType(biome, Type.JUNGLE) && (forest || isType(biome, Type.PLAINS) || isType(biome, Type.RIVER)) && rand.nextInt(4) == 0) {
			patch(world, rand, x, z, 24, 5, (px, py, pz) -> place(world, px, py, pz, ModBlocks.BUSH, 0));
		}
		if (!cold && rand.nextInt(isType(biome, Type.SWAMP) ? 2 : 3) == 0) {
			patch(world, rand, x, z, 40, MAX_SPREAD, (px, py, pz) -> {
				if (isNextToWater(world, px, py - 1, pz) && rand.nextInt(3) != 0) {
					place(world, px, py, pz, ModBlocks.FIREFLY_BUSH, 0);
				}
			});
		}
		if (forest && !cold && !conifers) {
			boolean dense = isType(biome, Type.SPOOKY);
			if (dense || rand.nextInt(4) == 0) {
				patch(world, rand, x, z, dense ? 64 : 32, MAX_SPREAD, (px, py, pz) -> place(world, px, py, pz, ModBlocks.LEAF_LITTER, rand.nextInt(16)));
			}
			if (!dense && rand.nextInt(8) == 0) {
				patch(world, rand, x, z, 8, MAX_SPREAD, (px, py, pz) -> place(world, px, py, pz, ModBlocks.RED_SHRUB, 0));
			}
		}
		if (isBirchForest(biome) && rand.nextInt(2) == 0) {
			patch(world, rand, x, z, 64, 6, (px, py, pz) -> place(world, px, py, pz, ModBlocks.WILDFLOWERS, rand.nextInt(16)));
		}
		if (isType(biome, Type.JUNGLE) && ConfigWorld.lushCaveRarity > 0 && rand.nextInt(ConfigWorld.lushCaveRarity) == 0) {
			generateLushCave(world, rand, new GenerationWindow(chunkX, chunkZ));
		}
	}

	private static boolean isType(BiomeGenBase biome, Type type) {
		return BiomeDictionary.isBiomeOfType(biome, type);
	}

	private interface Placer {
		void place(int x, int y, int z);
	}

	/**
	 * Calls the placer for random positions on the ground that have nothing on them.
	 */
	private static void patch(World world, Random rand, int x, int z, int tries, int spread, Placer placer) {
		for (int i = 0; i < tries; i++) {
			int posX = x + rand.nextInt(spread + 1) - rand.nextInt(spread + 1);
			int posZ = z + rand.nextInt(spread + 1) - rand.nextInt(spread + 1);
			int posY = world.getTopSolidOrLiquidBlock(posX, posZ);
			if (posY > 0 && world.isAirBlock(posX, posY, posZ)) {
				placer.place(posX, posY, posZ);
			}
		}
	}

	private static void place(World world, int x, int y, int z, ModBlocks plant, int meta) {
		if (plant.isEnabled() && plant.get().canPlaceBlockAt(world, x, y, z)) {
			world.setBlock(x, y, z, plant.get(), meta, 2);
		}
	}

	private static boolean isNextToWater(World world, int x, int y, int z) {
		for (int i = 0; i < 4; i++) {
			ForgeDirection direction = HorizontalFacing.getDirection(i);
			if (world.getBlock(x + direction.offsetX, y, z + direction.offsetZ).getMaterial() == Material.water) {
				return true;
			}
		}
		return false;
	}

	private static void generateCactusFlowers(World world, Random rand, int chunkX, int chunkZ) {
		if (!ModBlocks.CACTUS_FLOWER.isEnabled()) {
			return;
		}
		GenerationWindow window = new GenerationWindow(chunkX, chunkZ);
		for (int x = window.minX; x <= window.maxX; x++) {
			for (int z = window.minZ; z <= window.maxZ; z++) {
				int ground = world.getHeightValue(x, z); //Cacti let light through, so they do not count for the height
				int y = ground;
				while (world.getBlock(x, y, z) == Blocks.cactus) {
					y++;
				}
				if (y > ground && world.isAirBlock(x, y, z) && rand.nextInt(4) == 0) {
					world.setBlock(x, y, z, ModBlocks.CACTUS_FLOWER.get(), 0, 2);
				}
			}
		}
	}

	/**
	 * Pale oaks stand alone in roofed forests, so each of them has its own small pale garden.
	 */
	public static void decoratePaleOak(World world, Random rand, int x, int y, int z) {
		SurvivalSources.generateResin(world, rand, x, y, z);
		if (!ConfigWorld.modernPlantWorldgen) {
			return;
		}
		if (ModBlocks.PALE_MOSS_BLOCK.isEnabled()) {
			patch(world, rand, x, z, 110, 5, (px, py, pz) -> {
				Block ground = world.getBlock(px, py - 1, pz);
				if (ground == Blocks.grass || ground == Blocks.dirt) {
					world.setBlock(px, py - 1, pz, ModBlocks.PALE_MOSS_BLOCK.get(), 0, 2);
				}
			});
			patch(world, rand, x, z, 40, 5, (px, py, pz) -> {
				if (world.getBlock(px, py - 1, pz) == ModBlocks.PALE_MOSS_BLOCK.get() && ModBlocks.PALE_MOSS_CARPET.isEnabled()) {
					((BlockPaleMossCarpet) ModBlocks.PALE_MOSS_CARPET.get()).place(world, px, py, pz, rand, 2);
				}
			});
			generateHangingMoss(world, rand, x, y, z);
		}
		patch(world, rand, x, z, 24, MAX_SPREAD, (px, py, pz) -> place(world, px, py, pz, ModBlocks.CLOSED_EYEBLOSSOM, 0));
	}

	private static void generateHangingMoss(World world, Random rand, int x, int y, int z) {
		if (!ModBlocks.PALE_HANGING_MOSS.isEnabled()) {
			return;
		}
		Block moss = ModBlocks.PALE_HANGING_MOSS.get();
		for (int posX = x - 4; posX <= x + 5; posX++) {
			for (int posZ = z - 4; posZ <= z + 5; posZ++) {
				for (int posY = y + 12; posY > y + 2; posY--) {
					Block above = world.getBlock(posX, posY + 1, posZ);
					if (above != ModBlocks.LEAVES.get() && above != ModBlocks.PALE_OAK_LOG.get() || !world.isAirBlock(posX, posY, posZ) || rand.nextFloat() >= HANGING_MOSS_CHANCE) {
						continue;
					}
					int length = 1 + rand.nextInt(MAX_HANGING_MOSS);
					while (length > 1 && !world.isAirBlock(posX, posY - length, posZ)) {
						length--;
					}
					for (int i = 0; i < length && world.isAirBlock(posX, posY - i, posZ); i++) {
						world.setBlock(posX, posY - i, posZ, moss, i == length - 1 ? 0 : BlockPaleHangingMoss.BODY, 2);
					}
				}
			}
		}
	}

	/**
	 * Shelf mushrooms on the trunk and leaf litter below the leaves.
	 */
	public static void decoratePoplar(World world, Random rand, int x, int y, int z) {
		if (!ConfigWorld.modernPlantWorldgen) {
			return;
		}
		patch(world, rand, x, z, 48, 5, (px, py, pz) -> place(world, px, py, pz, ModBlocks.LEAF_LITTER, rand.nextInt(16)));
		if (!ModBlocks.SHELF_MUSHROOM.isEnabled() || rand.nextInt(5) >= 2) {
			return;
		}
		int count = 1 + rand.nextInt(3);
		for (int i = 0; i < count; i++) {
			int facing = rand.nextInt(4);
			ForgeDirection direction = HorizontalFacing.getDirection(facing);
			int posX = x + direction.offsetX;
			int posY = y + 1 + rand.nextInt(3);
			int posZ = z + direction.offsetZ;
			if (world.isAirBlock(posX, posY, posZ) && world.isSideSolid(x, posY, z, direction)) {
				world.setBlock(posX, posY, posZ, ModBlocks.SHELF_MUSHROOM.get(), facing | (rand.nextBoolean() ? SHELF_MUSHROOM_GROWN : 0), 2);
			}
		}
	}

	/**
	 * There are no lush caves, so their plants cover parts of the caves below jungles.
	 */
	private static void generateLushCave(World world, Random rand, GenerationWindow window) {
		for (int i = 0; i < 16; i++) {
			int x = window.minX + rand.nextInt(16);
			int y = MathHelper.getRandomIntegerInRange(rand, 12, 50);
			int z = window.minZ + rand.nextInt(16);
			if (!world.isAirBlock(x, y, z) || world.canBlockSeeTheSky(x, y, z)) {
				continue;
			}
			int radius = 3 + rand.nextInt(4);
			for (int posX = Math.max(x - radius, window.minX); posX <= Math.min(x + radius, window.maxX); posX++) {
				for (int posZ = Math.max(z - radius, window.minZ); posZ <= Math.min(z + radius, window.maxZ); posZ++) {
					int distance = (posX - x) * (posX - x) + (posZ - z) * (posZ - z);
					if (distance <= radius * radius && rand.nextInt(radius * radius + 6) >= distance && world.isAirBlock(posX, y, posZ)) {
						generateLushCeiling(world, rand, posX, y, posZ);
						generateLushFloor(world, rand, posX, y, posZ);
					}
				}
			}
		}
	}

	private static void generateLushCeiling(World world, Random rand, int x, int y, int z) {
		int end = y + 10;
		while (world.isAirBlock(x, y + 1, z)) {
			if (++y > end) {
				return;
			}
		}
		if (!NaturalBlocks.isStoneOrDirt(world, x, y + 1, z)) {
			return;
		}
		int roll = rand.nextInt(24);
		if (roll < 3 && ModBlocks.ROOTED_DIRT.isEnabled()) {
			world.setBlock(x, y + 1, z, ModBlocks.ROOTED_DIRT.get(), 0, 2);
			place(world, x, y, z, ModBlocks.HANGING_ROOTS, 0);
			return;
		}
		if (ModBlocks.MOSS_BLOCK.isEnabled()) {
			world.setBlock(x, y + 1, z, ModBlocks.MOSS_BLOCK.get(), 0, 2);
		}
		if (roll == 3) {
			place(world, x, y, z, ModBlocks.SPORE_BLOSSOM, 0);
		}
	}

	private static void generateLushFloor(World world, Random rand, int x, int y, int z) {
		int end = y - 10;
		while (world.isAirBlock(x, y - 1, z)) {
			if (--y < end) {
				return;
			}
		}
		if (!NaturalBlocks.isStoneOrDirt(world, x, y - 1, z)) {
			return;
		}
		world.setBlock(x, y - 1, z, ModBlocks.MOSS_BLOCK.isEnabled() ? ModBlocks.MOSS_BLOCK.get() : Blocks.clay, 0, 2);
		switch (rand.nextInt(16)) {
			case 0:
				if (ModBlocks.SMALL_DRIPLEAF.isEnabled() && world.isAirBlock(x, y + 1, z)) {
					((BlockSmallDripleaf) ModBlocks.SMALL_DRIPLEAF.get()).place(world, x, y, z, rand.nextInt(4), 2);
				}
				break;
			case 1:
				if (ModBlocks.BIG_DRIPLEAF.isEnabled()) {
					((BlockBigDripleaf) ModBlocks.BIG_DRIPLEAF.get()).placeWithRandomHeight(world, rand, x, y, z, rand.nextInt(4));
				}
				break;
			case 2:
				place(world, x, y, z, ModBlocks.AZALEA, rand.nextInt(3) == 0 ? 1 : 0);
				break;
			case 3:
			case 4:
			case 5:
				place(world, x, y, z, ModBlocks.MOSS_CARPET, 0);
				break;
			default:
				break;
		}
	}
}
