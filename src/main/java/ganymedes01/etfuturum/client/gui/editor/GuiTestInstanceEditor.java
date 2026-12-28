package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import ganymedes01.etfuturum.tileentities.TileEntityTestInstance;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

import java.util.List;

/**
 * The box has a text field for the time limit too, which is a part of the test in newer versions.
 */
public class GuiTestInstanceEditor extends GuiBlockEditor {

	private static final int WIDTH = 316;
	private static final int LEFT = -158;
	private static final int PADDING = 8;
	private static final int NUMBER_LENGTH = 15;
	private static final int BOX_TOP = 70;
	private static final int BOX_HEIGHT = 72;
	private static final int BOX_PADDING = 4;
	private static final int LINE_HEIGHT = 9;
	private static final int TIMEOUT_WIDTH = 60;
	private static final int ROW_Y = 160;
	private static final int ROW_BUTTONS = 5;
	private static final int ACTIONS_Y = 185;

	private GuiButton saveButton;

	public GuiTestInstanceEditor(BlockEditorOpenMessage message) {
		super(message, "tile.etfuturum.test_instance_block.name");
	}

	private static float getExactWidth(int count) {
		return (WIDTH - (count - 1) * PADDING) / (float) count;
	}

	private int getX(int index, int count) {
		return (int) (LEFT + width / 2 + index * (PADDING + getExactWidth(count))) - width / 2;
	}

	private String getTest() {
		storeText();
		return data.getString("test");
	}

	@Override
	protected void addContent() {
		boolean hadTest = !data.getString("test").isEmpty();
		addLabel(LEFT, 30, I18n.format("test_instance_block.test_id"));
		addTextField("test", LEFT, 40, WIDTH, StructureStorage.MAX_NAME_LENGTH);
		addLabel(LEFT, ROW_Y - 10, I18n.format("test_instance_block.size"));
		int size = (int) getExactWidth(ROW_BUTTONS);
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			addTextField("size" + axes[i], getX(i, ROW_BUTTONS), ROW_Y, size, NUMBER_LENGTH);
		}
		if (hadTest) {
			String label = I18n.format("test_instance_block.time_limit");
			addTextField("timeout", LEFT + WIDTH - BOX_PADDING - TIMEOUT_WIDTH, BOX_TOP + BOX_HEIGHT - BOX_PADDING - BUTTON_HEIGHT, TIMEOUT_WIDTH, NUMBER_LENGTH);
			addRightLabel(LEFT + WIDTH - BOX_PADDING * 2 - TIMEOUT_WIDTH, BOX_TOP + BOX_HEIGHT - BOX_PADDING - 14, label);
		}
		addLabel(getX(3, ROW_BUTTONS), ROW_Y - 10, I18n.format("test_instance_block.rotation"));
		addOptionButton("rotation", getX(3, ROW_BUTTONS), ROW_Y, size, "0", "90", "180", "270");
		addLabel(getX(4, ROW_BUTTONS), ROW_Y - 10, I18n.format("test_instance_block.entities"));
		addToggle("ignore_entities", getX(4, ROW_BUTTONS), ROW_Y, size, true);
		int half = (int) getExactWidth(2);
		addActionButton(getX(0, 2), ACTIONS_Y, half, "test_instance.action.reset", TileEntityTestInstance.RESET);
		saveButton = addActionButton(getX(1, 2), ACTIONS_Y, half, "test_instance.action.save", TileEntityTestInstance.SAVE);
		updateSaveButton();
	}

	@Override
	protected void addBottomButtons() {
		int third = (int) getExactWidth(3);
		addActionButton(getX(0, 3), getBottom(), third, "test_instance.action.run", TileEntityTestInstance.RUN);
		addButton(getX(1, 3), getBottom(), third, "gui.done", () -> send(IEditableTile.DONE));
		addButton(getX(2, 3), getBottom(), third, "gui.cancel", () -> mc.displayGuiScreen(null));
	}

	private void updateSaveButton() {
		String test = getTest();
		//Without an ID there is no name for the file, which newer versions only tell after the button was used
		saveButton.enabled = data.getByte("rotation") == 0 && (test.isEmpty() || StructureStorage.isValidName(test));
	}

	@Override
	protected void onTextChanged() {
		updateSaveButton();
	}

	private String getInfo(String test) {
		if (test.isEmpty()) {
			return EnumChatFormatting.RED + I18n.format("test_instance.description.no_test");
		}
		if (!StructureStorage.isValidName(test)) {
			return EnumChatFormatting.RED + I18n.format("test_instance.description.invalid_id");
		}
		String info = I18n.format("test_instance.description.type", I18n.format("test_instance.type.block_based")) + "\n"
				+ I18n.format("test_instance.description.structure", test);
		if (data.getByte("status") == TileEntityTestInstance.Status.FAILED.ordinal()) {
			info = I18n.format("test_instance.description.failed", EnumChatFormatting.RED + data.getString("error_message") + EnumChatFormatting.RESET) + "\n\n" + info;
		}
		return info;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected void drawBehindFields() {
		int left = width / 2 + LEFT;
		drawBox(left, BOX_TOP, WIDTH, BOX_HEIGHT);
		int y = BOX_TOP + BOX_PADDING;
		for (String line : (List<String>) fontRendererObj.listFormattedStringToWidth(getInfo(getTest()), WIDTH - BOX_PADDING * 2)) {
			fontRendererObj.drawStringWithShadow(line, left + BOX_PADDING, y, 0xFFFFFF);
			y += LINE_HEIGHT;
		}
	}
}
