package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.network.BlockEditorUpdateMessage;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Base for the GUIs of {@link IEditableTile}. Each text field and each button with options belongs to a tag in the data, which is sent back to
 * the server. Everything is where newer versions have it.
 */
public abstract class GuiBlockEditor extends GuiScreen {

	protected static final int BUTTON_HEIGHT = 20;
	private static final int BOTTOM_BUTTON_WIDTH = 150;
	private static final int BOTTOM = 210;
	private static final int TITLE_Y = 10;
	private static final int TITLE_COLOR = 0xFFFFFF;
	protected static final int LABEL_COLOR = 0xA0A0A0;
	private static final int TOOLTIP_WIDTH = 170;

	private final BlockEditorOpenMessage message;
	/** Can be null */
	private final String title;
	protected final NBTTagCompound data;
	private final List<Field> fields = new ArrayList<>();
	private final List<Label> labels = new ArrayList<>();

	/**
	 * @param title A translation key, or null if there is no title
	 */
	protected GuiBlockEditor(BlockEditorOpenMessage message, String title) {
		this.message = message;
		this.title = title;
		data = message.data;
	}

	public static GuiBlockEditor create(BlockEditorOpenMessage message) {
		return switch (message.editor) {
			case COMMAND_BLOCK, COMMAND_MINECART -> new GuiCommandBlockEditor(message);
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

	protected int getTitleY() {
		return TITLE_Y;
	}

	protected int getBottom() {
		return BOTTOM;
	}

	protected void addBottomButtons() {
		addButton(-154, getBottom(), BOTTOM_BUTTON_WIDTH, "gui.done", () -> send(IEditableTile.DONE));
		addButton(4, getBottom(), BOTTOM_BUTTON_WIDTH, "gui.cancel", () -> mc.displayGuiScreen(null));
	}

	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		storeText();
		buttonList.clear();
		fields.clear();
		labels.clear();
		addContent();
		addBottomButtons();
	}

	/**
	 * All positions are from the middle of the screen.
	 */
	protected void addLabel(int left, int top, String text) {
		labels.add(new Label(width / 2 + left, top, text));
	}

	protected void addRightLabel(int right, int top, String text) {
		addLabel(right - fontRendererObj.getStringWidth(text), top, text);
	}

	protected ModernTextField addTextField(String key, int left, int top, int fieldWidth, int maxLength) {
		ModernTextField field = new ModernTextField(fontRendererObj, width / 2 + left, top, fieldWidth, BUTTON_HEIGHT);
		field.setMaxStringLength(maxLength);
		field.setText(data.hasKey(key, 8) ? data.getString(key) : formatNumber(data.getDouble(key)));
		if (fields.isEmpty()) {
			field.setFocused(true);
		}
		fields.add(new Field(key, field));
		return field;
	}

	/**
	 * @param tooltip Shown when the mouse is over the text field that was added last
	 */
	protected void setTooltip(String tooltip) {
		fields.get(fields.size() - 1).tooltip = tooltip;
	}

	protected String formatNumber(double number) {
		return number == Math.rint(number) ? Long.toString((long) number) : Float.toString((float) number);
	}

	protected GuiButton addButton(int left, int top, int buttonWidth, String text, Runnable action) {
		ActionButton button = new ActionButton(buttonList.size(), width / 2 + left, top, buttonWidth, I18n.format(text), action);
		buttonList.add(button);
		return button;
	}

	/**
	 * Adds a button that saves everything and does something on the server.
	 */
	protected GuiButton addActionButton(int left, int top, int buttonWidth, String text, String action) {
		return addButton(left, top, buttonWidth, text, () -> send(action));
	}

	/**
	 * Adds a button that changes between the options. The tag has the number of the option.
	 *
	 * @param options Translation keys
	 */
	protected void addOptionButton(String key, int left, int top, int buttonWidth, String... options) {
		int selected = Math.min(data.getByte(key) & 255, options.length - 1);
		addButton(left, top, buttonWidth, options[selected], () -> {
			data.setByte(key, (byte) ((selected + (isShiftKeyDown() ? options.length - 1 : 1)) % options.length));
			initGui();
		});
	}

	/**
	 * @param inverted If the tag is false when the button is on
	 */
	protected void addToggle(String key, int left, int top, int buttonWidth, boolean inverted) {
		addOptionButton(key, left, top, buttonWidth, inverted ? "options.on" : "options.off", inverted ? "options.off" : "options.on");
	}

	protected void storeText() {
		for (Field field : fields) {
			data.setString(field.key, field.textField.getText());
		}
	}

	protected void send(String action) {
		storeText();
		EtFuturum.networkWrapper.sendToServer(message.editor == IEditableTile.Editor.COMMAND_MINECART ? new BlockEditorUpdateMessage(message.x, action, data)
				: new BlockEditorUpdateMessage(message.x, message.y, message.z, action, data));
		mc.displayGuiScreen(null);
	}

	/**
	 * Called when the player changed the text of a text field.
	 */
	protected void onTextChanged() {
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.enabled && button instanceof ActionButton actionButton) {
			actionButton.action.run();
		}
	}

