package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import ganymedes01.etfuturum.compat.CompatWater;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.IShearable;

import java.util.ArrayList;
import java.util.Random;

public class BlockSeagrass extends BlockWaterPlant implements IGrowable, IShearable {

	private static final int BONE_MEAL_TRIES = 128;
	private static final float[][] BOX = {{2, 0, 2, 14, 12, 14}};

	public BlockSeagrass() {
		this("seagrass", "seagrass");
	}

	protected BlockSeagrass(String name, String... textures) {
		super(name, textures);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return isGround(world, x, y - 1, z);
	}

	/**
	 * Bone meal on the ground below water grows seagrass, and corals as well in warm oceans.
	 *
	 * @param y The position of the water above the ground
	 */
	public static void growOnGround(World world, Random random, int x, int y, int z) {
		for (int i = 0; i < BONE_MEAL_TRIES; i++) {
			int plantX = x;
			int plantY = y;
			int plantZ = z;
			for (int step = 0; step < i / 16; step++) {
				plantX += random.nextInt(3) - 1;
				plantY += (random.nextInt(3) - 1) * random.nextInt(3) / 2;
				plantZ += random.nextInt(3) - 1;
				if (world.getBlock(plantX, plantY, plantZ).isNormalCube()) {
					break;
				}
			}
			growPlant(world, random, plantX, plantY, plantZ);
		}
	}

	private static void growPlant(World world, Random random, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		if (block == ModBlocks.SEAGRASS.get()) {
			IGrowable seagrass = (IGrowable) block;
			if (random.nextInt(10) == 0 && seagrass.func_149851_a/*canFertilize*/(world, x, y, z, false)) {
				seagrass.func_149853_b/*fertilize*/(world, random, x, y, z);
			}
			return;
		}
		if (!CompatWater.isFullWater(world, x, y, z)) {
			return;
		}
		Block plant = ModBlocks.SEAGRASS.get();
		int meta = 0;
		if (ModBlocks.CORAL.isEnabled() && isWarmOcean(world.getBiomeGenForCoords(x, z)) && random.nextInt(4) == 0) {
			int type = random.nextInt(CoralTypes.COUNT);
			boolean fan = random.nextBoolean();
			plant = fan ? CoralTypes.getFan(type, false) : ModBlocks.CORAL.get();
			meta = fan ? 0 : type;
		}
		if (plant.canPlaceBlockAt(world, x, y, z)) {
			world.setBlock(x, y, z, plant, meta, 3);
			if (plant != ModBlocks.SEAGRASS.get()) {
				CompatWater.fillWater(world, x, y, z);
			}
		}
	}

	/**
	 * There are no warm oceans in this version, but other mods can add them.
	 */
	private static boolean isWarmOcean(BiomeGenBase biome) {
		return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN) && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.HOT);
	}

	@Override
	public boolean func_149851_a/*canFertilize*/(World world, int x, int y, int z, boolean isClient) {
		return CompatWater.isFullWater(world, x, y + 1, z);
	}

	@Override
	public boolean func_149852_a/*shouldFertilize*/(World world, Random random, int x, int y, int z) {
		return true;
	}

	@Override
	public void func_149853_b/*fertilize*/(World world, Random random, int x, int y, int z) {
		BlockTallSeagrass.place(world, x, y, z);
	}

	@Override
	public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public Item getItemDropped(int meta, Random random, int fortune) {
		return null;
	}

	@Override
	public boolean isShearable(ItemStack item, IBlockAccess world, int x, int y, int z) {
		return true;
	}

	@Override
	public ArrayList<ItemStack> onSheared(ItemStack item, IBlockAccess world, int x, int y, int z, int fortune) {
		ArrayList<ItemStack> drops = new ArrayList<>();
		drops.add(ModBlocks.SEAGRASS.newItemStack());
		return drops;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return BOX;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return SeaModels.SEAGRASS;
	}
}
