package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * A chest with the texture layout of newer versions, where both halves of a double chest have their own texture. The front points to the south.
 */
public class ModelCopperChest extends ModelBase {

	private static final float PIXEL = 0.0625F;

	private final ModelRenderer bottom = new ModelRenderer(this, 0, 19);
	private final ModelRenderer lid = new ModelRenderer(this, 0, 0);
	private final ModelRenderer lock = new ModelRenderer(this, 0, 0);

	/**
	 * @param minX  Position of the left side
	 * @param lockX Position of the lock
	 */
	private ModelCopperChest(int minX, int width, int lockX, int lockWidth) {
		textureWidth = 64;
		textureHeight = 64;
		for (ModelRenderer part : new ModelRenderer[]{bottom, lid, lock}) {
			part.setTextureSize(textureWidth, textureHeight);
		}
		bottom.addBox(minX, 0, 1, width, 10, 14);
		lid.addBox(minX, 0, 0, width, 5, 14);
		lid.setRotationPoint(0, 9, 1);
		lock.addBox(lockX, -2, 14, lockWidth, 4, 1);
		lock.setRotationPoint(0, 9, 1);
	}

	public static ModelCopperChest single() {
		return new ModelCopperChest(1, 14, 7, 2);
	}

	/**
	 * @return The half that is connected on the side of X = 0
	 */
	public static ModelCopperChest left() {
		return new ModelCopperChest(0, 15, 0, 1);
	}

	/**
	 * @return The half that is connected on the side of X = 16
	 */
	public static ModelCopperChest right() {
		return new ModelCopperChest(1, 15, 15, 1);
	}

	/**
	 * @param openness From 0 to 1
	 */
	public void render(float openness) {
		lid.rotateAngleX = lock.rotateAngleX = -openness * (float) Math.PI / 2;
		bottom.render(PIXEL);
		lid.render(PIXEL);
		lock.render(PIXEL);
	}
}
