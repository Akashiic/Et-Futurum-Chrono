package ganymedes01.etfuturum.client.model;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/**
 * The arms of monsters that hit with a weapon or with both hands.
 */
public final class WeaponPose {

	private static final float PI = (float) Math.PI;

	private WeaponPose() {
	}

	private static float getDrop(float swing) {
		return MathHelper.sin((1 - (1 - swing) * (1 - swing)) * PI) * 0.4F;
	}

	/**
	 * Holds the weapon in the right hand up and swings it down.
	 *
	 * @param swing how far the hit is, 0 to 1
	 */
	public static void swingDown(ModelRenderer rightArm, ModelRenderer leftArm, float swing, float age) {
		float hit = MathHelper.sin(swing * PI);
		float drop = getDrop(swing);
		rightArm.rotateAngleX = -1.8849558F + MathHelper.cos(age * 0.09F) * 0.15F + hit * 2.2F - drop;
		leftArm.rotateAngleX = MathHelper.cos(age * 0.19F) * 0.5F + hit * 1.2F - drop;
		rightArm.rotateAngleY = PI / 20;
		leftArm.rotateAngleY = -PI / 20;
		rightArm.rotateAngleZ = leftArm.rotateAngleZ = 0;
		bob(rightArm, leftArm, age);
	}

	/**
	 * Both arms point forward, like those of zombies.
	 *
	 * @param angle how far they are raised, 0 if they hang down
	 */
	public static void stretchOut(ModelRenderer rightArm, ModelRenderer leftArm, float angle, float swing) {
		float side = angle == 0 ? -1 : 1;
		float hit = MathHelper.sin(swing * PI) * side;
		rightArm.rotateAngleX = leftArm.rotateAngleX = angle + hit * 1.2F - getDrop(swing);
		leftArm.rotateAngleY = (0.1F - hit * 0.6F) * side;
		rightArm.rotateAngleY = -leftArm.rotateAngleY;
		rightArm.rotateAngleZ = leftArm.rotateAngleZ = 0;
	}

	/**
	 * The small movement that arms always make.
	 */
	public static void bob(ModelRenderer rightArm, ModelRenderer leftArm, float age) {
		float x = MathHelper.sin(age * 0.067F) * 0.05F;
		float z = MathHelper.cos(age * 0.09F) * 0.05F + 0.05F;
		rightArm.rotateAngleX += x;
		leftArm.rotateAngleX -= x;
		rightArm.rotateAngleZ += z;
		leftArm.rotateAngleZ -= z;
	}
}
