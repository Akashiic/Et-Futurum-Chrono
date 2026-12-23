package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.sound.ModSounds;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigExperiments;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

/**
 * All types of wood, for blocks that have their own ID for each.
 */
public enum WoodVariant {

	OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK, CRIMSON, WARPED, MANGROVE, CHERRY, BAMBOO, PALE_OAK, POPLAR;

	public String getName() {
		return name().toLowerCase();
	}

	public boolean isEnabled() {
		return switch (this) {
			case CRIMSON -> ConfigExperiments.enableCrimsonBlocks;
			case WARPED -> ConfigExperiments.enableWarpedBlocks;
			case MANGROVE -> ConfigExperiments.enableMangroveBlocks;
			case CHERRY -> ConfigBlocksItems.enableCherryBlocks;
			case BAMBOO -> ConfigBlocksItems.enableBambooBlocks;
			case PALE_OAK -> ConfigBlocksItems.enablePaleOakBlocks;
			case POPLAR -> ConfigBlocksItems.enablePoplarBlocks;
			default -> true;
		};
	}

	public boolean isFlammable() {
		return this != CRIMSON && this != WARPED;
	}

	private boolean isVanilla() {
		return ordinal() < CRIMSON.ordinal();
	}

	public Block getPlanks() {
		return isVanilla() ? Blocks.planks : ModBlocks.WOOD_PLANKS.get();
	}

	public int getPlanksMeta() {
		return isVanilla() ? ordinal() : ordinal() - CRIMSON.ordinal();
	}

	public Block.SoundType getSound() {
		return switch (this) {
			case CRIMSON, WARPED -> ModSounds.soundNetherWood;
			case CHERRY -> ModSounds.soundCherryWood;
			case BAMBOO -> ModSounds.soundBambooWood;
			default -> Block.soundTypeWood;
		};
	}

	/**
	 * @return The stripped log, or the normal one if there are no stripped logs
	 */
	public ItemStack getStrippedLog() {
		if (isVanilla()) {
			boolean stripped = ConfigBlocksItems.enableStrippedLogs;
			return ordinal() < 4 ? new ItemStack(stripped ? ModBlocks.LOG_STRIPPED.get() : Blocks.log, 1, ordinal()) : new ItemStack(stripped ? ModBlocks.LOG2_STRIPPED.get() : Blocks.log2, 1, ordinal() - 4);
		}
		return switch (this) {
			case CRIMSON -> ModBlocks.CRIMSON_STEM.newItemStack(1, 2);
			case WARPED -> ModBlocks.WARPED_STEM.newItemStack(1, 2);
			case MANGROVE -> ModBlocks.MANGROVE_LOG.newItemStack(1, 2);
			case CHERRY -> ModBlocks.CHERRY_LOG.newItemStack(1, 2);
			case BAMBOO -> ModBlocks.BAMBOO_BLOCK.newItemStack(1, 1);
			case PALE_OAK -> ModBlocks.PALE_OAK_LOG.newItemStack(1, 2);
			default -> ModBlocks.POPLAR_LOG.newItemStack(1, 2);
		};
	}
}
