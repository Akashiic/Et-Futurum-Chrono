package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWolf;

/**
 * Wolves of this version stand one pixel beside their middle, newer ones do not.
 */
public final class WolfBoxes {

	private static final float MIDDLE = 1;

	private WolfBoxes() {
	}

	/**
	 * Replaces the boxes of a wolf with the ones of newer versions.
	 *
	 * @param isCentered If the wolf that wears the model is in the middle too
	 */
	public static void replace(ModelWolf model, float grow, boolean isCentered) {
		float x = isCentered ? MIDDLE : 0;
		ModelRenderer head = clear(model, 0);
		head.setTextureOffset(0, 0).addBox(x - 3, -3, -2, 6, 6, 4, grow);
		head.setTextureOffset(16, 14).addBox(x - 3, -5, 0, 2, 2, 1, grow);
		head.setTextureOffset(16, 14).addBox(x + 1, -5, 0, 2, 2, 1, grow);
		head.setTextureOffset(0, 10).addBox(x - 1.5F, -0.001F, -5, 3, 3, 4, grow);
		clear(model, 1).setTextureOffset(18, 14).addBox(x - 4, -2, -3, 6, 9, 6, grow);
		clear(model, 2).setTextureOffset(21, 0).addBox(x - 4, -3, -3, 8, 6, 7, grow);
		for (int i = 3; i < 7; i++) {
			ModelRenderer leg = clear(model, i);
			leg.mirror = i % 2 == 1; // Right legs
			leg.setTextureOffset(0, 18).addBox(x - 1, 0, -1, 2, 8, 2, grow);
		}
		clear(model, 7).setTextureOffset(9, 18).addBox(x - 1, 0, -1, 2, 8, 2, grow);
	}

	private static ModelRenderer clear(ModelWolf model, int part) {
		ModelRenderer renderer = (ModelRenderer) model.boxList.get(part);
		renderer.cubeList.clear();
		return renderer;
	}
}
