package ganymedes01.etfuturum.client.gui.creative;

import cpw.mods.fml.common.registry.GameData;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * The creative tabs of newer versions. Each one takes the place of a tab of 1.7.10 on the screen, but the old tabs still exist for other mods.
 */
public enum ModernCreativeTab {
	BUILDING_BLOCKS("buildingBlocks", CreativeTabs.tabBlock, 0, true, new ItemStack(Blocks.brick_block)),
	COLORED_BLOCKS("coloredBlocks", CreativeTabs.tabTransport, 1, true, new ItemStack(Blocks.wool, 1, 9)),
	NATURAL_BLOCKS("natural", CreativeTabs.tabBrewing, 2, true, new ItemStack(Blocks.grass)),
	FUNCTIONAL_BLOCKS("functional", CreativeTabs.tabDecorations, 3, true, new ItemStack(Items.sign)),
	REDSTONE_BLOCKS("redstone", CreativeTabs.tabRedstone, 4, true, new ItemStack(Items.redstone)),
	SEARCH("search", CreativeTabs.tabAllSearch, 6, true, new ItemStack(Items.compass)),
	TOOLS("tools", CreativeTabs.tabTools, 0, false, new ItemStack(Items.diamond_pickaxe)),
	COMBAT("combat", CreativeTabs.tabCombat, 1, false, getModernItem("netherite_sword", Items.diamond_sword)),
	FOOD_AND_DRINKS("foodAndDrink", CreativeTabs.tabFood, 2, false, new ItemStack(Items.golden_apple)),
	INGREDIENTS("ingredients", CreativeTabs.tabMaterials, 3, false, new ItemStack(Items.iron_ingot)),
	SPAWN_EGGS("spawnEggs", CreativeTabs.tabMisc, 4, false, new ItemStack(Items.spawn_egg, 1, 50)),
	/** This one takes the place of no tab, and there is none if it is turned off. */
	OPERATOR("op", OperatorTab.get(), 5, false, new ItemStack(Blocks.command_block)),
	INVENTORY("inventory", CreativeTabs.tabInventory, 6, false, new ItemStack(Blocks.chest));

	/** Columns of tabs on the screen */
	static final int COLUMNS = 7;

	/** Name in the list of items */
	final String name;
	final CreativeTabs replacedTab;
	final int column;
	final boolean isOnTop;
	final ItemStack icon;

	ModernCreativeTab(String name, CreativeTabs replacedTab, int column, boolean isOnTop, ItemStack icon) {
		this.name = name;
		this.replacedTab = replacedTab;
		this.column = column;
		this.isOnTop = isOnTop;
		this.icon = icon;
	}

	private static ItemStack getModernItem(String name, Item other) {
		Item item = GameData.getItemRegistry().getObject("etfuturum:" + name);
		return new ItemStack(item == null ? other : item);
	}

	/**
	 * @return null if it is a tab of another mod
	 */
	public static ModernCreativeTab get(CreativeTabs tab) {
		for (ModernCreativeTab modernTab : values()) {
			if (modernTab.replacedTab == tab) {
				return modernTab;
			}
		}
		return null;
	}

	/**
	 * Whether it shows a list of items of its own.
	 */
	public boolean hasItems() {
		return this != SEARCH && this != INVENTORY;
	}

	public String getLabel() {
		return "itemGroup.modern." + name;
	}
}
