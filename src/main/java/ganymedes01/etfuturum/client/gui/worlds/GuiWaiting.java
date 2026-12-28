package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/**
 * Says what the game is doing, until something else opens another screen.
 */
public class GuiWaiting extends GuiScreen {

	private static final String[] DOTS = {"O o o", "o O o", "o o O", "o O o"};
	private static final int DOTS_TIME = 300;
	private static final int TITLE_Y = 80;
	private static final int DOTS_Y = 120;
	private static final int MAX_WIDTH = 360;

	private final String title;
	private final String message;

	public GuiWaiting(String title, String message) {
		this.title = title;
		this.message = message;
	}

	/**
	 * It can't be closed.
	 */
	@Override
	protected void keyTyped(char character, int key) {
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		drawCenteredString(fontRendererObj, title, width / 2, TITLE_Y, 0xFFFFFF);
		drawCenteredString(fontRendererObj, DOTS[(int) (Minecraft.getSystemTime() / DOTS_TIME % DOTS.length)], width / 2, DOTS_Y, 0xA0A0A0);
		int y = DOTS_Y + fontRendererObj.FONT_HEIGHT + 3;
		for (Object line : fontRendererObj.listFormattedStringToWidth(message, MAX_WIDTH)) {
			drawCenteredString(fontRendererObj, (String) line, width / 2, y, 0xAAAAAA);
			y += fontRendererObj.FONT_HEIGHT;
		}
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
