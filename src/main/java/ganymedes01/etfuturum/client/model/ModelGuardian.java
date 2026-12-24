package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityGuardian;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModelGuardian extends AnimatedModel<EntityGuardian> {

	private static final float PI = (float) Math.PI;
	private static final float CENTER = 16;
	/** Position and rotation of each spike, the rotations are in half turns. */
	private static final float[][] SPIKES = {
			{0, -8, 8, 1.75F, 0, 0}, {0, -8, -8, 0.25F, 0, 0}, {8, -8, 0, 0, 0, 0.25F}, {-8, -8, 0, 0, 0, 1.75F},
			{-8, 0, -8, 0.5F, 0.25F, 0}, {8, 0, -8, 0.5F, 1.75F, 0}, {8, 0, 8, 0.5F, 1.25F, 0}, {-8, 0, 8, 0.5F, 0.75F, 0},
			{0, 8, 8, 1.25F, 0, 0}, {0, 8, -8, 0.75F, 0, 0}, {8, 8, 0, 0, 0, 0.75F}, {-8, 8, 0, 0, 0, 1.25F}};

	private final AnimatedPart head;
	private final AnimatedPart eye;
	private final AnimatedPart[] spikes = new AnimatedPart[SPIKES.length];
	private final AnimatedPart[] tail = new AnimatedPart[3];

	public ModelGuardian() {
		super(64, 64);
		head = root.child("head", 0, 0, 0).box(0, 0, -6, 10, -8, 12, 12, 16).box(0, 28, -8, 10, -6, 2, 12, 12).mirroredBox(0, 28, 6, 10, -6, 2, 12, 12, 0)
				.box(16, 40, -6, 8, -6, 12, 2, 12).box(16, 40, -6, 22, -6, 12, 2, 12);
		for (int i = 0; i < SPIKES.length; i++) {
			float[] spike = SPIKES[i];
			spikes[i] = head.child("spike" + i, spike[0], CENTER + spike[1], spike[2], spike[3] * PI, spike[4] * PI, spike[5] * PI).box(0, 0, -1, -4.5F, -1, 2, 9, 2);
		}
		eye = head.child("eye", 0, 0, -8.25F).box(8, 0, -1, 15, 0, 2, 2, 1);
		tail[0] = head.child("tail0", 0, 0, 0).box(40, 0, -2, 14, 7, 4, 4, 8);
		tail[1] = tail[0].child("tail1", -1.5F, 0.5F, 14).box(0, 54, 0, 14, 0, 3, 3, 7);
		tail[2] = tail[1].child("tail2", 0.5F, 0.5F, 6).box(41, 32, 0, 14, 0, 2, 2, 6).box(25, 19, 1, 10.5F, 3, 1, 9, 9);
	}

	/**
	 * @param tailSwing   How far the tail is in its movement
	 * @param spikeLength How far the spikes are out, from 0 to 1
	 */
	public void pose(float age, float tailSwing, float spikeLength) {
		root.resetAll();
		for (int i = 0; i < spikes.length; i++) {
			float distance = 1 + MathHelper.cos(age * 1.5F + i) * 0.01F - (1 - spikeLength) * 0.55F;
			spikes[i].rotationPointX = SPIKES[i][0] * distance;
			spikes[i].rotationPointY = CENTER + SPIKES[i][1] * distance;
			spikes[i].rotationPointZ = SPIKES[i][2] * distance;
		}
		for (int i = 0; i < tail.length; i++) {
			tail[i].rotateAngleY = MathHelper.sin(tailSwing) * PI * 0.05F * (i + 1);
		}
	}

	@Override
	protected void animate(EntityGuardian guardian, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float partialTicks = age - guardian.ticksExisted;
		pose(age, guardian.getTail(partialTicks), guardian.getSpikes(partialTicks));
		head.rotateAngleY = headYaw * RADIANS;
		head.rotateAngleX = headPitch * RADIANS;
		EntityLivingBase target = guardian.hasBeam() ? guardian.getBeamTarget() : Minecraft.getMinecraft().renderViewEntity;
		if (target != null) {
			lookAt(guardian, target, partialTicks);
		}
	}

	/**
	 * Moves the pupil to where the target is.
	 */
	private void lookAt(EntityGuardian guardian, EntityLivingBase target, float partialTicks) {
		double y = target.posY + target.getEyeHeight() - guardian.posY - guardian.getEyeHeight();
		eye.rotationPointY = y > 0 ? 0 : 1;
		Vec3 look = guardian.getLook(partialTicks);
		double x = guardian.posX - target.posX;
		double z = guardian.posZ - target.posZ;
		double distance = Math.sqrt(x * x + z * z);
		if (distance > 1.0E-4D) {
			double side = (look.xCoord * z - look.zCoord * x) / distance;
			eye.rotationPointX = (float) (Math.sqrt(Math.abs(side)) * 2 * Math.signum(side));
		}
	}
}