	protected boolean canFinish() {
		return true;
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
			if (canFinish()) {
				send(IEditableTile.DONE);
			}
			return;
		}
		if (key == Keyboard.KEY_TAB && !fields.isEmpty()) {
			focusNext();
			return;
		}
		for (Field field : fields) {
			if (field.textField.textboxKeyTyped(character, key)) {
				onTextChanged();
			}
		}
		super.keyTyped(character, key);
	}

	private void focusNext() {
		int focused = isShiftKeyDown() ? fields.size() - 1 : 0;
		for (int i = 0; i < fields.size(); i++) {
			if (fields.get(i).textField.isFocused()) {
				focused = i + (isShiftKeyDown() ? fields.size() - 1 : 1);
				fields.get(i).textField.setFocused(false);
			}
		}
		fields.get(focused % fields.size()).textField.setFocused(true);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		if (mc.currentScreen != this) {
			return;
		}
		//The one that has the focus now is the last one, as this is how some mods know which one gets the text of the keyboard
		ModernTextField clicked = null;
		for (Field field : fields) {
			if (field.textField.contains(mouseX, mouseY)) {
				clicked = field.textField;
			} else {
				field.textField.mouseClicked(mouseX, mouseY, button);
			}
		}
		if (clicked != null) {
			clicked.mouseClicked(mouseX, mouseY, button);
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
		for (Field field : fields) {
			field.textField.setFocused(false);
		}
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}

	protected void drawBehindFields() {
	}

	protected void drawContent(int mouseX, int mouseY) {
	}

	/**
	 * A box that looks like a text field.
	 */
	protected static void drawBox(int left, int top, int boxWidth, int boxHeight) {
		drawRect(left, top, left + boxWidth, top + boxHeight, 0xFF000000 | LABEL_COLOR);
		drawRect(left + 1, top + 1, left + boxWidth - 1, top + boxHeight - 1, 0xFF000000);
	}

	@Override
	@SuppressWarnings("unchecked")
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (title != null) {
			drawCenteredString(fontRendererObj, I18n.format(title), width / 2, getTitleY(), TITLE_COLOR);
		}
		drawBehindFields();
		for (Label label : labels) {
			drawString(fontRendererObj, label.text, label.left, label.top, LABEL_COLOR);
		}
		for (Field field : fields) {
			field.textField.drawTextBox();
		}
		drawContent(mouseX, mouseY);
		for (Field field : fields) {
			if (field.tooltip != null && field.textField.contains(mouseX, mouseY)) {
				WidgetTooltip.setPlain(true);
				List<String> lines = fontRendererObj.listFormattedStringToWidth(field.tooltip, TOOLTIP_WIDTH);
				drawHoveringText(lines, mouseX, WidgetTooltip.getMouseY(mouseY, field.textField.getTop(), BUTTON_HEIGHT, lines.size(), height), fontRendererObj);
				WidgetTooltip.setPlain(false);
			}
		}
	}

	private static final class Field {

		private final String key;
		private final ModernTextField textField;
		private String tooltip;

		private Field(String key, ModernTextField textField) {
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
