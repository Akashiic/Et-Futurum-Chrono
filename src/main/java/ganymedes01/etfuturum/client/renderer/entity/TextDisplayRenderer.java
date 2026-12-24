package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.core.utils.helpers.TextComponents;
import ganymedes01.etfuturum.entities.EntityTextDisplay;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.opengl.GL11;

public class TextDisplayRenderer extends DisplayRenderer<EntityTextDisplay> {

	private static final float SCALE = 0.025F;
	private static final int LINE_HEIGHT = 10;
	private static final int CHAT_BACKGROUND = 0x40000000;
	/** Fainter texts don't pass the alpha test. */
	private static final int MIN_OPACITY = 26;
	private static final int WHITE = 0xFFFFFF;

	@Override
	protected void renderContent(EntityTextDisplay display, float progress, float partialTicks) {
		FontRenderer font = getFontRendererFromRenderManager();
		TextLayout layout = (TextLayout) display.getLayout();
		if (layout == null) {
			layout = new TextLayout(font, TextComponents.format(display.getText()), display.getLineWidth());
			display.setLayout(layout);
		}
		if (layout.lines.isEmpty()) {
			return;
		}
		int height = layout.lines.size() * LINE_HEIGHT;
		int background = display.hasDefaultBackground() ? CHAT_BACKGROUND : display.getBackground(progress);
		int opacity = display.getOpacity(progress);

		GL11.glScalef(SCALE, -SCALE, SCALE);
		GL11.glTranslatef(1 - layout.width / 2F, 1 - height, 0);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		if (display.isSeeThrough()) {
			GL11.glDisable(GL11.GL_DEPTH_TEST);
		}
		if (background >>> 24 != 0) {
			drawBackground(layout.width, height, background);
		}
		if (opacity >= MIN_OPACITY) {
			GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
			GL11.glPolygonOffset(-1, -10);
			if (display.hasShadow()) {
				//The shadow is in the same plane as the text, so it must not be in the depth buffer yet when the text is drawn
				GL11.glDepthMask(false);
				drawLines(font, display, layout, opacity, true);
				GL11.glDepthMask(true);
				GL11.glColorMask(false, false, false, false);
				drawLines(font, display, layout, opacity, true);
				GL11.glColorMask(true, true, true, true);
			} else {
				drawLines(font, display, layout, opacity, false);
			}
			GL11.glPolygonOffset(0, 0);
			GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
		}
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glColor4f(1, 1, 1, 1);
	}

	private static void drawBackground(int width, int height, int color) {
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_I(color & WHITE, color >>> 24);
		tessellator.addVertex(-1, height, 0);
		tessellator.addVertex(width, height, 0);
		tessellator.addVertex(width, -1, 0);
		tessellator.addVertex(-1, -1, 0);
		tessellator.draw();
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
	}

	private static void drawLines(FontRenderer font, EntityTextDisplay display, TextLayout layout, int opacity, boolean shadow) {
		for (int i = 0; i < layout.lines.size(); i++) {
			int space = layout.width - layout.widths[i];
			int x = switch (display.getAlignment()) {
				case LEFT -> 0;
				case RIGHT -> space;
				default -> space / 2;
			};
			font.drawString(layout.lines.get(i), x, i * LINE_HEIGHT, opacity << 24 | WHITE, shadow);
		}
	}
}
