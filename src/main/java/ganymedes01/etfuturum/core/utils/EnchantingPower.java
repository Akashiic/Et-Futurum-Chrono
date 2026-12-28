package ganymedes01.etfuturum.core.utils;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

/**
 * The bookshelves around enchanting tables. What stands halfway between matters for each of them on its own, and plants, snow and water don't
 * get in the way.
 */
public final class EnchantingPower {

	private static final int DISTANCE = 2;

	private EnchantingPower() {
	}

	public static boolean isShelfOffset(int offsetX, int offsetZ) {
		return Math.abs(offsetX) == DISTANCE || Math.abs(offsetZ) == DISTANCE;
	}

	/**
	 * @param x of the enchanting table
	 * @return What the block with this offset adds, 0 if it isn't a bookshelf or something is in the way
	 */
	public static float getPower(World world, int x, int y, int z, int offsetX, int offsetY, int offsetZ) {
		float power = ForgeHooks.getEnchantPower(world, x + offsetX, y + offsetY, z + offsetZ);
		if (power <= 0) {
			return 0;
		}
		Block between = world.getBlock(x + offsetX / 2, y + offsetY, z + offsetZ / 2);
		return between.getMaterial().isReplaceable() || between.isAir(world, x + offsetX / 2, y + offsetY, z + offsetZ / 2) ? power : 0;
	}

	public static int getPower(World world, int x, int y, int z) {
		float power = 0;
		for (int offsetY = 0; offsetY <= 1; offsetY++) {
			for (int offsetX = -DISTANCE; offsetX <= DISTANCE; offsetX++) {
				for (int offsetZ = -DISTANCE; offsetZ <= DISTANCE; offsetZ++) {
					if (isShelfOffset(offsetX, offsetZ)) {
						power += getPower(world, x, y, z, offsetX, offsetY, offsetZ);
					}
				}
			}
		}
		return (int) power;
	}
}
