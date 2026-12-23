package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.TileEntityStructureBlock;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import net.minecraft.client.resources.I18n;

/**
 * Only shows the settings that are used in the selected mode.
 */
public class GuiStructureBlockEditor extends GuiBlockEditor {

	private static final int NUMBER_WIDTH = 48;
	private static final int NUMBER_LENGTH = 15;
	private static final int SEED_LENGTH = 31;
	private static final int THIRD = 100;

	public GuiStructureBlockEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.structure_block.name");
	}

	private void addPosition(String key, int left, int top, String label) {
		addLabel(left, top - 10, I18n.format(label));
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			addTextField(key + axes[i], left + i * (NUMBER_WIDTH + 1), top, NUMBER_WIDTH, NUMBER_LENGTH, null);
		}
	}

	private void addToggle(String key, int left, int top, int width, String label, boolean inverted) {
		addOptionButton(key, left, top, width, label, inverted ? "options.on" : "options.off", inverted ? "options.off" : "options.on");
	}

	@Override
	protected void addContent() {
		int left = getLeft();
		TileEntityStructureBlock.Mode mode = TileEntityStructureBlock.Mode.VALUES[data.getByte("mode") & 3];
		addOptionButton("mode", left, 22, 70, "", "structure_block.mode.save", "structure_block.mode.load", "structure_block.mode.corner", "structure_block.mode.data");
		addLabel(left + 76, 28, I18n.format("structure_block.mode_info." + mode.name().toLowerCase()));
		if (mode == TileEntityStructureBlock.Mode.DATA) {
			addTextField("metadata", left, 58, HALF_WIDTH * 2, 128, "structure_block.custom_data");
			return;
		}
		addTextField("name", left, 58, HALF_WIDTH * 2, StructureStorage.MAX_NAME_LENGTH, "structure_block.structure_name");
		if (mode == TileEntityStructureBlock.Mode.CORNER) {
			return;
		}
		addPosition("pos", left, 92, "structure_block.position");
		addPosition("size", left + HALF_WIDTH + 2, 92, "structure_block.size");
		if (mode == TileEntityStructureBlock.Mode.SAVE) {
			addToggle("ignoreEntities", left, 118, HALF_WIDTH - 2, "structure_block.include_entities", true);
			addToggle("showair", left + HALF_WIDTH + 2, 118, HALF_WIDTH - 2, "structure_block.show_air", false);
			addActionButton(left, 162, HALF_WIDTH - 2, "structure_block.button.detect_size", TileEntityStructureBlock.DETECT);
			addActionButton(left + HALF_WIDTH + 2, 162, HALF_WIDTH - 2, "structure_block.button.save", TileEntityStructureBlock.SAVE);
			return;
		}
		addToggle("ignoreEntities", left, 118, HALF_WIDTH - 2, "structure_block.include_entities", true);
		addToggle("showboundingbox", left + HALF_WIDTH + 2, 118, HALF_WIDTH - 2, "structure_block.show_boundingbox", false);
		addToggle("strict", left, 140, HALF_WIDTH - 2, "structure_block.strict", false);
		addRotationButton(left + HALF_WIDTH + 2, 140, 40, "");
		addOptionButton("mirror", left + HALF_WIDTH + 44, 140, HALF_WIDTH - 44, "", "|", "< >", "^ v");
		addTextField("integrity", left, 176, 60, NUMBER_LENGTH, "structure_block.integrity");
		addTextField("seed", left + 62, 176, THIRD + 30, SEED_LENGTH, null);
		addActionButton(left + THIRD * 2, 175, THIRD, "structure_block.button.load", TileEntityStructureBlock.LOAD);
	}
}
