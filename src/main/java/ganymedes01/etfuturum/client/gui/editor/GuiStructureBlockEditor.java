package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.TileEntityStructureBlock;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import net.minecraft.client.resources.I18n;

/**
 * Only shows the settings that are used in the selected mode.
 */
public class GuiStructureBlockEditor extends GuiBlockEditor {

	private static final int NUMBER_WIDTH = 80;
	private static final int NUMBER_LENGTH = 15;
	private static final int SEED_LENGTH = 31;
	private static final int DATA_LENGTH = 128;
	private static final int LEFT = -152;
	private static final int RIGHT = 104;
	private static final int RIGHT_WIDTH = 50;
	private static final int ROW_1 = 80;
	private static final int ROW_2 = 120;
	private static final int ROW_3 = 160;
	private static final int BUTTONS_Y = 185;
	private static final int[] ROTATION_X = {-102, -61, 21, 62};
	private static final int ROTATION_WIDTH = 40;

	public GuiStructureBlockEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.structure_block.name");
	}

	private void addPosition(String key, int top, String label) {
		addLabel(LEFT - 1, top - 10, I18n.format(label));
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			addTextField(key + axes[i], LEFT + i * NUMBER_WIDTH, top, NUMBER_WIDTH, NUMBER_LENGTH);
		}
	}

	private void addRightToggle(String key, int top, String label, boolean inverted) {
		addRightLabel(154, top - 10, I18n.format(label));
		addToggle(key, RIGHT, top, RIGHT_WIDTH, inverted);
	}

	private void addRotationButtons() {
		for (int i = 0; i < ROTATION_X.length; i++) {
			int rotation = i;
			addButton(ROTATION_X[i], BUTTONS_Y, ROTATION_WIDTH, Integer.toString(i * 90), () -> {
				data.setByte("rotation", (byte) rotation);
				initGui();
			}).enabled = data.getByte("rotation") != i;
		}
	}

	@Override
	protected String formatNumber(double number) {
		return Long.toString((long) number);
	}

	/**
	 * With at least one decimal place, like the one that only is a number between 0 and 1 in newer versions.
	 */
	private void formatIntegrity() {
		if (!data.hasKey("integrity", 8)) {
			data.setString("integrity", Float.toString(Math.round(data.getFloat("integrity") * 10000) / 10000F));
		}
	}

	@Override
	protected void addContent() {
		TileEntityStructureBlock.Mode mode = TileEntityStructureBlock.Mode.VALUES[data.getByte("mode") & 3];
		addOptionButton("mode", -154, BUTTONS_Y, RIGHT_WIDTH, "structure_block.mode.save", "structure_block.mode.load", "structure_block.mode.corner", "structure_block.mode.data");
		addLabel(LEFT - 1, 174, I18n.format("structure_block.mode_info." + mode.name().toLowerCase()));
		if (mode == TileEntityStructureBlock.Mode.DATA) {
			addLabel(LEFT - 1, ROW_2 - 10, I18n.format("structure_block.custom_data"));
			addTextField("metadata", LEFT, ROW_2, 240, DATA_LENGTH);
			return;
		}
		addLabel(LEFT - 1, 30, I18n.format("structure_block.structure_name"));
		addTextField("name", LEFT, 40, 300, StructureStorage.MAX_NAME_LENGTH);
		if (mode == TileEntityStructureBlock.Mode.CORNER) {
			return;
		}
		addPosition("pos", ROW_1, "structure_block.position");
		addRightToggle("ignoreEntities", ROW_3, "structure_block.include_entities", true);
		if (mode == TileEntityStructureBlock.Mode.SAVE) {
			addPosition("size", ROW_2, "structure_block.size");
			addRightToggle("showair", ROW_1, "structure_block.show_air", false);
			addRightLabel(154, ROW_2 - 10, I18n.format("structure_block.detect_size"));
			addActionButton(RIGHT, ROW_2, RIGHT_WIDTH, "structure_block.button.detect_size", TileEntityStructureBlock.DETECT);
			addActionButton(RIGHT, BUTTONS_Y, RIGHT_WIDTH, "structure_block.button.save", TileEntityStructureBlock.SAVE);
			return;
		}
		addLabel(LEFT - 1, ROW_2 - 10, I18n.format("structure_block.integrity"));
		formatIntegrity();
		addTextField("integrity", LEFT, ROW_2, NUMBER_WIDTH, NUMBER_LENGTH);
		addTextField("seed", LEFT + NUMBER_WIDTH, ROW_2, NUMBER_WIDTH, SEED_LENGTH);
		addRightToggle("showboundingbox", ROW_1, "structure_block.show_boundingbox", false);
		addRightToggle("strict", ROW_2, "structure_block.strict", false);
		addRotationButtons();
		addOptionButton("mirror", -20, BUTTONS_Y, ROTATION_WIDTH, "|", "< >", "^ v");
		addActionButton(RIGHT, BUTTONS_Y, RIGHT_WIDTH, "structure_block.button.load", TileEntityStructureBlock.LOAD);
	}
}
