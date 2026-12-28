package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.Tessellator;

/**
 * A box like the ones of newer versions: its size doesn't have to be a whole number, and it can grow by different amounts in each direction.
 */
public class PreciseBox extends ModelBox {

	private final TexturedQuad[] quads;

	/**
	 * @param grow How much it grows to each side in the directions of x, y and z, which doesn't change the texture
	 */
	public PreciseBox(ModelRenderer part, float u, float v, float x, float y, float z, float width, float height, float depth, float[] grow, boolean isMirrored) {
		super(part, 0, 0, x, y, z, 0, 0, 0, 0);
		float minX = isMirrored ? x + width + grow[0] : x - grow[0];
		float maxX = isMirrored ? x - grow[0] : x + width + grow[0];
		float minY = y - grow[1];
		float maxY = y + height + grow[1];
		float minZ = z - grow[2];
		float maxZ = z + depth + grow[2];
		float[][] corners = {{minX, minY, minZ}, {maxX, minY, minZ}, {maxX, maxY, minZ}, {minX, maxY, minZ}, {minX, minY, maxZ}, {maxX, minY, maxZ}, {maxX, maxY, maxZ}, {minX, maxY, maxZ}};
		float front = u + depth;
		float left = front + width;
		float back = left + depth;
		float top = v + depth;
		float bottom = top + height;
		quads = new TexturedQuad[]{
				quad(part, corners, new int[]{5, 1, 2, 6}, left, top, back, bottom),
				quad(part, corners, new int[]{0, 4, 7, 3}, u, top, front, bottom),
				quad(part, corners, new int[]{5, 4, 0, 1}, front, v, left, top),
				quad(part, corners, new int[]{2, 3, 7, 6}, left, top, left + width, v),
				quad(part, corners, new int[]{1, 0, 3, 2}, front, top, left, bottom),
				quad(part, corners, new int[]{4, 5, 6, 7}, back, top, back + width, bottom)};
		if (isMirrored) {
			for (TexturedQuad quad : quads) {
				quad.flipFace();
			}
		}
	}

	private static TexturedQuad quad(ModelRenderer part, float[][] corners, int[] indices, float u1, float v1, float u2, float v2) {
		float[][] texture = {{u2, v1}, {u1, v1}, {u1, v2}, {u2, v2}};
		PositionTextureVertex[] vertices = new PositionTextureVertex[indices.length];
		for (int i = 0; i < indices.length; i++) {
			float[] corner = corners[indices[i]];
			vertices[i] = new PositionTextureVertex(corner[0], corner[1], corner[2], texture[i][0] / part.textureWidth, texture[i][1] / part.textureHeight);
		}
		return new TexturedQuad(vertices);
	}

	@Override
	public void render(Tessellator tessellator, float scale) {
		for (TexturedQuad quad : quads) {
			quad.draw(tessellator, scale);
		}
	}
}
