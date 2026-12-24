package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityAllay;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class ModelAllay extends AnimatedModel<EntityAllay> {

	private static final float PI = (float) Math.PI;
	private static final float ITEM_SCALE = 0.7F;

	private float partialTicks;

	public ModelAllay() {
		super(32, 32);
		AnimatedPart all = root.child("root", 0, 23.5F, 0);
		all.child("head", 0, -3.99F, 0).box(0, 0, -2.5F, -5, -2.5F, 5, 5, 5);
		AnimatedPart body = all.child("body", 0, -4, 0).box(0, 10, -1.5F, 0, -1, 3, 4, 2).box(0, 16, -1.5F, 0, -1, 3, 5, 2, -0.2F);
		body.child("right_arm", -1.75F, 0.5F, 0).box(23, 0, -0.75F, -0.5F, -1, 1, 4, 2, -0.01F);
		body.child("left_arm", 1.75F, 0.5F, 0).box(23, 6, -0.25F, -0.5F, -1, 1, 4, 2, -0.01F);
		body.child("right_wing", -0.5F, 0, 0.6F).box(16, 14, 0, 1, 0, 0, 5, 8);
		body.child("left_wing", 0.5F, 0, 0.6F).box(16, 14, 0, 1, 0, 0, 5, 8);
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	protected void animate(EntityAllay allay, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float flying = Math.min(limbSwingAmount / 0.3F, 1);
		float hovering = 1 - flying;
		float holding = allay.getHoldProgress(partialTicks);
		float bob = age * 9 * RADIANS;

		AnimatedPart all = root.get("root");
		AnimatedPart head = root.get("head");
		if (allay.isDancing()) {
			float dance = MathHelper.cos(age * 8 * RADIANS + limbSwingAmount);
			float spin = allay.getSpinProgress(partialTicks);
			if (allay.isSpinning()) {
				all.rotateAngleY = 4 * PI * spin;
			}
			all.rotateAngleZ = dance * 16 * RADIANS * (1 - spin);
			head.rotateAngleY = dance * 30 * RADIANS * (1 - spin);
			head.rotateAngleZ = dance * 14 * RADIANS * (1 - spin);
		} else {
			head.rotateAngleX = headPitch * RADIANS;
			head.rotateAngleY = headYaw * RADIANS;
		}
		all.rotationPointY += MathHelper.cos(bob) * 0.25F * hovering;
		root.get("body").rotateAngleX = flying * PI / 4;

		float flap = MathHelper.cos(age * 20 * RADIANS + limbSwing) * PI * 0.15F + limbSwingAmount;
		AnimatedPart rightWing = root.get("right_wing");
		AnimatedPart leftWing = root.get("left_wing");
		rightWing.rotateAngleX = leftWing.rotateAngleX = 25 * RADIANS * hovering;
		rightWing.rotateAngleY = flap - PI / 4;
		leftWing.rotateAngleY = PI / 4 - flap;

		AnimatedPart rightArm = root.get("right_arm");
		AnimatedPart leftArm = root.get("left_arm");
		rightArm.rotateAngleX = leftArm.rotateAngleX = holding * (-60 - 5 * flying) * RADIANS;
		rightArm.rotateAngleY = 16 * RADIANS * holding;
		leftArm.rotateAngleY = -rightArm.rotateAngleY;
		rightArm.rotateAngleZ = 25 * RADIANS - MathHelper.cos(bob + PI * 1.5F) * PI * 0.075F * hovering * (1 - holding);
		leftArm.rotateAngleZ = -rightArm.rotateAngleZ;
	}

	/**
	 * Moves what is drawn next between the hands.
	 */
	public void moveToHands(float scale) {
		root.get("root").postRender(scale);
		root.get("body").postRender(scale);
		GL11.glTranslatef(0, scale, 3 * scale);
		GL11.glRotatef(root.get("right_arm").rotateAngleX / RADIANS, 1, 0, 0);
		GL11.glScalef(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
		GL11.glTranslatef(scale, 0, 0);
	}
}
