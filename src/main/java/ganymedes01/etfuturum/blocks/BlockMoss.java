package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class BlockMoss extends BaseBlock implements IGrowable {

	public BlockMoss() {
		this("moss_block");
	}

	protected BlockMoss(String name) {
		super(Material.grass);
		setHardness(0.1F);
		setResistance(0.1F);
		setNames(name);
		setHarvestLevel("hoe", 0);
		setBlockSound(ModSounds.soundMoss);
		setCreativeTab(EtFuturum.creativeTabBlocks);
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		return world.isAirBlock(x, y + 1, z);
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random rand, int x, int y, int z) {
		return true;
	}

	@Override
	public int getMobilityFlag() {
		return 1; //Pistons break it
	}

	private static final int VERTICAL_RANGE = 5;
	private static final float EDGE_CHANCE = 0.75F;
	private static final float VEGETATION_CHANCE = 0.6F;

	private static final int FLOWERING_AZALEA_WEIGHT = 4;
	private static final int AZALEA_WEIGHT = 7;
	private static final int MOSS_CARPET_WEIGHT = 25;
	private static final int GRASS_WEIGHT = 50;
	private static final int TALL_GRASS_WEIGHT = 10;
	private static final int TOTAL_WEIGHT = FLOWERING_AZALEA_WEIGHT + AZALEA_WEIGHT + MOSS_CARPET_WEIGHT + GRASS_WEIGHT + TALL_GRASS_WEIGHT;

	/**
	 * MCP name: {@code fertilize}. Covers the floor around the block with moss and plants.
	 */
	@Override
	public void func_149853_b(World world, Random rand, int x, int y, int z) {
		int radiusX = 2 + rand.nextInt(2);
		int radiusZ = 2 + rand.nextInt(2);
		for (int offX = -radiusX; offX <= radiusX; offX++) {
			for (int offZ = -radiusZ; offZ <= radiusZ; offZ++) {
				boolean edgeX = Math.abs(offX) == radiusX;
				boolean edgeZ = Math.abs(offZ) == radiusZ;
				if ((edgeX && edgeZ) || ((edgeX || edgeZ) && rand.nextFloat() >= EDGE_CHANCE)) {
					continue;
				}
				int plantY = findFloor(world, x + offX, y + 1, z + offZ);
				if (plantY != -1) {
					world.setBlock(x + offX, plantY - 1, z + offZ, this, 0, 2);
					if (rand.nextFloat() < VEGETATION_CHANCE) {
						placeVegetation(world, rand, x + offX, plantY, z + offZ);
					}
				}
			}
		}
	}

	/**
	 * @return The Y coordinate of the air above a block moss can grow on, or -1
	 */
	private int findFloor(World world, int x, int y, int z) {
		for (int i = 0; i < VERTICAL_RANGE && world.isAirBlock(x, y - 1, z); i++) {
			y--;
		}
		for (int i = 0; i < VERTICAL_RANGE && !world.isAirBlock(x, y, z); i++) {
			y++;
		}
		return world.isAirBlock(x, y, z) && canReplace(world.getBlock(x, y - 1, z), world.getBlockMetadata(x, y - 1, z)) ? y : -1;
	}

	private boolean canReplace(Block block, int meta) {
		if (block == ModBlocks.STONE.get()) {
			return meta % 2 == 1; //Not the polished ones
		}
		return block == ModBlocks.MOSS_BLOCK.get() || block == ModBlocks.PALE_MOSS_BLOCK.get() || block == Blocks.grass || block == Blocks.dirt || block == Blocks.mycelium || block == Blocks.stone
				|| block == ModBlocks.ROOTED_DIRT.get() || block == ModBlocks.MUDDY_MANGROVE_ROOTS.get() || block == ModBlocks.COARSE_DIRT.get() || block == ModBlocks.MUD.get() || block == ModBlocks.DEEPSLATE.get() || block == ModBlocks.TUFF.get();
	}

	protected void placeVegetation(World world, Random rand, int x, int y, int z) {
		int option = rand.nextInt(TOTAL_WEIGHT);
		if ((option -= FLOWERING_AZALEA_WEIGHT) < 0) {
			placePlant(world, x, y, z, ModBlocks.AZALEA.get(), 1);
		} else if ((option -= AZALEA_WEIGHT) < 0) {
			placePlant(world, x, y, z, ModBlocks.AZALEA.get(), 0);
		} else if ((option -= MOSS_CARPET_WEIGHT) < 0) {
			placePlant(world, x, y, z, ModBlocks.MOSS_CARPET.get(), 0);
		} else if ((option -= GRASS_WEIGHT) < 0) {
			placePlant(world, x, y, z, Blocks.tallgrass, 1);
		} else {
			placeTallGrass(world, x, y, z);
		}
	}

	protected static void placeTallGrass(World world, int x, int y, int z) {
		if (world.isAirBlock(x, y + 1, z) && Blocks.double_plant.canBlockStay(world, x, y, z)) {
			Blocks.double_plant.func_149889_c(world, x, y, z, 2, 2);
		}
	}

	protected static void placePlant(World world, int x, int y, int z, Block block, int meta) {
		if (block.canBlockStay(world, x, y, z)) {
			world.setBlock(x, y, z, block, meta, 2);
		}
	}

	@Override
	public boolean canSustainPlant(IBlockAccess world, int x, int y, int z, ForgeDirection direction, IPlantable plant) {
		return Blocks.dirt.canSustainPlant(world, x, y, z, direction, plant);
	}
}
