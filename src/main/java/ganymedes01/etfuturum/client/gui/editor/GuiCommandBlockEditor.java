package ganymedes01.etfuturum.client.gui.editor;

import ganymedes01.etfuturum.client.gui.modern.CommandSuggestions;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.network.BlockEditorOpenMessage;
import ganymedes01.etfuturum.tileentities.IEditableTile;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

/**
 * For all command blocks and the minecart with one, which has fewer settings.
 */
public class GuiCommandBlockEditor extends GuiBlockEditor {

	private static final int MAX_COMMAND_LENGTH = 32500;
	private static final int MAX_SUGGESTIONS = 7;
	private static final int SUGGESTION_BACKGROUND = 0x80000000;
	private static final int OPTIONS_Y = 165;

	private final boolean isMinecart;
	private final int outputY;
	private ModernTextField outputField;
	private CommandSuggestions suggestions;

	public GuiCommandBlockEditor(BlockEditorOpenMessage message) {
		super(message, "advMode.setCommand");
		isMinecart = message.editor == IEditableTile.Editor.COMMAND_MINECART;
		outputY = isMinecart ? 150 : 135;
	}

	@Override
	protected int getTitleY() {
		return 20;
	}

	@Override
	protected int getBottom() {
		return height / 4 + 132;
	}

	@Override
	protected void addContent() {
		addLabel(-149, 40, I18n.format("advMode.command"));
		ModernTextField command = addTextField("command", -150, 50, 300, MAX_COMMAND_LENGTH);
		outputField = new ModernTextField(fontRendererObj, width / 2 - 150, outputY, 276, BUTTON_HEIGHT);
		outputField.setMaxStringLength(MAX_COMMAND_LENGTH);
		outputField.setEnabled(false);
		outputField.setText(data.getBoolean("track_output") ? data.getString("output") : "-");
		addOptionButton("track_output", 130, outputY, 20, "X", "O");
		if (!isMinecart) {
			addOptionButton("mode", -154, OPTIONS_Y, 100, "advMode.mode.sequence", "advMode.mode.auto", "advMode.mode.redstone");
			addOptionButton("conditional", -50, OPTIONS_Y, 100, "advMode.mode.unconditional", "advMode.mode.conditional");
			addOptionButton("always_active", 54, OPTIONS_Y, 100, "advMode.mode.redstoneTriggered", "advMode.mode.autoexec.bat");
		}
		if (ModernGuis.areActive()) {
			suggestions = new CommandSuggestions(fontRendererObj, command, true, MAX_SUGGESTIONS, SUGGESTION_BACKGROUND, 0);
			suggestions.setAllowed(true);
			suggestions.update();
			command.setSuggestions(suggestions);
		} else {
			suggestions = null;
		}
	}

	public void receiveSuggestions(String[] answer) {
		if (suggestions != null) {
			suggestions.receive(answer);
		}
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (suggestions != null) {
			suggestions.tick();
		}
	}

	@Override
	protected void onTextChanged() {
		if (suggestions != null) {
			suggestions.update();
		}
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (suggestions == null || !suggestions.keyTyped(key)) {
			super.keyTyped(character, key);
		}
	}

	@Override
	public void handleMouseInput() {
		if (suggestions == null || Mouse.getEventDWheel() == 0 || !suggestions.mouseScrolled(Mouse.getEventDWheel())) {
			super.handleMouseInput();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (suggestions == null || !suggestions.mouseClicked(mouseX, mouseY, button)) {
			outputField.mouseClicked(mouseX, mouseY, button);
			super.mouseClicked(mouseX, mouseY, button);
		}
	}

	@Override
	protected void drawContent(int mouseX, int mouseY) {
		if (!outputField.getText().isEmpty()) {
			drawString(fontRendererObj, I18n.format("advMode.previousOutput"), width / 2 - 149, outputY - 10, LABEL_COLOR);
			outputField.drawTextBox();
		}
		if (suggestions != null) {
			suggestions.draw(mouseX, mouseY);
		}
	}
}
