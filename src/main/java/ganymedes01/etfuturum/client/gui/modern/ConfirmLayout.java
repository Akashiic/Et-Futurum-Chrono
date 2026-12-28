package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.util.Collections;
import java.util.List;

/**
 * Where newer versions have the texts and the buttons of the screens that ask something.
 */
public final class ConfirmLayout {

	private static final int SPACING = 8;
	private static final int BUTTONS_SPACE = 16;
	private static final int BUTTON_SPACING = 4;
	private static final int BUTTON_HEIGHT = 20;
	private static final int MAX_LINES = 15;
	/** Around the texts of the screen of the lost connections */
	private static final int MARGIN = 10;
	private static final int BUTTON_MARGIN = 2;

	/** Whether there is a line between the message and the buttons, which the screen draws on its own. */
	public static boolean hasWarning;
	private static int warningY;

	private ConfirmLayout() {
	}

	public static int getWarningY() {
		return warningY;
	}

	/**
	 * Draws the texts and moves the buttons, in the middle of the screen.
	 */
	public static void draw(GuiScreen screen, String title, String message, List<?> buttons, int buttonWidth) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		List<String> lines = splitText(font, message, screen.width - 50);
		int height = font.FONT_HEIGHT * (lines.size() + 1) + SPACING * 2 + BUTTONS_SPACE + BUTTON_HEIGHT;
		if (hasWarning) {
			height += font.FONT_HEIGHT + SPACING;
		}
		int y = (screen.height - height) / 2;
		drawCentered(font, title, screen.width, y);
		y += font.FONT_HEIGHT + SPACING;
		for (String line : lines) {
			drawCentered(font, line, screen.width, y);
			y += font.FONT_HEIGHT;
		}
		y += SPACING;
		if (hasWarning) {
			warningY = y;
			y += font.FONT_HEIGHT + SPACING;
		}
		y += BUTTONS_SPACE;
		int x = (screen.width - buttons.size() * (buttonWidth + BUTTON_SPACING) + BUTTON_SPACING) / 2;
		for (Object object : buttons) {
			GuiButton button = (GuiButton) object;
			button.xPosition = x;
			button.yPosition = y;
			button.width = buttonWidth;
			x += buttonWidth + BUTTON_SPACING;
		}
		hasWarning = false;
	}

	/**
	 * Does the same for the screen that says why the connection was lost.
	 */
	public static void drawDisconnected(GuiScreen screen, String title, List<String> reason, List<?> buttons) {
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		int lines = reason == null ? 0 : reason.size();
		int y = (screen.height - font.FONT_HEIGHT * (lines + 1) - MARGIN * 4 - BUTTON_HEIGHT - BUTTON_MARGIN * 2) / 2 + MARGIN;
		drawCentered(font, title, screen.width, y);
		y += font.FONT_HEIGHT + MARGIN * 2;
		for (int i = 0; i < lines; i++) {
			drawCentered(font, reason.get(i), screen.width, y);
			y += font.FONT_HEIGHT;
		}
		y += MARGIN + BUTTON_MARGIN;
		for (Object button : buttons) {
			((GuiButton) button).yPosition = y;
			y += BUTTON_HEIGHT + BUTTON_MARGIN * 2;
		}
	}

	@SuppressWarnings("unchecked")
	private static List<String> splitText(FontRenderer font, String text, int width) {
		if (text == null || text.isEmpty()) {
			return Collections.emptyList();
		}
		List<String> lines = font.listFormattedStringToWidth(text, width);
		return lines.subList(0, Math.min(lines.size(), MAX_LINES));
	}

	private static void drawCentered(FontRenderer font, String text, int screenWidth, int y) {
		font.drawStringWithShadow(text, (screenWidth - font.getStringWidth(text)) / 2, y, 0xFFFFFF);
	}
}
