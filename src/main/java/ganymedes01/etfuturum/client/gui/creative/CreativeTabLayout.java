package ganymedes01.etfuturum.client.gui.creative;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

/**
 * Where the creative tabs are, with seven in each row. The ones of other mods use the first five places of their page.
 */
public final class CreativeTabLayout {

	public static final int TAB_HEIGHT = 32;
	private static final int TAB_WIDTH = 26;
	private static final int TAB_SPACE = TAB_WIDTH + 1;
	/** Of the tab that is behind the window */
	private static final int HIDDEN_HEIGHT = 4;

	private CreativeTabLayout() {
	}

	private static int getColumn(CreativeTabs tab) {
		ModernCreativeTab modernTab = ModernCreativeTab.get(tab);
		return modernTab == null ? tab.getTabColumn() : modernTab.column;
	}

	private static boolean isOnTop(CreativeTabs tab) {
		ModernCreativeTab modernTab = ModernCreativeTab.get(tab);
		return modernTab == null ? tab.isTabInFirstRow() : modernTab.isOnTop;
	}

	/**
	 * @param width Of the window
	 */
	private static int getX(CreativeTabs tab, int width) {
		int column = getColumn(tab);
		//The last ones are next to the right side
		return column >= ModernCreativeTab.COLUMNS - 2 ? width - TAB_SPACE * (ModernCreativeTab.COLUMNS - column) + 1 : TAB_SPACE * column;
	}

	/**
	 * @param x From the left side of the window
	 * @param y From the top of the window
	 */
	public static boolean isInside(CreativeTabs tab, int width, int height, int x, int y) {
		int tabX = getX(tab, width);
		int tabY = isOnTop(tab) ? -TAB_HEIGHT : height;
		return x >= tabX && x <= tabX + TAB_WIDTH && y >= tabY && y <= tabY + TAB_HEIGHT;
	}

	/**
	 * Whether the name of the tab is shown, for which the mouse can't be on its border.
	 */
	public static boolean isHovered(CreativeTabs tab, int width, int height, int x, int y) {
		int tabX = getX(tab, width) + 3;
		int tabY = (isOnTop(tab) ? -TAB_HEIGHT : height) + 3;
		return x >= tabX - 1 && x < tabX + 22 && y >= tabY - 1 && y < tabY + 28;
	}

	public static void draw(CreativeTabs tab, boolean isSelected, int left, int top, int width, int height) {
		String sprite = "container/creative_inventory/tab_" + (isOnTop(tab) ? "top_" : "bottom_") + (isSelected ? "selected_" : "unselected_") + (getColumn(tab) + 1);
		GuiSprites.draw(sprite, left + getX(tab, width), getY(tab, top, height), TAB_WIDTH, TAB_HEIGHT);
	}

	private static int getY(CreativeTabs tab, int top, int height) {
		return isOnTop(tab) ? top - TAB_HEIGHT + HIDDEN_HEIGHT : top + height - HIDDEN_HEIGHT;
	}

	public static int getIconX(CreativeTabs tab, int left, int width) {
		return left + getX(tab, width) + 5;
	}

	public static int getIconY(CreativeTabs tab, int top, int height) {
		return getY(tab, top, height) + 8 + (isOnTop(tab) ? 1 : -1);
	}

	public static ItemStack getIcon(CreativeTabs tab) {
		ModernCreativeTab modernTab = ModernCreativeTab.get(tab);
		return modernTab == null ? tab.getIconItemStack() : modernTab.icon;
	}

	public static String getLabel(CreativeTabs tab) {
		ModernCreativeTab modernTab = ModernCreativeTab.get(tab);
		return modernTab == null ? tab.getTranslatedTabLabel() : modernTab.getLabel();
	}
}
