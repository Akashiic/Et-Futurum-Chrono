package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.opengl.GL11;

/**
 * A text field whose size includes its border, like in newer versions.
 */
public class ModernTextField extends GuiTextField {

	private static final int PADDING = 4;
	private static final int TEXT_HEIGHT = 8;
	private static final int TEXTURE_WIDTH = 200;
	private static final int TEXTURE_HEIGHT = 20;

	private final FontRenderer font;
	private final int left;
	private final int top;
	private final int boxWidth;
	private final int boxHeight;
	private CommandSuggestions suggestions;

	public ModernTextField(FontRenderer font, int left, int top, int boxWidth, int boxHeight) {
		super(font, left + PADDING, top + (boxHeight - TEXT_HEIGHT) / 2, boxWidth - PADDING * 2, TEXT_HEIGHT);
		this.font = font;
		this.left = left;
		this.top = top;
		this.boxWidth = boxWidth;
		this.boxHeight = boxHeight;
		setEnableBackgroundDrawing(false);
	}

	public void setSuggestions(CommandSuggestions suggestions) {
		this.suggestions = suggestions;
	}

	public int getLeft() {
		return left;
	}

	public int getTop() {
		return top;
	}

	public boolean contains(int mouseX, int mouseY) {
		return getVisible() && mouseX >= left && mouseX < left + boxWidth && mouseY >= top && mouseY < top + boxHeight;
	}

	/**
	 * The whole box can be clicked, not only the text.
	 */
	@Override
	public void mouseClicked(int mouseX, int mouseY, int button) {
		if (contains(mouseX, mouseY)) {
			super.mouseClicked(Math.max(xPosition, Math.min(mouseX, xPosition + width - 1)), yPosition, button);
		} else {
			super.mouseClicked(-1, -1, button);
		}
	}

	@Override
	public void drawTextBox() {
		if (!getVisible()) {
			return;
		}
		if (ModernGuis.areActive()) {
			GL11.glColor4f(1, 1, 1, 1);
			GuiSprites.drawNineSlice(isFocused() ? "widget/text_field_highlighted" : "widget/text_field", left, top, boxWidth, boxHeight, TEXTURE_WIDTH, TEXTURE_HEIGHT, 1);
		} else {
			Gui.drawRect(left, top, left + boxWidth, top + boxHeight, 0xFFA0A0A0);
			Gui.drawRect(left + 1, top + 1, left + boxWidth - 1, top + boxHeight - 1, 0xFF000000);
		}
		TextFields.drawText(font, this, xPosition, yPosition, suggestions);
	}
}
