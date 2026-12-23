package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;

public class GuiJigsawEditor extends GuiBlockEditor {

	private static final int NAME_LENGTH = 128;
	private static final int STATE_LENGTH = 256;
	private static final int NUMBER_LENGTH = 5;

	public GuiJigsawEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.jigsaw.name");
	}

	@Override
	protected void addContent() {
		int left = getLeft();
		int right = left + HALF_WIDTH + 2;
		addTextField("pool", left, 34, HALF_WIDTH * 2, NAME_LENGTH, "jigsaw_block.pool");
		addTextField("name", left, 68, HALF_WIDTH * 2, NAME_LENGTH, "jigsaw_block.name");
		addTextField("target", left, 102, HALF_WIDTH * 2, NAME_LENGTH, "jigsaw_block.target");
		addTextField("final_state", left, 136, HALF_WIDTH * 2, STATE_LENGTH, "jigsaw_block.final_state");
		addTextField("selection_priority", left, 170, 96, NUMBER_LENGTH, "jigsaw_block.selection_priority");
		addTextField("placement_priority", left + 100, 170, 96, NUMBER_LENGTH, "jigsaw_block.placement_priority");
		addOptionButton("rollable", right + 48, 170, HALF_WIDTH - 50, "", "jigsaw_block.joint.aligned", "jigsaw_block.joint.rollable");
	}
}
