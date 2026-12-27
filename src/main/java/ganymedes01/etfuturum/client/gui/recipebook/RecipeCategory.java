package ganymedes01.etfuturum.client.gui.recipebook;

import ganymedes01.etfuturum.recipebook.BookRecipe;
import ganymedes01.etfuturum.recipebook.RecipeBookType;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

/**
 * The tabs of the book. The recipes of 1.7.10 don't say where they go, so it depends on what they make.
 */
enum RecipeCategory {

	ALL("gui.recipebook.tab.all", Items.compass),
	EQUIPMENT("recipe_book_category.minecraft.crafting_equipment", Items.iron_axe, Items.golden_sword),
	BUILDING_BLOCKS("recipe_book_category.minecraft.crafting_building_blocks", Blocks.brick_block),
	MISC("recipe_book_category.minecraft.crafting_misc", Items.lava_bucket, Items.apple),
	REDSTONE("recipe_book_category.minecraft.crafting_redstone", Items.redstone),
	FOOD("recipe_book_category.minecraft.furnace_food", Items.porkchop),
	SMELTED_BLOCKS("recipe_book_category.minecraft.furnace_blocks", Blocks.stone),
	BLASTED_BLOCKS("recipe_book_category.minecraft.blast_furnace_blocks", Blocks.redstone_ore),
	SMELTED_MISC("recipe_book_category.minecraft.furnace_misc", Items.lava_bucket, Items.emerald),
	BLASTED_MISC("recipe_book_category.minecraft.blast_furnace_misc", Items.iron_shovel, Items.golden_leggings);

	private static final RecipeCategory[][] TABS = {
			{ALL, EQUIPMENT, BUILDING_BLOCKS, MISC, REDSTONE},
			{ALL, FOOD, SMELTED_BLOCKS, SMELTED_MISC},
			{ALL, BLASTED_BLOCKS, BLASTED_MISC},
			{ALL, FOOD}
	};

	final String name;
	final ItemStack icon;
	/** Can be null. */
	final ItemStack secondIcon;

	RecipeCategory(String name, Block icon) {
		this(name, Item.getItemFromBlock(icon));
	}

	RecipeCategory(String name, Item icon) {
		this(name, icon, null);
	}

	RecipeCategory(String name, Item icon, Item secondIcon) {
		this.name = name;
		this.icon = new ItemStack(icon);
		this.secondIcon = secondIcon == null ? null : new ItemStack(secondIcon);
	}

	static RecipeCategory[] getTabs(RecipeBookType type) {
		return TABS[type.ordinal()];
	}

	static RecipeCategory of(BookRecipe recipe) {
		Item item = recipe.output.getItem();
		switch (recipe.type) {
			case FURNACE:
				return item instanceof ItemFood ? FOOD : item instanceof ItemBlock ? SMELTED_BLOCKS : SMELTED_MISC;
			case BLAST_FURNACE:
				return item instanceof ItemBlock ? BLASTED_BLOCKS : BLASTED_MISC;
			case SMOKER:
				return FOOD;
			default:
				return ofCrafting(item);
		}
	}

	private static RecipeCategory ofCrafting(Item item) {
		CreativeTabs tab = item.getCreativeTab();
		if (item instanceof ItemTool || item instanceof ItemSword || item instanceof ItemArmor || item instanceof ItemHoe || item instanceof ItemBow
				|| tab == CreativeTabs.tabTools || tab == CreativeTabs.tabCombat) {
			return EQUIPMENT;
		}
		if (tab == CreativeTabs.tabRedstone) {
			return REDSTONE;
		}
		return item instanceof ItemBlock && (tab == CreativeTabs.tabBlock || Block.getBlockFromItem(item).isOpaqueCube()) ? BUILDING_BLOCKS : MISC;
	}
}
