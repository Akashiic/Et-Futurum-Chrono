package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.util.MathHelper;

/**
 * The baby wolf of newer versions.
 */
public class WolfPupModel extends AnimatedModel<EntityWolf> {

	private static final float SITTING_HIND_LEGS = (float) Math.PI * 3 / 2;
	private static final float SITTING_FRONT_LEGS = 5.811947F;

	private final AnimatedPart head;
	private final AnimatedPart body;
	private final AnimatedPart rightHindLeg, leftHindLeg, rightFrontLeg, leftFrontLeg;
	private final AnimatedPart tail;
	private float partialTicks;

	public WolfPupModel() {
		super(32, 32);
		head = root.child("head", 0, 18.25F, -4).box(0, 12, -2.99F, -3.25F, -3, 6, 5, 5, 0.025F).box(17, 12, -1.5F, -0.24F, -5, 3, 2, 2);
		head.child("right_ear", -2, -4.25F, -0.5F).box(0, 5, -1, -1, -0.5F, 2, 2, 1);
		head.child("left_ear", 2, -4.25F, -0.5F).box(20, 5, -1, -1, -0.5F, 2, 2, 1);
		body = root.child("body", 0, 19, 0).box(0, 0, -3, -2, -4, 6, 4, 8);
		rightHindLeg = root.child("right_hind_leg", -1.5F, 21, 3).box(0, 22, -1, 0, -1, 2, 3, 2);
		leftHindLeg = root.child("left_hind_leg", 1.5F, 21, 3).box(8, 22, -1, 0, -1, 2, 3, 2);
		rightFrontLeg = root.child("right_front_leg", -1.5F, 21, -3).box(0, 0, -1, 0, -1, 2, 3, 2);
		leftFrontLeg = root.child("left_front_leg", 1.5F, 21, -3).box(20, 0, -1, 0, -1, 2, 3, 2);
		tail = root.child("tail", 0, 19, 3);
		tail.child("tail_fur", 0, -0.6F, 0.2F, -3.1F).box(22, 16, -1, -5.7F, -1, 2, 6, 2);
	}

	@Override
	public void setLivingAnimations(EntityLivingBase wolf, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	/**
	 * @param tailAngle What the renderer of wolves gives instead of the age
	 */
	@Override
	protected void animate(EntityWolf wolf, float limbSwing, float limbSwingAmount, float tailAngle, float headYaw, float headPitch) {
		float step = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		if (wolf.isSitting()) {
			body.rotationPointY += 2;
			body.rotationPointZ--;
			body.rotateAngleX = (float) Math.PI / 4 - 1;
			tail.rotationPointY += 4.5F;
			tail.rotationPointZ--;
			for (AnimatedPart leg : new AnimatedPart[]{rightHindLeg, leftHindLeg}) {
				leg.rotationPointY += 3.35F;
				leg.rotationPointZ -= 2.5F;
				leg.rotateAngleX = SITTING_HIND_LEGS;
			}
			for (AnimatedPart leg : new AnimatedPart[]{rightFrontLeg, leftFrontLeg}) {
				leg.rotationPointY += 0.5F;
				leg.rotateAngleX = SITTING_FRONT_LEGS;
			}
		} else {
			rightHindLeg.rotateAngleX = leftFrontLeg.rotateAngleX = step;
			leftHindLeg.rotateAngleX = rightFrontLeg.rotateAngleX = -step;
		}
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		head.rotateAngleZ = wolf.getInterestedAngle(partialTicks) + wolf.getShakeAngle(partialTicks, 0);
		body.rotateAngleZ = wolf.getShakeAngle(partialTicks, -0.16F);
		tail.rotateAngleX = tailAngle;
		tail.rotateAngleY = wolf.isAngry() ? 0 : step;
		tail.rotateAngleZ = wolf.getShakeAngle(partialTicks, -0.2F);
	}
}
