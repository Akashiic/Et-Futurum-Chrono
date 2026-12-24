package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/**
 * The arms of anyone with a crossbow. Leaves the angle around the Z axis alone.
 */
public final class CrossbowPose {

	private static final float HALF_PI = (float) Math.PI / 2;
	private static final float DRAW_START = -0.97079635F;

	private CrossbowPose() {
	}

	public static void hold(ModelRenderer head, ModelRenderer rightArm, ModelRenderer leftArm) {
		rightArm.rotateAngleX = -HALF_PI + 0.1F + head.rotateAngleX;
		rightArm.rotateAngleY = -0.3F + head.rotateAngleY;
		leftArm.rotateAngleX = -1.5F + head.rotateAngleX;
		leftArm.rotateAngleY = 0.6F + head.rotateAngleY;
	}

	/**
	 * @param charge how far it is drawn, 0 to 1
	 */
	public static void charge(ModelRenderer rightArm, ModelRenderer leftArm, float charge) {
		charge = MathHelper.clamp_float(charge, 0, 1);
		rightArm.rotateAngleX = DRAW_START;
		rightArm.rotateAngleY = -0.8F;
		leftArm.rotateAngleX = DRAW_START + (-HALF_PI - DRAW_START) * charge;
		leftArm.rotateAngleY = 0.4F + 0.45F * charge;
	}
}
