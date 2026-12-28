package ganymedes01.etfuturum.client.gui.creative;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

public final class SavedHotbarTab extends ExtraCreativeTab {

	private static SavedHotbarTab instance;

	private SavedHotbarTab() {
		super("etfuturum.hotbar", true);
	}

	public static void register() {
		instance = new SavedHotbarTab();
	}

	/**
	 * @return null if it is turned off
	 */
	public static SavedHotbarTab get() {
		return instance;
	}

	@Override
	public Item getTabIconItem() {
		return Item.getItemFromBlock(Blocks.bookshelf);
	}
}
