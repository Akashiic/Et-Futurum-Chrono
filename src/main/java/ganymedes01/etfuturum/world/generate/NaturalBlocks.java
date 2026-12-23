package ganymedes01.etfuturum.world.generate;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/**
 * Which blocks world generation can replace below the ground.
 */
public final class NaturalBlocks {

	private NaturalBlocks() {
	}

	/**
	 * @return true for stone and everything that generates in large amounts instead of it
	 */
	public static boolean isStone(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block.isReplaceableOreGen(world, x, y, z, Blocks.stone) || block == ModBlocks.DEEPSLATE.get() || block == ModBlocks.TUFF.get() || block == ModBlocks.STONE.get();
	}

	public static boolean isStoneOrDirt(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block == Blocks.dirt || block == Blocks.gravel || isStone(world, x, y, z);
	}

	public static boolean isOre(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block instanceof BlockOre || block instanceof BlockRedstoneOre;
	}
}
