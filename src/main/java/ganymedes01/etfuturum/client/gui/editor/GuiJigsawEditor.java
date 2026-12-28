package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.client.gui.modern.SliderButton;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;

/**
 * Without the pools of newer versions there is nothing to generate, so that button is off.
 */
public class GuiJigsawEditor extends GuiBlockEditor {

	private static final int NAME_LENGTH = 128;
	private static final int STATE_LENGTH = 256;
	private static final int NUMBER_LENGTH = 3;
	private static final int LEFT = -153;
	private static final int ROW_HEIGHT = 35;
	private static final int NUMBERS_Y = 160;
	private static final int GENERATE_Y = 185;
	private static final int MAX_LEVELS = 20;

	private float levels;

	public GuiJigsawEditor(BlockEditorOpenMessage message) {
		super(message, null);
		data.setBoolean("keep_jigsaws", true);
	}

	private void addName(String key, int row, int maxLength) {
		int top = 20 + row * ROW_HEIGHT;
		addLabel(LEFT, top - 10, I18n.format("jigsaw_block." + key));
		addTextField(key, LEFT, top, 300, maxLength);
	}

	private void addPriority(String key, int left) {
		addLabel(left, NUMBERS_Y - 10, I18n.format("jigsaw_block." + key));
		addTextField(key, left, NUMBERS_Y, 98, NUMBER_LENGTH);
		setTooltip(I18n.format("jigsaw_block." + key + ".tooltip").replace("\\n", "\n"));
	}

	@Override
	protected void addContent() {
		addName("pool", 0, NAME_LENGTH);
		addName("name", 1, NAME_LENGTH);
		addName("target", 2, NAME_LENGTH);
		addName("final_state", 3, STATE_LENGTH);
		addPriority("selection_priority", LEFT);
		addPriority("placement_priority", -50);
		if (data.getBoolean("vertical")) {
			addLabel(53, NUMBERS_Y - 10, I18n.format("jigsaw_block.joint_label"));
			addOptionButton("rollable", 54, NUMBERS_Y, 100, "jigsaw_block.joint.aligned", "jigsaw_block.joint.rollable");
		}
		buttonList.add(new SliderButton(buttonList.size(), width / 2 - 154, GENERATE_Y, 100, BUTTON_HEIGHT, levels) {

			@Override
			protected String getText(float value) {
				return I18n.format("jigsaw_block.levels", (int) (value * MAX_LEVELS));
			}

			@Override
			protected void onChanged(float value) {
				levels = value;
			}
		});
		String keepJigsaws = I18n.format("jigsaw_block.keep_jigsaws") + ": " + I18n.format(data.getBoolean("keep_jigsaws") ? "options.on" : "options.off");
		addButton(-50, GENERATE_Y, 100, keepJigsaws, () -> {
			data.setBoolean("keep_jigsaws", !data.getBoolean("keep_jigsaws"));
			initGui();
		});
		GuiButton generate = addButton(54, GENERATE_Y, 100, "jigsaw_block.generate", () -> {
		});
		generate.enabled = false;
	}
}
