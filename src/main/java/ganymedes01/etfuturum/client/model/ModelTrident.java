package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * Points upwards, that is, towards the negative side of the Y axis.
 */
public class ModelTrident extends ModelBase {

	private final ModelRenderer pole;

	public ModelTrident() {
		textureWidth = 32;
		textureHeight = 32;
		pole = new ModelRenderer(this);
		pole.setTextureOffset(0, 6).addBox(-0.5F, 2, -0.5F, 1, 25, 1);
		pole.setTextureOffset(4, 0).addBox(-1.5F, 0, -0.5F, 3, 2, 1);
		pole.setTextureOffset(4, 3).addBox(-2.5F, -3, -0.5F, 1, 4, 1);
		pole.setTextureOffset(0, 0).addBox(-0.5F, -4, -0.5F, 1, 4, 1);
		pole.mirror = true;
		pole.setTextureOffset(4, 3).addBox(1.5F, -3, -0.5F, 1, 4, 1);
	}

	public void render() {
		pole.render(0.0625F);
	}
}
