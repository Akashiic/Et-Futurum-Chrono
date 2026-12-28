package ganymedes01.etfuturum.client.options;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

/**
 * The dark rectangles behind texts. Only the ones of the chat change if the player doesn't want them everywhere.
 */
public final class TextBackground {

	private static final int MARGIN = 2;
	private static final int LINE_HEIGHT = 9;

	private TextBackground() {
	}

	/**
	 * @param color The one that is used if the player has not chosen one for everything
	 */
	public static int getColor(int color) {
		return ModernOption.BACKGROUND_FOR_CHAT_ONLY.isOn() ? color : getChatColor(1F);
	}

	/**
	 * Does the same with only the opacity, from 0 to 1.
	 */
	public static float getOpacity(float opacity) {
		return ModernOption.BACKGROUND_FOR_CHAT_ONLY.isOn() ? opacity : ModernOption.TEXT_BACKGROUND.getScale();
	}

	/**
	 * @param opacity Of the text
	 */
	public static int getChatColor(float opacity) {
		return Math.round(ModernOption.TEXT_BACKGROUND.getScale() * opacity * 255) << 24;
	}

	/**
	 * Behind a text that normally has nothing there.
	 */
	public static void draw(FontRenderer font, String text, int x, int y, int alpha) {
		if (!ModernOption.BACKGROUND_FOR_CHAT_ONLY.isOn()) {
			Gui.drawRect(x - MARGIN, y - MARGIN, x + font.getStringWidth(text) + MARGIN, y + LINE_HEIGHT + MARGIN, getChatColor(alpha / 255F));
			//The rectangle turns it off
			GL11.glEnable(GL11.GL_BLEND);
		}
	}
}
