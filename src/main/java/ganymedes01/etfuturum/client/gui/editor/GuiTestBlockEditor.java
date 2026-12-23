package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.TileEntityTestBlock;
import net.minecraft.client.resources.I18n;

public class GuiTestBlockEditor extends GuiBlockEditor {

	private static final int MESSAGE_LENGTH = 128;

	public GuiTestBlockEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.test_block.name");
	}

	@Override
	protected void addContent() {
		int left = getLeft();
		TileEntityTestBlock.Mode mode = TileEntityTestBlock.Mode.VALUES[data.getByte("mode") & 3];
		addOptionButton("mode", left, 40, HALF_WIDTH * 2, "", "test_block.mode.start", "test_block.mode.log", "test_block.mode.fail", "test_block.mode.accept");
		addLabel(left, 66, I18n.format("test_block.mode_info." + mode.name().toLowerCase()));
		if (mode == TileEntityTestBlock.Mode.LOG || mode == TileEntityTestBlock.Mode.FAIL) {
			addTextField("message", left, 96, HALF_WIDTH * 2, MESSAGE_LENGTH, "test_block.message");
		}
	}
}
