package ganymedes01.etfuturum.world.end.gen;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WorldGenEndGateway extends WorldGenerator {

	private static final int GATEWAY_COUNT = 20;
	private static final double RING_RADIUS = 96;
	private static final int RING_Y = 75;

	/**
	 * Creates one of the 20 gateways around the main island, in an order that depends on the world's seed.
	 *
	 * @return False if all of them already exist
	 */
	public static boolean generateNextInRing(World world) {
		List<Integer> order = new ArrayList<>();
		for (int i = 0; i < GATEWAY_COUNT; i++) {
			order.add(i);
		}
		Collections.shuffle(order, new Random(world.getSeed()));
		for (int index : order) {
			double angle = 2 * Math.PI * index / GATEWAY_COUNT - Math.PI;
			int x = MathHelper.floor_double(RING_RADIUS * Math.cos(angle));
			int z = MathHelper.floor_double(RING_RADIUS * Math.sin(angle));
			if (world.getBlock(x, RING_Y, z) != ModBlocks.END_GATEWAY.get()) {
				return new WorldGenEndGateway().generate(world, world.rand, x, RING_Y, z);
			}
		}
		return false;
	}

	@Override
	public boolean generate(World worldIn, Random rand, int x, int y, int z) {

		int xfrom = x - 1;
		int yfrom = y - 2;
		int zfrom = z - 1;
		int xto = x + 1;
		int yto = y + 2;
		int zto = z + 1;
		for (int genx = xfrom; genx <= xto; genx++) {
			for (int geny = yfrom; geny <= yto; geny++) {
				for (int genz = zfrom; genz <= zto; genz++) {
					boolean flag = genx == x;
					boolean flag1 = geny == y;
					boolean flag2 = genz == z;
					boolean flag3 = Math.abs(geny - y) == 2;

					if (flag && flag1 && flag2) {
						worldIn.setBlock(genx, geny, genz, ModBlocks.END_GATEWAY.get());
					} else if (flag1) {
						worldIn.setBlock(genx, geny, genz, Blocks.air);
					} else if (flag3 && flag && flag2) {
						worldIn.setBlock(genx, geny, genz, Blocks.bedrock);
					} else if ((flag || flag2) && !flag3) {
						worldIn.setBlock(genx, geny, genz, Blocks.bedrock);
					} else {
						worldIn.setBlock(genx, geny, genz, Blocks.air);
					}
				}
			}
		}

		return true;
	}

}
