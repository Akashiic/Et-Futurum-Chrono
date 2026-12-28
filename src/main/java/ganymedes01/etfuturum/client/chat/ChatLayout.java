package ganymedes01.etfuturum.client.chat;

import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.Minecraft;

/**
 * Where things are in the chat, with its bottom and the start of the texts at 0, 0.
 */
public final class ChatLayout {

	public static final int LINE_HEIGHT = 9;
	/** From the side of the screen to the texts */
	public static final int TEXT_X = 4;
	/** From the bottom of the screen */
	public static final int BOTTOM = 40;

	private static final int TEXT_HEIGHT = 8;

	private ChatLayout() {
	}

	/**
	 * With the space that the player wants between the lines.
	 */
	public static int getLineHeight() {
		return (int) (LINE_HEIGHT * (ModernOption.CHAT_LINE_SPACING.getScale() + 1D));
	}

	/**
	 * @return How far the text is from the bottom of its line
	 */
	public static int getTextHeight() {
		double spacing = ModernOption.CHAT_LINE_SPACING.getScale();
		return (int) Math.round(TEXT_HEIGHT * (spacing + 1D) - TEXT_HEIGHT / 2 * spacing);
	}

	public static float getTextOpacity() {
		return Minecraft.getMinecraft().gameSettings.chatOpacity * 0.9F + 0.1F;
	}
}
