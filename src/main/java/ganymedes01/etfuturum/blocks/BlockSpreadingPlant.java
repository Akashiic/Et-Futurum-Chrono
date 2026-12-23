package ganymedes01.etfuturum.blocks;

import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

/**
 * Bone meal places another one of these next to it.
 */
public class BlockSpreadingPlant extends BlockSmallPlant implements IGrowable {

	public BlockSpreadingPlant(String name, SoundType sound, boolean replaceable, int width, int height) {
		super(name, sound, replaceable, width, height);
	}

	protected Block getSpreadingBlock() {
		return this;
	}

	/**
	 * MCP name: {@code canFertilize}
	 */
	@Override
	public boolean func_149851_a(World world, int x, int y, int z, boolean isClient) {
		for (ForgeDirection direction : Utils.HORIZONTAL_FORGE_DIRECTIONS) {
			if (canSpreadTo(world, x + direction.offsetX, y, z + direction.offsetZ)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * MCP name: {@code shouldFertilize}
	 */
	@Override
	public boolean func_149852_a(World world, Random random, int x, int y, int z) {
		return true;
	}

	/**
	 * MCP name: {@code fertilize}
	 */
	@Override
	public void func_149853_b(World world, Random random, int x, int y, int z) {
		ForgeDirection[] directions = Utils.HORIZONTAL_FORGE_DIRECTIONS;
		int start = random.nextInt(directions.length);
		for (int i = 0; i < directions.length; i++) {
			ForgeDirection direction = directions[(start + i) % directions.length];
			if (canSpreadTo(world, x + direction.offsetX, y, z + direction.offsetZ)) {
				world.setBlock(x + direction.offsetX, y, z + direction.offsetZ, getSpreadingBlock());
				return;
			}
		}
	}
}
