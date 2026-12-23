package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.client.model.quad.QuadModel;
import ganymedes01.etfuturum.client.model.quad.SeaModels;
import ganymedes01.etfuturum.compat.CompatWater;
import net.minecraft.block.IGrowable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * The top of the plant is the block that has no other kelp above it. In newer versions the top has an age from 0 to 25, which starts at a random
 * number and goes up with each block it grows. Here only the last one is stored, {@link #FINISHED}, with a chance for each height that leads to
 * the same heights.
 */
public class BlockKelp extends BlockWaterPlant implements IGrowable {

	/** Water with this metadata is a full block. */
	private static final int FINISHED = 8;
	private static final int MAX_HEIGHT = 26;
	private static final float GROWTH_CHANCE = 0.14F;
	private static final float[][] TOP_BOX = {{0, 0, 0, 16, 9, 16}};

	public BlockKelp() {
		super("kelp", "kelp", "kelp_plant");
		setTickRandomly(true);
	}

	@Override
	public boolean canBlockStay(World world, int x, int y, int z) {
		return world.getBlock(x, y - 1, z) == this || isGround(world, x, y - 1, z);
	}

	private boolean isTop(IBlockAccess world, int x, int y, int z) {
		return world.getBlock(x, y + 1, z) != this;
	}

	private int getTop(World world, int x, int y, int z) {
		while (!isTop(world, x, y, z)) {
			y++;
		}
		return y;
	}

	private void grow(World world, Random random, int x, int top, int z) {
		int height = 2;
		while (world.getBlock(x, top + 1 - height, z) == this) {
			height++;
		}
		boolean finished = random.nextInt(Math.max(MAX_HEIGHT + 2 - height, 1)) == 0;
		world.setBlock(x, top + 1, z, this, finished ? FINISHED : 0, 3);
	}

	@Override
	public void onBlockAdded(World world, int x, int y, int z) {
		//When the upper part is cut off later the plant can grow again
		if (!world.isRemote && world.getBlock(x, y - 1, z) == this && world.getBlockMetadata(x, y - 1, z) != 0) {
			world.setBlockMetadataWithNotify(x, y - 1, z, 0, 2);
		}
	}

	@Override
	public void updateTick(World world, int x, int y, int z, Random random) {
		if (!world.isRemote && world.getBlockMetadata(x, y, z) != FINISHED && random.nextFloat() < GROWTH_CHANCE && CompatWater.isFullWater(world, x, y + 1, z)) {
			grow(world, random, x, y, z);
		}
	}

	@Override
	public boolean func_149851_a/*canFertilize*/(World world, int x, int y, int z, boolean isClient) {
		return CompatWater.isFullWater(world, x, getTop(world, x, y, z) + 1, z);
	}

	@Override
	public boolean func_149852_a/*shouldFertilize*/(World world, Random random, int x, int y, int z) {
		return true;
	}

	@Override
	public void func_149853_b/*fertilize*/(World world, Random random, int x, int y, int z) {
		grow(world, random, x, getTop(world, x, y, z), z);
	}

	@Override
	public int damageDropped(int meta) {
		return 0;
	}

	@Override
	protected float[][] getBoxes(IBlockAccess world, int x, int y, int z) {
		return isTop(world, x, y, z) ? TOP_BOX : FULL_CUBE;
	}

	@Override
	public QuadModel getModel(IBlockAccess world, int x, int y, int z) {
		return isTop(world, x, y, z) ? SeaModels.CROSS : SeaModels.KELP_STEM;
	}
}
