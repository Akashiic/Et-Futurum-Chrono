package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelWither;

/**
 * The boxes of the wither, each a bit bigger, instead of the whole wither at a bigger scale.
 */
public class ModelWitherAura extends ModelWither {

	private static final float SIZE = 0.5F;

	public ModelWitherAura() {
		clear(0).setTextureOffset(0, 16).addBox(-10, 3.9F, -0.5F, 20, 3, 3, SIZE);
		ModelRenderer ribcage = clear(1);
		ribcage.setTextureOffset(0, 22).addBox(0, 0, 0, 3, 10, 3, SIZE);
		for (int i = 0; i < 3; i++) {
			ribcage.setTextureOffset(24, 22).addBox(-4, 1.5F + 2.5F * i, 0.5F, 11, 2, 2, SIZE);
		}
		clear(2).setTextureOffset(12, 22).addBox(0, 0, 0, 3, 6, 3, SIZE);
		clear(3).setTextureOffset(0, 0).addBox(-4, -4, -4, 8, 8, 8, SIZE);
		clear(4).setTextureOffset(32, 0).addBox(-4, -4, -4, 6, 6, 6, SIZE);
		clear(5).setTextureOffset(32, 0).addBox(-4, -4, -4, 6, 6, 6, SIZE);
	}

	private ModelRenderer clear(int part) {
		ModelRenderer renderer = (ModelRenderer) boxList.get(part);
		renderer.cubeList.clear();
		return renderer;
	}
}
