package ganymedes01.etfuturum.world.end.gen;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.tileentities.TileEntityGateway;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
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

	private final ChunkCoordinates exit;
	private final boolean isExact;

	/**
	 * It looks for its exit when it is used for the first time.
	 */
	public WorldGenEndGateway() {
		this(null, false);
	}

	/**
	 * @param isExact If it leads exactly there, and not to the highest block around it
	 */
	public WorldGenEndGateway(ChunkCoordinates exit, boolean isExact) {
		this.exit = exit;
		this.isExact = isExact;
	}

	/**
	 * @return The gateways around the main island in an order that depends on the world's seed. The last one is the first to appear.
	 */
	public static List<Integer> getRingOrder(World world) {
		List<Integer> order = new ArrayList<>();
		for (int i = 0; i < GATEWAY_COUNT; i++) {
			order.add(i);
		}
		Collections.shuffle(order, new Random(world.getSeed()));
		return order;
	}

	public static ChunkCoordinates getRingPosition(int index) {
		double angle = 2 * (-Math.PI + Math.PI / GATEWAY_COUNT * index);
		return new ChunkCoordinates(MathHelper.floor_double(RING_RADIUS * Math.cos(angle)), RING_Y, MathHelper.floor_double(RING_RADIUS * Math.sin(angle)));
	}

	/**
	 * Creates one of the 20 gateways around the main island, in an order that depends on the world's seed.
	 *
	 * @return False if all of them already exist
	 */
	public static boolean generateNextInRing(World world) {
		List<Integer> order = getRingOrder(world);
		Collections.reverse(order);
		for (int index : order) {
			ChunkCoordinates pos = getRingPosition(index);
			if (world.getBlock(pos.posX, pos.posY, pos.posZ) != ModBlocks.END_GATEWAY.get()) {
				return new WorldGenEndGateway().generate(world, world.rand, pos.posX, pos.posY, pos.posZ);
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
						if (exit != null && worldIn.getTileEntity(genx, geny, genz) instanceof TileEntityGateway gateway) {
							gateway.setExit(new BlockPos(exit.posX, exit.posY, exit.posZ), isExact);
						}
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
