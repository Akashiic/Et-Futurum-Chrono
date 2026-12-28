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
		TileEntityTestBlock.Mode mode = TileEntityTestBlock.Mode.VALUES[data.getByte("mode") & 3];
		if (mode != TileEntityTestBlock.Mode.START) {
			addLabel(-153, 70, I18n.format("test_block.message"));
			addTextField("message", -152, 80, 240, MESSAGE_LENGTH);
		}
		addLabel(-153, 174, I18n.format("test_block.mode_info." + mode.name().toLowerCase()));
		addOptionButton("mode", -154, 185, 50, "test_block.mode.start", "test_block.mode.log", "test_block.mode.fail", "test_block.mode.accept");
	}
}
