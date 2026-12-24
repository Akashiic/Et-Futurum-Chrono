package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import net.minecraft.util.MathHelper;

/**
 * The villager of newer versions, whose hat has a brim.
 */
public class ModelWanderingTrader extends AnimatedModel<EntityWanderingTrader> {

	private static final float HALF_PI = (float) Math.PI / 2;

	public final AnimatedPart head, arms;
	private final AnimatedPart leftLeg, rightLeg;

	public ModelWanderingTrader() {
		super(64, 64);
		head = root.child("head", 0, 0, 0).box(0, 0, -4, -10, -4, 8, 10, 8);
		AnimatedPart hat = head.child("hat", 0, 0, 0).box(32, 0, -4, -10, -4, 8, 10, 8, 0.51F);
		hat.child("hat_rim", 0, 0, 0, -HALF_PI).box(30, 47, -8, -8, -6, 16, 16, 1);
		head.child("nose", 0, -2, 0).box(24, 0, -1, -1, -6, 2, 4, 2);
		root.child("body", 0, 0, 0).box(16, 20, -4, 0, -3, 8, 12, 6).box(0, 38, -4, 0, -3, 8, 20, 6, 0.5F);
		arms = root.child("arms", 0, 3, -1, -0.75F).box(44, 22, -8, -2, -2, 4, 8, 4).mirroredBox(44, 22, 4, -2, -2, 4, 8, 4, 0).box(40, 38, -4, 2, -2, 8, 4, 4);
		rightLeg = root.child("right_leg", -2, 12, 0).box(0, 22, -2, 0, -2, 4, 12, 4);
		leftLeg = root.child("left_leg", 2, 12, 0).mirroredBox(0, 22, -2, 0, -2, 4, 12, 4, 0);
	}

	@Override
	protected void animate(EntityWanderingTrader trader, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		rightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 0.7F * limbSwingAmount;
		leftLeg.rotateAngleX = -rightLeg.rotateAngleX;
	}
}
