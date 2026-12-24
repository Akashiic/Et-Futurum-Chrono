package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityLlama;
import net.minecraft.util.MathHelper;

/**
 * Llamas, and what they wear, which is bigger.
 */
public class ModelLlama extends AnimatedModel<EntityLlama> {

	private static final float DECOR_SIZE = 0.5F;
	private static final float BABY_DECOR_SIZE = 0.2F;
	private static final float HALF_PI = (float) Math.PI / 2;

	private final AnimatedPart head, leftHindLeg, rightHindLeg, leftFrontLeg, rightFrontLeg;
	private final AnimatedPart leftChest, rightChest;

	public ModelLlama(boolean isBaby, boolean isDecor) {
		super(isBaby ? 64 : 128, 64);
		if (isBaby) {
			addBabyParts(isDecor ? BABY_DECOR_SIZE : 0);
		} else {
			addAdultParts(isDecor ? DECOR_SIZE : 0);
		}
		head = root.get("head");
		leftHindLeg = root.get("left_hind_leg");
		rightHindLeg = root.get("right_hind_leg");
		leftFrontLeg = root.get("left_front_leg");
		rightFrontLeg = root.get("right_front_leg");
		leftChest = root.get("left_chest");
		rightChest = root.get("right_chest");
	}

	private void addAdultParts(float grow) {
		root.child("head", 0, 7, -6).box(0, 0, -2, -14, -10, 4, 4, 9, grow).box(0, 14, -4, -16, -6, 8, 18, 6, grow).box(17, 0, -4, -19, -4, 3, 3, 2, grow)
				.box(17, 0, 1, -19, -4, 3, 3, 2, grow);
		root.child("body", 0, 5, 2, HALF_PI).box(29, 0, -6, -10, -7, 12, 18, 10, grow);
		addChests(3, grow);
		root.child("right_hind_leg", -3.5F, 10, 6).box(29, 29, -2, 0, -2, 4, 14, 4, grow);
		root.child("left_hind_leg", 3.5F, 10, 6).box(29, 29, -2, 0, -2, 4, 14, 4, grow);
		root.child("right_front_leg", -3.5F, 10, -5).box(29, 29, -2, 0, -2, 4, 14, 4, grow);
		root.child("left_front_leg", 3.5F, 10, -5).box(29, 29, -2, 0, -2, 4, 14, 4, grow);
	}

	private void addBabyParts(float grow) {
		root.child("head", 0, 12, -4).box(0, 0, -3, -9, -4, 6, 11, 4, grow).box(0, 15, -1.5F, -7, -7, 3, 3, 3, grow).box(20, 4, 0.5F, -11, -3, 2, 2, 2, grow)
				.box(20, 0, -2.5F, -11, -3, 2, 2, 2, grow);
		root.child("body", 0, 14, 2.5F).box(0, 15, -4, -3, -8.5F, 8, 6, 13, grow);
		addChests(4, grow);
		root.child("right_hind_leg", -2.5F, 16.5F, 4.5F).box(0, 45, -1.4F, -0.5F, -1.5F, 3, 8, 3, grow);
		root.child("left_hind_leg", 2.5F, 16.5F, 4.5F).box(12, 45, -1.6F, -0.5F, -1.5F, 3, 8, 3, grow);
		root.child("right_front_leg", -2.5F, 16.5F, -3.5F).box(0, 34, -1.4F, -0.5F, -1.5F, 3, 8, 3, grow);
		root.child("left_front_leg", 2.5F, 16.5F, -3.5F).box(12, 34, -1.6F, -0.5F, -1.5F, 3, 8, 3, grow);
	}

	private void addChests(float y, float grow) {
		root.child("right_chest", -8.5F, y, 3, 0, HALF_PI, 0).box(45, 28, -3, 0, 0, 8, 8, 3, grow);
		root.child("left_chest", 5.5F, y, 3, 0, HALF_PI, 0).box(45, 41, -3, 0, 0, 8, 8, 3, grow);
	}

	@Override
	protected void animate(EntityLlama llama, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		head.rotateAngleX = headPitch * RADIANS;
		head.rotateAngleY = headYaw * RADIANS;
		float swing = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
		rightHindLeg.rotateAngleX = swing;
		leftFrontLeg.rotateAngleX = swing;
		leftHindLeg.rotateAngleX = -swing;
		rightFrontLeg.rotateAngleX = -swing;
		boolean hasChest = llama.hasChest() && !llama.isChild();
		leftChest.showModel = hasChest;
		rightChest.showModel = hasChest;
	}
}
