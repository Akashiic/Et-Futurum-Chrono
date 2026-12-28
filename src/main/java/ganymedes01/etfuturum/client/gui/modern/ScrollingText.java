package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.MathHelper;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.IntBuffer;

/**
 * Texts that don't fit in their place move from one side to the other.
 */
public final class ScrollingText {

	private static final IntBuffer BOX = BufferUtils.createIntBuffer(16);
	private static final double MIN_SECONDS = 3D;
	private static final double SECONDS_PER_PIXEL = 0.5D;

	private ScrollingText() {
	}

	/**
	 * @return Whether the text needs it. If not, nothing was drawn.
	 */
	public static boolean draw(FontRenderer font, String text, int left, int right, int y, int color) {
		GuiScreen screen = Minecraft.getMinecraft().currentScreen;
		int hidden = font.getStringWidth(text) - (right - left);
		if (hidden <= 0 || right <= left || !ModernGuis.isMenu(screen)) {
			return false;
		}
		double seconds = Minecraft.getSystemTime() / 1000D;
		double period = Math.max(hidden * SECONDS_PER_PIXEL, MIN_SECONDS);
		double position = Math.sin(Math.PI / 2D * Math.cos(Math.PI * 2D * seconds / period)) / 2D + 0.5D;
		boolean wasClipping = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		if (wasClipping) {
			BOX.clear();
			GL11.glGetInteger(GL11.GL_SCISSOR_BOX, BOX);
		}
		MenuBackground.startClipping(left, 0, right - left, screen.height, screen.height);
		if (wasClipping) {
			//Lists already clip what is above and below them
			int scale = Minecraft.getMinecraft().displayHeight / screen.height;
			GL11.glScissor(left * scale, BOX.get(1), (right - left) * scale, BOX.get(3));
		}
		font.drawStringWithShadow(text, left - MathHelper.floor_double(position * hidden), y, color);
		if (wasClipping) {
			GL11.glScissor(BOX.get(0), BOX.get(1), BOX.get(2), BOX.get(3));
		} else {
			MenuBackground.stopClipping();
		}
		return true;
	}
}
