package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * A ball with wind that turns the other way around it.
 */
public class ModelWindCharge extends ModelBase {

	private static final float DEGREES_PER_TICK = 16;

	private final ModelRenderer wind;
	private final ModelRenderer ball;

	public ModelWindCharge() {
		textureWidth = 64;
		textureHeight = 32;
		wind = new ModelRenderer(this);
		wind.setTextureOffset(15, 20).addBox(-4, -1, -4, 8, 2, 8);
		wind.setTextureOffset(0, 9).addBox(-3, -2, -3, 6, 4, 6);
		ball = new ModelRenderer(this, 0, 0);
		ball.addBox(-2, -2, -2, 4, 4, 4);
	}

	public void render(float age) {
		wind.rotateAngleY = (float) Math.toRadians(age * DEGREES_PER_TICK);
		ball.rotateAngleY = -wind.rotateAngleY;
		wind.render(0.0625F);
		ball.render(0.0625F);
	}
}
