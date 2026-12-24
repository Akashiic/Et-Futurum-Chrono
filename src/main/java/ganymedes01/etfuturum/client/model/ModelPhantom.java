package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityPhantom;
import net.minecraft.util.MathHelper;

public class ModelPhantom extends AnimatedModel<EntityPhantom> {

	private static final float FLAP_ANGLE = 16;
	private static final float TAIL_ANGLE = 5;

	public ModelPhantom() {
		super(64, 64);
		AnimatedPart body = root.child("body", 0, 0, 0, -0.1F).box(0, 8, -3, -2, -8, 5, 3, 9);
		AnimatedPart tailBase = body.child("tail_base", 0, -2, 1).box(3, 20, -2, 0, 0, 3, 2, 6);
		tailBase.child("tail_tip", 0, 0.5F, 6).box(4, 29, -1, 0, 0, 1, 1, 6);
		AnimatedPart leftWingBase = body.child("left_wing_base", 2, -2, -8).box(23, 12, 0, 0, 0, 6, 2, 9);
		leftWingBase.child("left_wing_tip", 6, 0, 0).box(16, 24, 0, 0, 0, 13, 1, 9);
		AnimatedPart rightWingBase = body.child("right_wing_base", -3, -2, -8).mirroredBox(23, 12, -6, 0, 0, 6, 2, 9, 0);
		rightWingBase.child("right_wing_tip", -6, 0, 0).mirroredBox(16, 24, -13, 0, 0, 13, 1, 9, 0);
		body.child("head", 0, 1, -7, 0.2F).box(0, 0, -4, -2, -5, 7, 3, 5);
	}

	@Override
	protected void animate(EntityPhantom phantom, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float flap = phantom.getFlapAngle(age);
		float wing = MathHelper.cos(flap) * FLAP_ANGLE * RADIANS;
		root.get("left_wing_base").rotateAngleZ = wing;
		root.get("left_wing_tip").rotateAngleZ = wing;
		root.get("right_wing_base").rotateAngleZ = -wing;
		root.get("right_wing_tip").rotateAngleZ = -wing;
		float tail = -(TAIL_ANGLE + MathHelper.cos(flap * 2) * TAIL_ANGLE) * RADIANS;
		root.get("tail_base").rotateAngleX = tail;
		root.get("tail_tip").rotateAngleX = tail;
	}
}
