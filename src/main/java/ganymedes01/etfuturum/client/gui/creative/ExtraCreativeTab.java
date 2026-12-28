package ganymedes01.etfuturum.client.gui.creative;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.creativetab.CreativeTabs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A tab of newer versions that takes the place of no tab of 1.7.10. It is next to the search or the inventory on the first page. In the list of
 * tabs they are the last ones, so that the tabs of other mods stay where they are.
 */
public abstract class ExtraCreativeTab extends CreativeTabs {

	private static final int NO_PAGE = -1;
	private static final int COLUMN = 5;
	private static final int TABS_ON_FIRST_PAGE = 12;
	private static final int TABS_ON_PAGE = 10;
	private static final List<ExtraCreativeTab> TABS = new ArrayList<>();

	private final boolean isOnTop;

	/**
	 * To be called when other mods have made their tabs.
	 */
	ExtraCreativeTab(String name, boolean isOnTop) {
		super(name);
		this.isOnTop = isOnTop;
		TABS.add(this);
	}

	public static List<ExtraCreativeTab> getAll() {
		return Collections.unmodifiableList(TABS);
	}

	/**
	 * How many pages there are after the first one, the way the game counts them, but without these tabs.
	 */
	public static int getMaxPages(int maxPages) {
		int others = CreativeTabs.creativeTabArray.length - TABS.size();
		if (TABS.isEmpty() || TABS.get(0).getTabIndex() != others) {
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
		return isOnTop;
	}

	/**
	 * Other mods may look for items here, so only the creative inventory gets them.
	 */
	@Override
	public void displayAllReleventItems(List items) {
	}
}
