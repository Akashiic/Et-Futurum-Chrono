package ganymedes01.etfuturum.entities.dragon;

import ganymedes01.etfuturum.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.init.Blocks;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * What the dragon does with the blocks that it flies into.
 */
public final class DragonBlocks {

	private static final ModBlocks[] MOD_BLOCKS = {ModBlocks.END_GATEWAY, ModBlocks.BARRIER, ModBlocks.CRYING_OBSIDIAN, ModBlocks.RESPAWN_ANCHOR, ModBlocks.REINFORCED_DEEPSLATE,
			ModBlocks.CHAIN_COMMAND_BLOCK, ModBlocks.REPEATING_COMMAND_BLOCK, ModBlocks.STRUCTURE_BLOCK, ModBlocks.JIGSAW, ModBlocks.TEST_BLOCK, ModBlocks.TEST_INSTANCE_BLOCK};

	private static Set<Block> immune;

	private DragonBlocks() {
	}

	/**
	 * @return If it keeps the block, but is slowed down by it
	 */
	public static boolean isImmune(Block block) {
		if (immune == null) {
			Set<Block> blocks = Collections.newSetFromMap(new IdentityHashMap<>());
			Collections.addAll(blocks, Blocks.bedrock, Blocks.end_portal, Blocks.end_portal_frame, Blocks.command_block, Blocks.piston_extension, Blocks.obsidian, Blocks.end_stone, Blocks.iron_bars);
			for (ModBlocks modBlock : MOD_BLOCKS) {
				if (modBlock.isEnabled()) {
					blocks.add(modBlock.get());
				}
			}
			immune = blocks;
		}
		return immune.contains(block);
	}

	/**
	 * @return If it flies through as if there was nothing
	 */
	public static boolean isTransparent(Block block) {
		return block instanceof BlockFire || ModBlocks.LIGHT.isEnabled() && block == ModBlocks.LIGHT.get();
	}
}
