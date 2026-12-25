package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelShield extends ModelBase {

	private final ModelRenderer shield;

	public ModelShield() {
		textureWidth = 64;
		textureHeight = 64;
		shield = new ModelRenderer(this);
		shield.setTextureOffset(0, 0).addBox(-6, -11, -2, 12, 22, 1);
		shield.setTextureOffset(26, 0).addBox(-1, -3, -1, 2, 6, 6);
	}

	public void render() {
		shield.render(0.0625F);
	}
}
