package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.network.BlockEditorUpdateMessage;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Base for the GUIs of {@link IEditableTile}. Each text field and each button with options belongs to a tag in the data, which is sent back to
 * the server.
 */
public abstract class GuiBlockEditor extends GuiScreen {

	protected static final int BUTTON_HEIGHT = 20;
	/** Half of the width of the content. */
	protected static final int HALF_WIDTH = 150;
	private static final int TITLE_COLOR = 0xFFFFFF;
	private static final int LABEL_COLOR = 0xA0A0A0;
	private static final int LABEL_HEIGHT = 10;

	private final int x;
	private final int y;
	private final int z;
	private final String title;
	protected final NBTTagCompound data;
	private final List<Field> fields = new ArrayList<>();
	private final List<Label> labels = new ArrayList<>();

	protected GuiBlockEditor(BlockEditorOpenMessage message, String title) {
		x = message.x;
		y = message.y;
		z = message.z;
		data = message.data;
		this.title = title;
	}

	public static GuiBlockEditor create(BlockEditorOpenMessage message) {
		return switch (message.editor) {
			case COMMAND_BLOCK -> new GuiCommandBlockEditor(message);
			case STRUCTURE_BLOCK -> new GuiStructureBlockEditor(message);
			case JIGSAW -> new GuiJigsawEditor(message);
			case TEST_BLOCK -> new GuiTestBlockEditor(message);
			case TEST_INSTANCE_BLOCK -> new GuiTestInstanceEditor(message);
		};
	}

	/**
	 * Adds everything but the title and the buttons done and cancel.
	 */
	protected abstract void addContent();

	/**
	 * @return The position of the buttons done and cancel
	 */
	protected int getBottom() {
		return Math.min(height - BUTTON_HEIGHT - 8, 212);
	}

	protected int getLeft() {
		return width / 2 - HALF_WIDTH;
	}

	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		buttonList.clear();
		fields.clear();
		labels.clear();
		addContent();
		addButton(getLeft(), getBottom(), HALF_WIDTH - 2, "gui.done", () -> send(IEditableTile.DONE));
		addButton(getLeft() + HALF_WIDTH + 2, getBottom(), HALF_WIDTH - 2, "gui.cancel", () -> mc.displayGuiScreen(null));
	}

	private void rebuild() {
		storeText();
		initGui();
	}

	protected void addLabel(int left, int top, String text) {
		labels.add(new Label(left, top, text));
	}

	/**
	 * @param label The translation key for the text above it, or null if there is none
	 */
	protected GuiTextField addTextField(String key, int left, int top, int fieldWidth, int maxLength, String label) {
		if (label != null) {
			addLabel(left, top - LABEL_HEIGHT, I18n.format(label));
		}
		GuiTextField field = new GuiTextField(fontRendererObj, left + 1, top + 1, fieldWidth - 2, BUTTON_HEIGHT - 2);
		field.setMaxStringLength(maxLength);
		field.setText(data.hasKey(key, 8) ? data.getString(key) : formatNumber(data.getDouble(key)));
		field.setCursorPositionZero();
		field.setFocused(fields.isEmpty());
		fields.add(new Field(key, field));
		return field;
	}

	private static String formatNumber(double number) {
		return number == Math.rint(number) ? Long.toString((long) number) : Float.toString((float) number);
	}

	protected void addButton(int left, int top, int buttonWidth, String text, Runnable action) {
		buttonList.add(new ActionButton(buttonList.size(), left, top, buttonWidth, I18n.format(text), action));
	}

	/**
	 * Adds a button that saves everything and does something on the server.
	 */
	protected void addActionButton(int left, int top, int buttonWidth, String text, String action) {
		addButton(left, top, buttonWidth, text, () -> send(action));
	}

	/**
	 * Adds a button that changes between the options. The tag has the number of the option.
	 *
	 * @param prefix  The text before the option, can be empty
	 * @param options Translation keys
	 */
	protected void addOptionButton(String key, int left, int top, int buttonWidth, String prefix, String... options) {
		int selected = Math.min(data.getByte(key) & 255, options.length - 1);
		String text = I18n.format(options[selected]);
		addButton(left, top, buttonWidth, prefix.isEmpty() ? text : I18n.format(prefix) + " " + text, () -> {
			data.setByte(key, (byte) ((selected + (isShiftKeyDown() ? options.length - 1 : 1)) % options.length));
			rebuild();
		});
	}

	protected void addRotationButton(int left, int top, int buttonWidth, String prefix) {
		addOptionButton("rotation", left, top, buttonWidth, prefix, "0", "90", "180", "270");
	}

	private void storeText() {
		for (Field field : fields) {
			data.setString(field.key, field.textField.getText());
		}
	}

	private void send(String action) {
		storeText();
		EtFuturum.networkWrapper.sendToServer(new BlockEditorUpdateMessage(x, y, z, action, data));
		mc.displayGuiScreen(null);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.enabled && button instanceof ActionButton actionButton) {
			actionButton.action.run();
		}
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
			send(IEditableTile.DONE);
			return;
		}
		if (key == Keyboard.KEY_TAB && !fields.isEmpty()) {
			focusNext();
			return;
		}
		for (Field field : fields) {
			field.textField.textboxKeyTyped(character, key);
		}
		super.keyTyped(character, key);
	}

	private void focusNext() {
		int focused = 0;
		for (int i = 0; i < fields.size(); i++) {
			if (fields.get(i).textField.isFocused()) {
				focused = i + 1;
				fields.get(i).textField.setFocused(false);
			}
		}
		fields.get(focused % fields.size()).textField.setFocused(true);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		for (Field field : fields) {
			field.textField.mouseClicked(mouseX, mouseY, button);
		}
	}

	@Override
	public void updateScreen() {
		for (Field field : fields) {
			field.textField.updateCursorCounter();
		}
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format(title), width / 2, 8, TITLE_COLOR);
		for (Label label : labels) {
			drawString(fontRendererObj, label.text, label.left, label.top, LABEL_COLOR);
		}
		for (Field field : fields) {
			field.textField.drawTextBox();
		}
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	private static final class Field {

		private final String key;
		private final GuiTextField textField;

		private Field(String key, GuiTextField textField) {
			this.key = key;
			this.textField = textField;
		}
	}

	private static final class Label {

		private final int left;
		private final int top;
		private final String text;

		private Label(int left, int top, String text) {
			this.left = left;
			this.top = top;
			this.text = text;
		}
	}

	private static final class ActionButton extends GuiButton {

		private final Runnable action;

		private ActionButton(int id, int left, int top, int width, String text, Runnable action) {
			super(id, left, top, width, BUTTON_HEIGHT, text);
			this.action = action;
		}
	}
}
