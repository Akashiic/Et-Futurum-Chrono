package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityAxolotl;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * Mixes the poses for swimming, crawling and so on by how much of each one there is at the moment.
 */
public class ModelAxolotl extends AnimatedModel<EntityAxolotl> {

	private static final float PI = (float) Math.PI;
	private static final float SWIMMING_LEG_PITCH = PI * 0.6F;
	private static final float GAP = 0.001F;

	private final AnimatedPart body, head, topGills, leftGills, rightGills, rightHindLeg, leftHindLeg, rightFrontLeg, leftFrontLeg, tail;
	private float partialTicks;

	public ModelAxolotl() {
		super(64, 64);
		body = root.child("body", 0, 19.5F, 5).box(0, 11, -4, -2, -9, 8, 4, 10).box(2, 17, 0, -3, -8, 0, 5, 9);
		head = body.child("head", 0, 0, -9).box(0, 1, -4, -3, -5, 8, 5, 5, GAP);
		topGills = head.child("top_gills", 0, -3, -1).box(3, 37, -4, -3, 0, 8, 3, 0, GAP);
		leftGills = head.child("left_gills", -4, 0, -1).box(0, 40, -3, -5, 0, 3, 7, 0, GAP);
		rightGills = head.child("right_gills", 4, 0, -1).box(11, 40, 0, -5, 0, 3, 7, 0, GAP);
		rightHindLeg = body.child("right_hind_leg", -3.5F, 1, -1).box(2, 13, -2, 0, 0, 3, 5, 0, GAP);
		leftHindLeg = body.child("left_hind_leg", 3.5F, 1, -1).box(2, 13, -1, 0, 0, 3, 5, 0, GAP);
		rightFrontLeg = body.child("right_front_leg", -3.5F, 1, -8).box(2, 13, -2, 0, 0, 3, 5, 0, GAP);
		leftFrontLeg = body.child("left_front_leg", 3.5F, 1, -8).box(2, 13, -1, 0, 0, 3, 5, 0, GAP);
		tail = body.child("tail", 0, 0, 1).box(2, 19, 0, -3, 0, 0, 5, 12);
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		this.partialTicks = partialTicks;
	}

	@Override
	protected void animate(EntityAxolotl axolotl, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float inWater = axolotl.inWaterPose.get(partialTicks);
		float onGround = axolotl.onGroundPose.get(partialTicks);
		float moving = axolotl.moving.get(partialTicks);
		body.rotateAngleY += headYaw * RADIANS;
		swim(age, headPitch * RADIANS, Math.min(moving, inWater));
		hover(age, Math.min(1 - moving, inWater));
		crawl(age, Math.min(moving, onGround));
		lie(age, Math.min(1 - moving, onGround));
		playDead(axolotl.playingDead.get(partialTicks));
		mirrorLegs(1 - Math.min(onGround, moving));
	}

	private static void rotate(AnimatedPart part, float x, float y, float z, float amount) {
		part.rotateAngleX += x * amount;
		part.rotateAngleY += y * amount;
		part.rotateAngleZ += z * amount;
	}

	private void rotateGills(float top, float sides, float amount) {
		topGills.rotateAngleX += top * amount;
		leftGills.rotateAngleY += sides * amount;
		rightGills.rotateAngleY -= sides * amount;
	}

	private void swim(float age, float pitch, float amount) {
		float time = age * 0.33F;
		float sin = MathHelper.sin(time);
		float cos = MathHelper.cos(time);
		float sway = 0.13F * sin;
		body.rotateAngleX += (pitch + sway) * amount;
		body.rotationPointY -= 0.45F * cos * amount;
		head.rotateAngleX -= sway * 1.8F * amount;
		rotateGills(-0.5F * sin - 0.8F, 0.3F * sin + 0.9F, amount);
		tail.rotateAngleY += 0.3F * MathHelper.cos(time * 0.9F) * amount;
		rotate(leftHindLeg, SWIMMING_LEG_PITCH, -0.4F * sin, PI / 2, amount);
		rotate(leftFrontLeg, SWIMMING_LEG_PITCH, -0.2F * cos - 0.1F, PI / 2, amount);
	}

	private void hover(float age, float amount) {
		float time = age * 0.075F;
		float cos = MathHelper.cos(time);
		float pitch = -0.15F + 0.075F * cos;
		body.rotateAngleX += pitch * amount;
		body.rotationPointY -= MathHelper.sin(time) * 0.15F * amount;
		head.rotateAngleX -= pitch * amount;
		rotateGills(0.2F * cos, -0.3F * cos - 0.19F, amount);
		tail.rotateAngleY += 0.5F * cos * amount;
		rotate(leftHindLeg, PI * 0.75F - cos * 0.11F, PI * 0.15F, PI * 0.55F, amount);
		rotate(leftFrontLeg, PI * 0.25F - cos * 0.2F, PI * 0.65F, 0, amount);
	}

	private void crawl(float age, float amount) {
		float time = age * 0.11F;
		float cos = MathHelper.cos(time);
		float hindYaw = (cos * cos - 2 * cos) / 5;
		float frontYaw = 0.7F * cos;
		float gills = 0.6F - 0.08F * (cos * cos + 2 * MathHelper.sin(time));
		head.rotateAngleY += 0.09F * cos * amount;
		tail.rotateAngleY += 0.09F * cos * amount;
		rotateGills(gills, -gills, amount);
		rotate(leftHindLeg, PI * 0.3F, 1.5F - hindYaw, -0.1F, amount);
		rotate(leftFrontLeg, PI * 0.35F, PI / 2 - frontYaw, 0, amount);
		rotate(rightHindLeg, PI * 0.3F, -1 - hindYaw, 0, amount);
		rotate(rightFrontLeg, PI * 0.35F, -PI / 2 - frontYaw, 0, amount);
	}

	private void lie(float age, float amount) {
		float sin = MathHelper.sin(age * 0.09F);
		float cos = MathHelper.cos(age * 0.09F);
		float movement = sin * sin - 2 * sin;
		float gills = 0.6F + 0.05F * (cos * cos - 3 * sin);
		rotate(head, -0.09F * movement, 0, -0.2F, amount);
		tail.rotateAngleY += (-0.1F + 0.1F * movement) * amount;
		rotateGills(gills, -gills, amount);
		rotate(leftHindLeg, 1.1F, 1, 0, amount);
		rotate(leftFrontLeg, 0.8F, 2.3F, -0.5F, amount);
	}

	private void playDead(float amount) {
		rotate(body, -0.15F, 0, 0.35F, amount);
		rotate(leftHindLeg, PI * 0.45F, PI * 0.35F, PI * 0.25F, amount);
		rotate(leftFrontLeg, PI * 0.25F, PI * 0.65F, 0, amount);
	}

	/**
	 * Only crawling moves the legs of both sides in different ways.
	 */
	private void mirrorLegs(float amount) {
		rotate(rightHindLeg, leftHindLeg.rotateAngleX, -leftHindLeg.rotateAngleY, -leftHindLeg.rotateAngleZ, amount);
		rotate(rightFrontLeg, leftFrontLeg.rotateAngleX, -leftFrontLeg.rotateAngleY, -leftFrontLeg.rotateAngleZ, amount);
	}
}
