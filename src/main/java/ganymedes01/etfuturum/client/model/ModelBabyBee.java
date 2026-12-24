package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityBee;
import net.minecraft.util.MathHelper;

public class ModelBabyBee extends AnimatedModel<EntityBee> {

	private static final float PI = (float) Math.PI;
	private static final float ROLLED_ANGLE = 3.0916F;

	private final AnimatedPart bee;
	private final AnimatedPart stinger;
	private final AnimatedPart rightWing, leftWing;
	private final AnimatedPart frontLegs, middleLegs, backLegs;

	public ModelBabyBee() {
		super(32, 32);
		bee = root.child("bee", 0, 19.6667F, -1.8567F).box(6, 12, 1, -1.6667F, -2.1633F, 1, 2, 2).box(0, 12, -2, -1.6667F, -2.1933F, 1, 2, 2);
		stinger = bee.child("body", 0, 1.3333F, 2.3567F).box(0, 0, -2, -2, -2.5F, 4, 4, 5).child("stinger", 0, 0.5F, 2.5F).box(13, 2, 0, -0.5F, 0, 0, 1, 1);
		rightWing = bee.child("right_wing", -1, -0.6667F, 0.8567F, 0.2182F, 0.3491F, 0).box(3, 9, -3, 0, 0, 3, 0, 3);
		leftWing = bee.child("left_wing", 1, -0.6667F, 0.8567F, 0.2182F, -0.3491F, 0).mirroredBox(-3, 9, 0, 0, 0, 3, 0, 3, 0);
		frontLegs = bee.child("front_legs", 0, 3.3333F, 1.8567F).box(13, 0, -1.5F, 0, 0, 3, 1, 0);
		middleLegs = bee.child("middle_legs", 0, 3.3333F, 2.8567F).box(13, 1, -1.5F, 0, 0, 3, 1, 0);
		backLegs = bee.child("back_legs", 0, 3.3333F, 3.8567F).box(13, 2, -1.5F, 0, 0, 3, 1, 0);
	}

	@Override
	protected void animate(EntityBee entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		stinger.showModel = !entity.hasStung();
		boolean isFlying = !entity.onGround || entity.motionX * entity.motionX + entity.motionY * entity.motionY + entity.motionZ * entity.motionZ >= 0.05D;
		if (isFlying) {
			rightWing.rotateAngleY = leftWing.rotateAngleY = 0;
			rightWing.rotateAngleZ = MathHelper.cos(age * 2.1F) * PI * 0.15F;
			leftWing.rotateAngleZ = -rightWing.rotateAngleZ;
			frontLegs.rotateAngleX = middleLegs.rotateAngleX = backLegs.rotateAngleX = PI / 4;
			if (!entity.isAngry()) {
				float bob = MathHelper.cos(age * 0.18F);
				bee.rotateAngleX = 0.1F + bob * PI * 0.025F;
				bee.rotationPointY -= bob * 0.9F;
				frontLegs.rotateAngleX = PI / 8 - bob * PI * 0.1F;
				backLegs.rotateAngleX = PI / 4 - bob * PI * 0.05F;
			}
		}
		float rolled = entity.getBodyPitch(age - entity.ticksExisted);
		if (rolled > 0) {
			bee.rotateAngleX = ModelBee.func_228283_a_/*rotLerp*/(bee.rotateAngleX, ROLLED_ANGLE, rolled);
		}
	}
}
