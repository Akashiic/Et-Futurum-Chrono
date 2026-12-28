package ganymedes01.etfuturum.client.renderer.entity;

import ganymedes01.etfuturum.items.ModernPaintings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.item.EntityPainting.EnumArt;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Renders paintings that have a texture for each one, in pixels like the renderer of this version.
 */
public final class ModernPaintingRenderer implements IResourceManagerReloadListener {

	public static final ModernPaintingRenderer INSTANCE = new ModernPaintingRenderer();

	private static final ResourceLocation BACK = getLocation("back");
	private static final int BLOCK = 16;
	private static final double HALF_DEPTH = 0.5;
	/** The size of the edges in the texture of the back. */
	private static final double EDGE = 1 / 16D;

	/** It is empty if there is no texture, which happens to the old paintings if the newer version could not be downloaded. */
	private static Map<EnumArt, Optional<ResourceLocation>> textures = new HashMap<>();

	private ModernPaintingRenderer() {
	}

	public interface LightSetter {
		/**
		 * Sets the light for the block of the painting that has its center here.
		 */
		void set(float x, float y);
	}

	@Override
	public void onResourceManagerReload(IResourceManager manager) {
		textures = new HashMap<>();
	}

	private static ResourceLocation getLocation(String name) {
		return new ResourceLocation("textures/painting/" + name + ".png");
	}

	private static Optional<ResourceLocation> findTexture(EnumArt art) {
		String name = ModernPaintings.getName(art);
		if (name == null) {
			return Optional.empty();
		}
		ResourceLocation location = getLocation(name);
		try {
			Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream().close();
			return Optional.of(location);
		} catch (IOException e) {
			return Optional.empty();
		}
	}

	/**
	 * @return If it has a texture. If not, it has to be rendered from the texture with all paintings.
	 */
	public static boolean render(EnumArt art, LightSetter light) {
		Optional<ResourceLocation> texture = textures.computeIfAbsent(art, ModernPaintingRenderer::findTexture);
		if (!texture.isPresent()) {
			return false;
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture.get());
		renderBlocks(art, light, true);
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACK);
		renderBlocks(art, light, false);
		return true;
	}

	private static void renderBlocks(EnumArt art, LightSetter light, boolean front) {
		int columns = art.sizeX / BLOCK;
		int rows = art.sizeY / BLOCK;
		Tessellator tessellator = Tessellator.instance;
		for (int column = 0; column < columns; column++) {
			for (int row = 0; row < rows; row++) {
				double minX = column * BLOCK - art.sizeX / 2D;
				double minY = row * BLOCK - art.sizeY / 2D;
				double maxX = minX + BLOCK;
				double maxY = minY + BLOCK;
				light.set((float) (minX + maxX) / 2, (float) (minY + maxY) / 2);
				tessellator.startDrawingQuads();
				if (front) {
					double minU = (columns - column - 1) / (double) columns;
					double maxU = (columns - column) / (double) columns;
					double minV = (rows - row - 1) / (double) rows;
					double maxV = (rows - row) / (double) rows;
					tessellator.setNormal(0, 0, -1);
					tessellator.addVertexWithUV(maxX, minY, -HALF_DEPTH, minU, maxV);
					tessellator.addVertexWithUV(minX, minY, -HALF_DEPTH, maxU, maxV);
					tessellator.addVertexWithUV(minX, maxY, -HALF_DEPTH, maxU, minV);
					tessellator.addVertexWithUV(maxX, maxY, -HALF_DEPTH, minU, minV);
				} else {
					addBackAndEdges(tessellator, minX, minY, maxX, maxY, row == rows - 1, row == 0, column == columns - 1, column == 0);
				}
				tessellator.draw();
			}
		}
	}

	private static void addBackAndEdges(Tessellator tessellator, double minX, double minY, double maxX, double maxY, boolean top, boolean bottom, boolean left, boolean right) {
		tessellator.setNormal(0, 0, 1);
		tessellator.addVertexWithUV(maxX, maxY, HALF_DEPTH, 1, 0);
		tessellator.addVertexWithUV(minX, maxY, HALF_DEPTH, 0, 0);
		tessellator.addVertexWithUV(minX, minY, HALF_DEPTH, 0, 1);
		tessellator.addVertexWithUV(maxX, minY, HALF_DEPTH, 1, 1);
		if (top) {
			tessellator.setNormal(0, 1, 0);
			tessellator.addVertexWithUV(maxX, maxY, -HALF_DEPTH, 0, 0);
			tessellator.addVertexWithUV(minX, maxY, -HALF_DEPTH, 1, 0);
			tessellator.addVertexWithUV(minX, maxY, HALF_DEPTH, 1, EDGE);
			tessellator.addVertexWithUV(maxX, maxY, HALF_DEPTH, 0, EDGE);
		}
		if (bottom) {
			tessellator.setNormal(0, -1, 0);
			tessellator.addVertexWithUV(maxX, minY, HALF_DEPTH, 0, 0);
			tessellator.addVertexWithUV(minX, minY, HALF_DEPTH, 1, 0);
			tessellator.addVertexWithUV(minX, minY, -HALF_DEPTH, 1, EDGE);
			tessellator.addVertexWithUV(maxX, minY, -HALF_DEPTH, 0, EDGE);
		}
		if (left) {
			tessellator.setNormal(-1, 0, 0);
			tessellator.addVertexWithUV(maxX, maxY, HALF_DEPTH, EDGE, 0);
			tessellator.addVertexWithUV(maxX, minY, HALF_DEPTH, EDGE, 1);
			tessellator.addVertexWithUV(maxX, minY, -HALF_DEPTH, 0, 1);
			tessellator.addVertexWithUV(maxX, maxY, -HALF_DEPTH, 0, 0);
		}
		if (right) {
			tessellator.setNormal(1, 0, 0);
			tessellator.addVertexWithUV(minX, maxY, -HALF_DEPTH, EDGE, 0);
			tessellator.addVertexWithUV(minX, minY, -HALF_DEPTH, EDGE, 1);
			tessellator.addVertexWithUV(minX, minY, HALF_DEPTH, 0, 1);
			tessellator.addVertexWithUV(minX, maxY, HALF_DEPTH, 0, 0);
		}
	}
}
