package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.items.ItemBannerPattern;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Finds the items that newer versions call by a name.
 */
final class TradeItems {

	/** In the order of the metadata of wool. */
	static final List<String> COLORS = Arrays.asList("white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
			"brown", "green", "red", "black");

	private static final int WHITE = 0;
	private static final int BLUE = 11;
	private static final int BROWN = 12;
	private static final int RED = 14;
	private static final int BLACK = 15;

	private TradeItems() {
	}

	/**
	 * @return null if the item doesn't exist or is turned off
	 */
	static ItemStack find(String name) {
		return switch (name) {
			case "cod" -> new ItemStack(Items.fish);
			case "salmon" -> new ItemStack(Items.fish, 1, 1);
			case "tropical_fish" -> new ItemStack(Items.fish, 1, 2);
			case "pufferfish" -> new ItemStack(Items.fish, 1, 3);
			case "cooked_cod" -> new ItemStack(Items.cooked_fished);
			case "cooked_salmon" -> new ItemStack(Items.cooked_fished, 1, 1);
			case "melon" -> new ItemStack(Blocks.melon_block);
			case "glistering_melon_slice" -> new ItemStack(Items.speckled_melon);
			case "ink_sac" -> new ItemStack(Items.dye);
			case "lapis_lazuli" -> new ItemStack(Items.dye, 1, 4);
			case "chiseled_stone_bricks" -> new ItemStack(Blocks.stonebrick, 1, 3);
			case "quartz_pillar" -> new ItemStack(Blocks.quartz_block, 1, 2);
			case "oak_boat" -> new ItemStack(Items.boat);
			case "granite" -> get(ModBlocks.STONE, 1);
			case "polished_granite" -> get(ModBlocks.STONE, 2);
			case "diorite" -> get(ModBlocks.STONE, 3);
			case "polished_diorite" -> get(ModBlocks.STONE, 4);
			case "andesite" -> get(ModBlocks.STONE, 5);
			case "polished_andesite" -> get(ModBlocks.STONE, 6);
			case "rabbit" -> get(ModItems.RABBIT_RAW);
			case "mutton" -> get(ModItems.MUTTON_RAW);
			case "globe_banner_pattern" -> get(ModItems.BANNER_PATTERN, ItemBannerPattern.Type.GLOBE.ordinal());
			default -> findByName(name);
		};
	}

	/**
	 * @param kind What comes after the color in the name
	 */
	static ItemStack findColored(String color, String kind) {
		int meta = COLORS.indexOf(color);
		return switch (kind) {
			case "wool" -> new ItemStack(Blocks.wool, 1, meta);
			case "carpet" -> new ItemStack(Blocks.carpet, 1, meta);
			case "terracotta" -> new ItemStack(Blocks.stained_hardened_clay, 1, meta);
			case "banner" -> get(ModBlocks.BANNER, meta);
			case "dye" -> getDye(meta);
			case "bed" -> meta == RED ? new ItemStack(Items.bed) : findByName(color + "_bed");
			default -> findByName(color + "_" + kind);
		};
	}

	private static ItemStack getDye(int color) {
		int modern = switch (color) {
			case WHITE -> 0;
			case BLUE -> 1;
			case BROWN -> 2;
			case BLACK -> 3;
			default -> -1;
		};
		return modern >= 0 && ModItems.DYE.isEnabled() ? ModItems.DYE.newItemStack(1, modern) : new ItemStack(Items.dye, 1, BLACK - color);
	}

	private static ItemStack findByName(String name) {
		String constant = name.toUpperCase(Locale.ENGLISH);
		for (ModItems item : ModItems.values()) {
			if (item.name().equals(constant)) {
				return get(item);
			}
		}
		for (ModBlocks block : ModBlocks.values()) {
			if (block.name().equals(constant)) {
				return get(block, 0);
			}
		}
		Item item = (Item) Item.itemRegistry.getObject("minecraft:" + name);
		if (item != null) {
			return new ItemStack(item);
		}
		Block block = Block.blockRegistry.containsKey("minecraft:" + name) ? (Block) Block.blockRegistry.getObject("minecraft:" + name) : null;
		return block == null || Item.getItemFromBlock(block) == null ? null : new ItemStack(block);
	}

	private static ItemStack get(ModItems item) {
		return get(item, 0);
	}

	private static ItemStack get(ModItems item, int meta) {
		return item.isEnabled() ? item.newItemStack(1, meta) : null;
	}

	private static ItemStack get(ModBlocks block, int meta) {
		return block.isEnabled() && Item.getItemFromBlock(block.get()) != null ? block.newItemStack(1, meta) : null;
	}
}
