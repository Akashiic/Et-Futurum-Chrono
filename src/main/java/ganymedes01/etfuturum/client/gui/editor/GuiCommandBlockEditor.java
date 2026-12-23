package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;

/**
 * For chain and repeating command blocks.
 */
public class GuiCommandBlockEditor extends GuiBlockEditor {

	private static final int MAX_COMMAND_LENGTH = 32500;

	public GuiCommandBlockEditor(BlockEditorOpenMessage message) {
		super(message, "advMode.setCommand");
	}

	@Override
	protected void addContent() {
		int left = getLeft();
		addTextField("command", left, 50, HALF_WIDTH * 2, MAX_COMMAND_LENGTH, "advMode.command");
		addOptionButton("conditional", left, 82, HALF_WIDTH - 2, "", "advMode.mode.unconditional", "advMode.mode.conditional");
		addOptionButton("always_active", left + HALF_WIDTH + 2, 82, HALF_WIDTH - 2, "", "advMode.mode.redstoneTriggered", "advMode.mode.autoexec.bat");
		addTextField("output", left, 130, HALF_WIDTH * 2, MAX_COMMAND_LENGTH, "advMode.previousOutput").setEnabled(false);
	}
}
