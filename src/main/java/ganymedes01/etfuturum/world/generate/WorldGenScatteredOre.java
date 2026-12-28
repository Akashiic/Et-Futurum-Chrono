package ganymedes01.etfuturum.world.generate;

import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenMinable;

import java.util.Random;

/**
 * Single blocks of ore around one place, from none to as many as the size, like ancient debris in newer versions.
 */
public class WorldGenScatteredOre extends WorldGenMinable {

	private final Block ore;
	private final Block target;
	private final boolean nextToAir;

	public WorldGenScatteredOre(Block ore, int size, Block target, boolean nextToAir) {
		super(ore, size, target);
		this.ore = ore;
		this.target = target;
		this.nextToAir = nextToAir;
	}

	@Override
	public boolean generate(World world, Random rand, int x, int y, int z) {
		int count = rand.nextInt(numberOfBlocks + 1);
		for (int i = 0; i < count; i++) {
			int spread = Math.min(i, 7);
			//Like the veins of 1.7.10, in the middle of the four chunks that are there
			int oreX = x + 8 + offset(rand, spread);
			int oreY = y + offset(rand, spread);
			int oreZ = z + 8 + offset(rand, spread);
			if (world.getBlock(oreX, oreY, oreZ).isReplaceableOreGen(world, oreX, oreY, oreZ, target)
					&& (nextToAir || !isNextToAir(world, oreX, oreY, oreZ))) {
				world.setBlock(oreX, oreY, oreZ, ore, 0, 2);
			}
		}
		return true;
	}

	private static int offset(Random rand, int spread) {
		return Math.round((rand.nextFloat() - rand.nextFloat()) * spread);
	}

	private static boolean isNextToAir(World world, int x, int y, int z) {
		for (EnumFacing facing : Utils.ENUM_FACING_VALUES) {
			if (world.isAirBlock(x + facing.getFrontOffsetX(), y + facing.getFrontOffsetY(), z + facing.getFrontOffsetZ())) {
				return true;
			}
		}
		return false;
	}
}
