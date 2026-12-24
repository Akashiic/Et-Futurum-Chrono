package ganymedes01.etfuturum.client.renderer.tileentity;

import ganymedes01.etfuturum.blocks.BlockHangingSign;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

/**
 * Only renders the text, the sign itself is a normal block.
 */
public class TileEntityHangingSignRenderer extends TileEntitySpecialRenderer {

	public static final int MAX_LINE_WIDTH = 60;
	private static final int LINE_HEIGHT = 9;
	private static final int BLACK_OUTLINE = 0xF0EBCC;
	private static final float SCALE = 0.0140625F;
	private static final int[] TEXT_COLORS = {0xFFFFFF, 0xFF681F, 0xFF00FF, 0x9AC0CD, 0xFFFF00, 0xBFFF00, 0xFF69B4, 0x808080, 0xD3D3D3, 0x00FFFF, 0xA020F0, 0x0000FF, 0x8B4513, 0x00FF00, 0xFF0000, 0x000000};

	/**
	 * Draws the text with its middle at the origin.
	 *
	 * @param editLine The line with a mark that shows where to write, or -1
	 */
	public static void drawText(FontRenderer font, String[] lines, int color, boolean glowing, int editLine) {
		int rgb = TEXT_COLORS[color];
		int dark = (int) ((rgb >> 16 & 255) * 0.4F) << 16 | (int) ((rgb >> 8 & 255) * 0.4F) << 8 | (int) ((rgb & 255) * 0.4F);
		for (int i = 0; i < lines.length; i++) {
			String line = i == editLine ? "> " + lines[i] + " <" : lines[i];
			int x = -font.getStringWidth(line) / 2;
			int y = i * LINE_HEIGHT - lines.length * LINE_HEIGHT / 2;
			if (glowing && !line.isEmpty()) {
				drawOutline(font, line, x, y, rgb == 0 ? BLACK_OUTLINE : dark);
			}
			font.drawString(line, x, y, glowing ? rgb : dark);
		}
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

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
		if (!(tile.getBlockType() instanceof BlockHangingSign block)) {
			return;
		}
		TileEntityHangingSign sign = (TileEntityHangingSign) tile;
		for (int side = TileEntityHangingSign.FRONT; side <= TileEntityHangingSign.BACK; side++) {
			GL11.glPushMatrix();
			GL11.glTranslated(x + 0.5D, y + 0.625D, z + 0.5D);
			GL11.glRotatef(-block.getRotation(tile.getBlockMetadata()) * 22.5F + side * 180, 0, 1, 0);
			GL11.glTranslatef(0, -0.32F, 0.073F);
			GL11.glScalef(SCALE, -SCALE, SCALE);
			GL11.glNormal3f(0, 0, -SCALE);
			GL11.glDepthMask(false);
			boolean glowing = sign.isGlowing(side);
			float lightX = OpenGlHelper.lastBrightnessX;
			float lightY = OpenGlHelper.lastBrightnessY;
			if (glowing) {
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 0xF0, 0xF0);
				GL11.glDisable(GL11.GL_LIGHTING);
			}
			drawText(func_147498_b()/*getFontRenderer*/, sign.getText(side), sign.getColor(side), glowing, -1);
			if (glowing) {
				OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
				GL11.glEnable(GL11.GL_LIGHTING);
			}
			GL11.glDepthMask(true);
			GL11.glPopMatrix();
		}
		GL11.glColor4f(1, 1, 1, 1);
	}
}
