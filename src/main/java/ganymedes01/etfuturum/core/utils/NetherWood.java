package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * The wood of the Nether forests, which looks and sounds like wood but doesn't burn.
 */
public final class NetherWood {

	private static Set<Block> blocks;

	private NetherWood() {
	}

	private static Set<Block> getBlocks() {
		if (blocks == null) {
			Set<Block> found = Collections.newSetFromMap(new IdentityHashMap<>());
			for (ModBlocks entry : ModBlocks.VALUES) {
				if (entry.isEnabled() && (entry.name().startsWith("CRIMSON_") || entry.name().startsWith("WARPED_")) && entry.get().getMaterial() == Material.wood) {
					found.add(entry.get());
				}
			}
			blocks = found;
		}
		return blocks;
	}

	public static boolean isNetherWood(Block block, int meta) {
		if (block == ModBlocks.WOOD_PLANKS.get() || block == ModBlocks.WOOD_FENCE.get()) {
			return meta < 2;
		}
		if (block == ModBlocks.WOOD_SLAB.get() || block == ModBlocks.DOUBLE_WOOD_SLAB.get()) {
			return (meta & 7) < 2;
		}
		return getBlocks().contains(block);
	}
}
