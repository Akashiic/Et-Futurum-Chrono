package ganymedes01.etfuturum.client.gui.creative;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

import java.util.List;

/**
 * It is next to the search on the first page. In the list of tabs it is the last one, so that the tabs of other mods stay where they are.
 */
public final class SavedHotbarTab extends CreativeTabs {

	private static final int NO_PAGE = -1;
	private static final int COLUMN = 5;
	private static final int TABS_ON_FIRST_PAGE = 12;
	private static final int TABS_ON_PAGE = 10;

	private static SavedHotbarTab instance;

	private SavedHotbarTab() {
		super("etfuturum.hotbar");
	}

	/**
	 * To be called when other mods have made their tabs.
	 */
	public static void register() {
		instance = new SavedHotbarTab();
	}

	/**
	 * @return null if it is turned off
	 */
	public static SavedHotbarTab get() {
		return instance;
	}

	/**
	 * How many pages there are after the first one, the way the game counts them, but without this tab.
	 */
	public static int getMaxPages(int maxPages) {
		int others = CreativeTabs.creativeTabArray.length - 1;
		if (instance == null || instance.getTabIndex() != others) {
			return maxPages;
		}
		return others > TABS_ON_FIRST_PAGE ? (others - TABS_ON_FIRST_PAGE) / TABS_ON_PAGE + 1 : 0;
	}

	@Override
	public int getTabPage() {
		return ModernGuis.areActive() ? 0 : NO_PAGE;
	}

	@Override
	public int getTabColumn() {
		return COLUMN;
	}

	@Override
	public boolean isTabInFirstRow() {
		return true;
	}

	@Override
	public Item getTabIconItem() {
		return Item.getItemFromBlock(Blocks.bookshelf);
	}

	/**
	 * Other mods may look for items here, so only the creative inventory gets them.
	 */
	@Override
	public void displayAllReleventItems(List items) {
	}
}
