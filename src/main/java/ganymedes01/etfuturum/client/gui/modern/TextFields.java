package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiTextFieldAccessor;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

/**
 * Draws the text of text fields, which can have more than one color and a gray part that the player can add.
 */
public final class TextFields {

	private static final int CURSOR_BLINK = 6;
	private static final int SUGGESTION_COLOR = 0x808080;
	private static final int CURSOR_TOP = 1;
	private static final int CURSOR_BOTTOM = 10;

	private TextFields() {
	}

	/**
	 * @param x           Where the text starts
	 * @param suggestions Can be null
	 */
	public static void drawText(FontRenderer font, GuiTextField field, int x, int y, CommandSuggestions suggestions) {
		drawText(font, field, x, y, suggestions, "");
	}

	/**
	 * @param format Before every part of the text
	 */
	public static void drawText(FontRenderer font, GuiTextField field, int x, int y, CommandSuggestions suggestions, String format) {
		GuiTextFieldAccessor accessor = (GuiTextFieldAccessor) field;
		int color = accessor.getIsEnabled() ? accessor.getEnabledColor() : accessor.getDisabledColor();
		int offset = accessor.getLineScrollOffset();
		String text = field.getText();
		String shown = font.trimStringToWidth(text.substring(offset), field.getWidth());
		int cursor = field.getCursorPosition() - offset;
		boolean isCursorShown = cursor >= 0 && cursor <= shown.length();
		boolean isInside = field.getCursorPosition() < text.length() || text.length() >= field.getMaxStringLength();
		int end = x;
		if (!shown.isEmpty()) {
			end = drawColored(font, isCursorShown ? shown.substring(0, cursor) : shown, offset, x, y, color, suggestions, format) + 1;
		}
		int cursorX = end;
		if (!isCursorShown) {
			cursorX = cursor > 0 ? x + field.width : x;
		} else if (isInside) {
			cursorX--;
			if (cursor < shown.length()) {
				drawColored(font, shown.substring(cursor), offset + cursor, cursorX, y, color, suggestions, format);
			}
		}
		String suggestion = suggestions == null ? null : suggestions.getSuffix();
		if (!isInside && suggestion != null) {
			font.drawStringWithShadow(suggestion, cursorX - 1, y, SUGGESTION_COLOR);
		}
		int selection = Math.max(0, Math.min(field.getSelectionEnd() - offset, shown.length()));
		if (selection != cursor) {
			int right = field.xPosition + field.width;
			drawSelection(Math.min(cursorX, right), y - CURSOR_TOP, Math.min(x + font.getStringWidth(shown.substring(0, selection)) - 1, right), y + CURSOR_BOTTOM);
		}
		if (field.isFocused() && isCursorShown && accessor.getCursorCounter() / CURSOR_BLINK % 2 == 0) {
			if (isInside) {
				Gui.drawRect(cursorX, y - CURSOR_TOP, cursorX + 1, y + CURSOR_BOTTOM, 0xFF000000 | color);
			} else {
				font.drawStringWithShadow("_", cursorX, y, color);
			}
		}
	}

	/**
	 * @param offset Where the part starts in the whole text
	 * @return The position after it
	 */
	private static int drawColored(FontRenderer font, String part, int offset, int x, int y, int color, CommandSuggestions suggestions, String format) {
		int start = 0;
		while (start < part.length()) {
			int partColor = suggestions == null ? color : suggestions.getColor(offset + start, color);
			int end = start + 1;
			while (end < part.length() && (suggestions == null || suggestions.getColor(offset + end, color) == partColor)) {
				end++;
			}
			String colored = part.substring(start, end);
			font.drawStringWithShadow(format + colored, x, y, partColor);
			x += font.getStringWidth(colored);
			start = end;
		}
		return x;
	}

	/**
	 * Inverts the colors, like in all text fields.
	 */
	public static void drawSelection(int x0, int y0, int x1, int y1) {
		Tessellator tessellator = Tessellator.instance;
		int left = Math.min(x0, x1);
		int right = Math.max(x0, x1);
		GL11.glColor4f(0, 0, 1, 1);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
		GL11.glLogicOp(GL11.GL_OR_REVERSE);
		tessellator.startDrawingQuads();
		tessellator.addVertex(left, y1, 0);
		tessellator.addVertex(right, y1, 0);
		tessellator.addVertex(right, y0, 0);
		tessellator.addVertex(left, y0, 0);
		tessellator.draw();
		GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
