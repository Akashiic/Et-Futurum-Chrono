package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;

/**
 * Draws the small textures that the newer versions have for each part of the screens, instead of one big texture.
 */
public final class GuiSprites {

	private static final Map<String, ResourceLocation> SPRITES = new HashMap<>();

	private GuiSprites() {
	}

	/**
	 * @param name Path of the texture inside of textures/gui/sprites, without its extension.
	 */
	public static ResourceLocation get(String name) {
		return SPRITES.computeIfAbsent(name, key -> new ResourceLocation("textures/gui/sprites/" + key + ".png"));
	}

	public static void bind(ResourceLocation texture) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
	}

	private static void prepare() {
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
	}

	/**
	 * Draws the whole texture. The color that was set in GL stays, so that it can be tinted.
	 */
	public static void draw(String name, int x, int y, int width, int height) {
		draw(get(name), x, y, width, height);
	}

	public static void draw(ResourceLocation texture, int x, int y, int width, int height) {
		drawPart(texture, x, y, width, height, 0, 0, width, height, width, height);
	}

	/**
	 * Draws a part of the texture. It can be bigger than the texture, which is repeated then.
	 */
	public static void drawPart(ResourceLocation texture, int x, int y, int width, int height, double u, double v, double partWidth, double partHeight,
			double textureWidth, double textureHeight) {
		bind(texture);
		prepare();
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		addQuad(tessellator, x, y, width, height, u, v, partWidth, partHeight, textureWidth, textureHeight);
		tessellator.draw();
	}

	private static void addQuad(Tessellator tessellator, double x, double y, double width, double height, double u, double v, double partWidth,
			double partHeight, double textureWidth, double textureHeight) {
		double minU = u / textureWidth;
		double maxU = (u + partWidth) / textureWidth;
		double minV = v / textureHeight;
		double maxV = (v + partHeight) / textureHeight;
		tessellator.addVertexWithUV(x, y + height, 0, minU, maxV);
		tessellator.addVertexWithUV(x + width, y + height, 0, maxU, maxV);
		tessellator.addVertexWithUV(x + width, y, 0, maxU, minV);
		tessellator.addVertexWithUV(x, y, 0, minU, minV);
	}

	/**
	 * Draws a texture with any size. Its border stays as it is, and what is inside of it is repeated or cut.
	 */
	public static void drawNineSlice(String name, int x, int y, int width, int height, int textureWidth, int textureHeight, int border) {
		bind(get(name));
		prepare();
		drawNineSlice(x, y, width, height, 0, 0, textureWidth, textureHeight, border, textureWidth, textureHeight);
	}

	/**
	 * Draws only a part of the result, everything between two of its columns.
	 */
	public static void drawNineSliceColumns(String name, int x, int y, int width, int height, int firstColumn, int endColumn, int textureWidth, int textureHeight, int border) {
		bind(get(name));
		prepare();
		drawNineSlice(x, y, width, height, firstColumn, endColumn, 0, 0, textureWidth, textureHeight, border, textureWidth, textureHeight);
	}

	/**
	 * Does the same with a part of the texture that is bound.
	 */
	public static void drawNineSlice(int x, int y, int width, int height, int u, int v, int partWidth, int partHeight, int border, int textureWidth,
			int textureHeight) {
		drawNineSlice(x, y, width, height, 0, width, u, v, partWidth, partHeight, border, textureWidth, textureHeight);
	}

	private static void drawNineSlice(int x, int y, int width, int height, int firstColumn, int endColumn, int u, int v, int partWidth, int partHeight, int border,
			int textureWidth, int textureHeight) {
		int borderX = Math.min(border, width / 2);
		int borderY = Math.min(border, height / 2);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		for (int top = 0; top < height; ) {
			int sliceV = getSlice(top, height, partHeight, borderY);
			int sliceHeight = getSliceSize(top, height, partHeight, borderY);
			for (int left = 0; left < width; ) {
				int sliceU = getSlice(left, width, partWidth, borderX);
				int sliceWidth = getSliceSize(left, width, partWidth, borderX);
				int first = Math.max(left, firstColumn);
				int visibleWidth = Math.min(left + sliceWidth, endColumn) - first;
				if (visibleWidth > 0) {
					addQuad(tessellator, x + first, y + top, visibleWidth, sliceHeight, u + sliceU + first - left, v + sliceV, visibleWidth, sliceHeight, textureWidth, textureHeight);
				}
				left += sliceWidth;
			}
			top += sliceHeight;
		}
		tessellator.draw();
	}

	private static int getSlice(int position, int size, int partSize, int border) {
		if (position < border) {
			return 0;
		}
		return position >= size - border ? partSize - border : border;
	}

	private static int getSliceSize(int position, int size, int partSize, int border) {
		if (position < border || position >= size - border) {
			return Math.max(border, 1);
		}
		return Math.min(partSize - border * 2, size - border - position);
	}
}
