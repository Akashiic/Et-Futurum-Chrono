package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.core.utils.Utils;

public class ModelFoal extends ModelEquine {

	public ModelFoal() {
		body = root.child("body", 0, 12.5F, 0).box(0, 13, -4, -3.5F, -7, 8, 7, 14);
		tail = body.child("tail", 0, -1, 7, -0.7418F).box(24, 34, -1.5F, -1.5F, -1, 3, 3, 8);
		leftHindLeg = root.child("left_hind_leg", 2.4F, 16, 5.4F).box(12, 46, -1.5F, -1, -1.5F, 3, 9, 3);
		rightHindLeg = root.child("right_hind_leg", -2.4F, 16, 5.4F).box(0, 46, -1.5F, -1, -1.5F, 3, 9, 3);
		leftFrontLeg = root.child("left_front_leg", 2.4F, 16, -5.4F).box(12, 34, -1.5F, -1, -1.5F, 3, 9, 3);
		rightFrontLeg = root.child("right_front_leg", -2.4F, 16, -5.4F).box(0, 34, -1.5F, -1, -1.5F, 3, 9, 3);
		head = root.child("head", 0, 10, -6, 0.6109F).box(30, 0, -2, -6, -2, 4, 8, 4).box(0, 0, -3, -10, -7, 6, 4, 9);
		head.child("left_ear", 2, -10.3F, 1.65F, 0, 0, PI / 12).box(0, 4, -1, -2.5F, -0.8F, 2, 3, 1);
		head.child("right_ear", -2, -10.3F, 1.35F, 0, 0, -PI / 12).box(0, 0, -1, -2.5F, -0.5F, 2, 3, 1);
		rearingFrontRise = 4;
		rearingFrontShift = 0;
		tailAngle = -PI / 3;
		tailShift = 0.5F;
	}

	@Override
	protected void moveHead(float eating, float rearing) {
		head.rotationPointY += Utils.lerp(eating, -2 * rearing, 2);
		head.rotationPointZ = Utils.lerp(rearing, head.rotationPointZ, -4);
	}
}
