package ganymedes01.etfuturum.client.gui.creative;

import net.minecraft.init.Blocks;
import net.minecraft.item.Item;

/**
 * The blocks and items that are only for operators. Its list is the one of {@link ModernCreativeTab#OPERATOR}.
 */
public final class OperatorTab extends ExtraCreativeTab {

	private static OperatorTab instance;

	private OperatorTab() {
		super("etfuturum.op", false);
	}

	public static void register() {
		instance = new OperatorTab();
	}

	/**
	 * @return null if it is turned off
	 */
	public static OperatorTab get() {
		return instance;
	}

	@Override
	public Item getTabIconItem() {
		return Item.getItemFromBlock(Blocks.command_block);
	}
}
