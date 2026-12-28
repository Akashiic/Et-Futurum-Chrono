package ganymedes01.etfuturum.client.gui.modern;

import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiScreenButtonsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import java.util.List;

/**
 * Where newer versions put the tooltips of buttons and slots: below them, or above where there is no space, so that they don't cover them.
 */
public final class WidgetTooltip {

	private static final int MARGIN = 3;
	private static final int MAX_DISTANCE = 5;
	/** How much above the mouse tooltips are in 1.7.10 */
	private static final int OFFSET = 12;
	private static final int LINE_HEIGHT = 10;
	private static final int TITLE_SPACE = 2;
	private static final int MAX_WIDTH = 170;

	private static boolean isPlain;
	private static boolean isFirstLine;

	private WidgetTooltip() {
	}

	/**
	 * @param mouseY       From the top of the screen, such as {@code widgetY}
	 * @param screenHeight See {@link GuiScreen#height}
	 * @return Where the mouse has to be for {@code drawHoveringText} to put the tooltip in the right place.
	 */
	public static int getMouseY(int mouseY, int widgetY, int widgetHeight, int lines, int screenHeight) {
		if (!ModernGuis.areActive()) {
			return mouseY;
		}
		int height = lines * LINE_HEIGHT - TITLE_SPACE + MARGIN * 2;
		int y = mouseY + MARGIN;
		if (widgetY + widgetHeight * 2 + height <= screenHeight - MAX_DISTANCE) {
			y += getDistance(y, widgetY, widgetHeight);
		} else {
			y -= height + getDistance(y, widgetY + widgetHeight, widgetHeight);
		}
		return y + OFFSET;
	}

	/**
	 * Draws the explanation of a button or text field, which is not wide.
	 */
	public static void draw(GuiScreen screen, String text, int widgetY, int widgetHeight, int mouseX, int mouseY) {
		List<String> lines = Minecraft.getMinecraft().fontRenderer.listFormattedStringToWidth(text, MAX_WIDTH);
		setPlain(true);
		((GuiScreenButtonsAccessor) screen).etfuturum$drawText(lines, mouseX, getMouseY(mouseY, widgetY, widgetHeight, lines.size(), screen.height));
		setPlain(false);
	}

	/**
	 * @param plain The first line is not the name of something, so there is no space below it.
	 */
	public static void setPlain(boolean plain) {
		isPlain = plain && ModernGuis.areActive();
		isFirstLine = true;
	}

	public static boolean isPlain() {
		return isPlain;
	}

	public static int moveLine(int y) {
		if (!isPlain) {
			return y;
		}
		int moved = isFirstLine ? y : y - TITLE_SPACE;
		isFirstLine = false;
		return moved;
	}

	private static int getDistance(int y, int widgetY, int widgetHeight) {
		float distance = Math.min(Math.abs(y - widgetY), widgetHeight) / (float) widgetHeight;
		int farthest = widgetHeight - MARGIN;
		return Math.round(farthest + distance * (MAX_DISTANCE - farthest));
	}
}
