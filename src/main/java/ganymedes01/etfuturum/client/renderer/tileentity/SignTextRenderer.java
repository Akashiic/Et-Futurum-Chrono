package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

/**
 * Draws dyed and glowing text on signs.
 */
public class SignTextRenderer {

	public static final int LINE_HEIGHT = 10;
	private static final int BLACK_OUTLINE = 0xF0EBCC;
	/** Distance between the text on both sides, in pixels of the font. */
	private static final float DEPTH = 8.4F;
	private static final int[] TEXT_COLORS = {0xFFFFFF, 0xFF681F, 0xFF00FF, 0x9AC0CD, 0xFFFF00, 0xBFFF00, 0xFF69B4, 0x808080, 0xD3D3D3, 0x00FFFF, 0xA020F0, 0x0000FF, 0x8B4513, 0x00FF00, 0xFF0000, 0x000000};

	private SignTextRenderer() {
	}

	/**
	 * Draws the text with its middle at the origin.
	 */
	private static void drawText(FontRenderer font, String[] lines, int lineHeight, int color, boolean glowing) {
		int rgb = TEXT_COLORS[color];
		int dark = getTextColor(color, false);
		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			int x = -font.getStringWidth(line) / 2;
			int y = i * lineHeight - lines.length * lineHeight / 2;
			if (glowing && !line.isEmpty()) {
				drawOutline(font, line, x, y, rgb == 0 ? BLACK_OUTLINE : dark);
			}
			font.drawString(line, x, y, glowing ? rgb : dark);
		}
	}

	/**
	 * @param color The metadata of the dye
	 */
	public static int getTextColor(int color, boolean glowing) {
		int rgb = TEXT_COLORS[color];
		return glowing ? rgb : (int) ((rgb >> 16 & 255) * 0.4F) << 16 | (int) ((rgb >> 8 & 255) * 0.4F) << 8 | (int) ((rgb & 255) * 0.4F);
	}

	private static void drawOutline(FontRenderer font, String line, int x, int y, int color) {
		for (int offsetX = -1; offsetX <= 1; offsetX++) {
			for (int offsetY = -1; offsetY <= 1; offsetY++) {
				if (offsetX != 0 || offsetY != 0) {
					font.drawString(line, x + offsetX, y + offsetY, color);
				}
			}
		}
	}

	/**
	 * Draws the text of one side in the world.
	 */
	public static void drawSide(FontRenderer font, SignContents contents, int side, int lineHeight) {
		boolean glowing = contents.isGlowing(side);
		float lightX = OpenGlHelper.lastBrightnessX;
		float lightY = OpenGlHelper.lastBrightnessY;
		if (glowing) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0xF0);
			GL11.glDisable(GL11.GL_LIGHTING);
		}
		drawText(font, contents.getText(side), lineHeight, contents.getColor(side), glowing);
		if (glowing) {
			OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
			GL11.glEnable(GL11.GL_LIGHTING);
		}
	}

	/**
	 * Draws both sides of a sign that isn't a hanging sign, from where the game draws the front.
	 */
	public static void drawBothSides(FontRenderer font, SignContents contents) {
		GL11.glDepthMask(false);
		drawSide(font, contents, SignContents.FRONT, LINE_HEIGHT);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, -DEPTH / 2);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glTranslatef(0, 0, DEPTH / 2);
		drawSide(font, contents, SignContents.BACK, LINE_HEIGHT);
		GL11.glPopMatrix();
		GL11.glDepthMask(true);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
