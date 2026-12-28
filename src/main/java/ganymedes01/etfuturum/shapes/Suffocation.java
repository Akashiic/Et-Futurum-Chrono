package ganymedes01.etfuturum.shapes;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCopperGrate;
import ganymedes01.etfuturum.blocks.BlockShulkerBox;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * The blocks that entities suffocate in, which push players out and which cover the screen of a player who is inside.
 */
public class Suffocation {

	private static Set<Block> suffocating;
	private static Set<Block> harmless;

	private static void init() {
		Set<Block> added = Collections.newSetFromMap(new IdentityHashMap<>());
		Set<Block> removed = Collections.newSetFromMap(new IdentityHashMap<>());
		for (Object object : Block.blockRegistry) {
			Block block = (Block) object;
			if (block instanceof BlockShulkerBox) {
				added.add(block);
			} else if (block instanceof BlockCopperGrate) {
				removed.add(block);
			}
		}
		for (ModBlocks block : new ModBlocks[]{ModBlocks.BEACON, ModBlocks.BRITTLE_ICE, ModBlocks.FROSTED_ICE, ModBlocks.OBSERVER, ModBlocks.SEA_LANTERN, ModBlocks.SLIME, ModBlocks.TRIAL_SPAWNER, ModBlocks.VAULT}) {
			if (block.isEnabled()) {
				added.add(block.get());
			}
		}
		Collections.addAll(added, Blocks.beacon, Blocks.glowstone, Blocks.ice, Blocks.piston, Blocks.sticky_piston, Blocks.redstone_block, Blocks.tnt);
		removed.add(Blocks.end_portal_frame);
		suffocating = added;
		harmless = removed;
	}

	public static boolean isSuffocating(Block block, boolean normalCube) {
		if (harmless == null) {
			init();
		}
		return normalCube ? !harmless.contains(block) : suffocating.contains(block);
	}

	public static boolean isSuffocating(Block block, IBlockAccess world, int x, int y, int z, boolean normalCube) {
		return isSuffocating(block, normalCube) && !(block instanceof BlockPistonBase && BlockPistonBase.isExtended(world.getBlockMetadata(x, y, z)));
	}
}
