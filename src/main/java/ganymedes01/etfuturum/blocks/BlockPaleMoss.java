package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

public class BlockPaleMoss extends BlockMoss {

	private static final int CARPET_WEIGHT = 25;
	private static final int GRASS_WEIGHT = 25;
	private static final int TALL_GRASS_WEIGHT = 10;

	public BlockPaleMoss() {
		super("pale_moss_block");
	}

	@Override
	protected void placeVegetation(World world, Random rand, int x, int y, int z) {
		int option = rand.nextInt(CARPET_WEIGHT + GRASS_WEIGHT + TALL_GRASS_WEIGHT);
		if ((option -= CARPET_WEIGHT) < 0) {
			((BlockPaleMossCarpet) ModBlocks.PALE_MOSS_CARPET.get()).place(world, x, y, z, rand, 2);
		} else if (option - GRASS_WEIGHT < 0) {
			placePlant(world, x, y, z, Blocks.tallgrass, 1);
		} else {
			placeTallGrass(world, x, y, z);
		}
	}
}
