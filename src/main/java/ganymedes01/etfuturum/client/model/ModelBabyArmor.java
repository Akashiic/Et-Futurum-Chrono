package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

/**
 * One piece of the armor of babies, which has a shape and a texture of its own in newer versions.
 */
public class ModelBabyArmor extends ModelBase {

	/** The pieces, in the order that they are rendered in. */
	private static final int HELMET = 0, CHESTPLATE = 1, LEGGINGS = 2;

	/** Of a model that is not used for drawing, but has the pose of the armor. */
	private final ModelBiped pose;
	private final AnimatedPart root = new AnimatedPart(this);
	private AnimatedPart head;
	private AnimatedPart rightArm;
	private AnimatedPart leftArm;
	private AnimatedPart body;
	private AnimatedPart rightLeg;
	private AnimatedPart leftLeg;

	/**
	 * @param piece 0 to 3, from the helmet to the boots
	 * @param armX  How much farther the arms are from the body
	 * @param armY  How much lower the arms are
	 */
	public ModelBabyArmor(ModelBiped pose, int piece, float[] grow, float armX, float armY) {
		this.pose = pose;
		textureWidth = 64;
		textureHeight = 64;
		float[] lessGrow = {grow[0] - 0.1F, grow[1] - 0.1F, grow[2] - 0.1F};
		if (piece == HELMET) {
			head = root.child("head", 0, 15, 0);
			box(head, 0, 0, -4.5F, -7, -4.5F, 9, 8, 8, grow, false);
		} else if (piece == CHESTPLATE) {
			body = root.child("body", 0, 18, 0);
			box(body, 0, 17, -3, -3, -1.5F, 6, 5, 3, grow, false);
			rightArm = root.child("right_arm", -3.5F - armX, 15.5F + armY, 0);
			box(rightArm, 30, 25, -1, 0, -1.53F, 2, 5, 3, grow, false);
			leftArm = root.child("left_arm", 3.5F + armX, 15.5F + armY, 0);
			box(leftArm, 30, 17, -1, 0, -1.53F, 2, 5, 3, grow, false);
		} else {
			rightLeg = root.child("right_leg", -1.5F, 20, 0.5F);
			leftLeg = root.child("left_leg", 1.5F, 20, 0.5F);
			if (piece == LEGGINGS) {
				AnimatedPart waist = root.child("waist", 0, 19, 0);
				box(waist, 0, 36, -3, -1.2F, -1.49F, 5.9F, 2, 2.9F, lessGrow, false);
				box(rightLeg, 18, 17, -1, -0.2F, -2, 3, 4, 3, lessGrow, false);
				box(leftLeg, 18, 24, -2, -0.2F, -2, 3, 4, 3, lessGrow, false);
			} else {
				box(rightLeg, 0, 29, -1, 2.9F, -2, 3, 1, 3, grow, true);
				box(leftLeg, 0, 25, -2, 2.9F, -2, 3, 1, 3, grow, false);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private static void box(AnimatedPart part, int u, int v, float x, float y, float z, float width, float height, float depth, float[] grow, boolean isMirrored) {
		part.setTextureSize(64, 64);
		part.cubeList.add(new PreciseBox(part, u, v, x, y, z, width, height, depth, grow, isMirrored));
	}

	@Override
	public void setLivingAnimations(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks) {
		pose.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
		root.resetAll();
		pose.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
		copy(pose.bipedHead, head);
		copy(pose.bipedBody, body);
		copy(pose.bipedRightArm, rightArm);
		copy(pose.bipedLeftArm, leftArm);
		copy(pose.bipedRightLeg, rightLeg);
		copy(pose.bipedLeftLeg, leftLeg);
		root.render(scale);
	}

	private static void copy(ModelRenderer from, AnimatedPart to) {
		if (to == null) {
			return;
		}
		to.rotateAngleX = from.rotateAngleX;
		to.rotateAngleY = from.rotateAngleY;
		to.rotateAngleZ = from.rotateAngleZ;
		if (from instanceof AnimatedPart animated) {
			to.rotationPointX += animated.getMovedX();
			to.rotationPointY += animated.getMovedY();
			to.rotationPointZ += animated.getMovedZ();
		}
	}
}
