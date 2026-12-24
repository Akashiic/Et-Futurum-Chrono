package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityPufferfish;
import net.minecraft.util.MathHelper;

public class ModelPufferfish extends AnimatedModel<EntityPufferfish> {

	private static final float FIN_ANGLE = (float) Math.PI / 4F;

	/**
	 * @param state How puffed up the fish is, it has a different model for each state
	 */
	public ModelPufferfish(int state) {
		super(32, 32);
		switch (state) {
			case EntityPufferfish.SMALL -> addSmallParts();
			case EntityPufferfish.HALF_PUFFED -> addMediumParts();
			default -> addLargeParts();
		}
	}

	private void addSmallParts() {
		root.child("body", 0, 23, 0).box(0, 27, -1.5F, -2, -1.5F, 3, 2, 3);
		root.child("right_eye", 0, 20, 0).box(24, 6, -1.5F, 0, -1.5F, 1, 1, 1);
		root.child("left_eye", 0, 20, 0).box(28, 6, 0.5F, 0, -1.5F, 1, 1, 1);
		root.child("back_fin", 0, 22, 1.5F).box(-3, 0, -1.5F, 0, 0, 3, 0, 3);
		root.child("right_fin", -1.5F, 22, -1.5F).box(25, 0, -1, 0, 0, 1, 0, 2);
		root.child("left_fin", 1.5F, 22, -1.5F).box(25, 0, 0, 0, 0, 1, 0, 2);
	}

	private void addMediumParts() {
		root.child("body", 0, 22, 0).box(12, 22, -2.5F, -5, -2.5F, 5, 5, 5);
		root.child("right_fin", -2.5F, 18, -1.5F).box(24, 0, -2, 0, 0, 2, 0, 2);
		root.child("left_fin", 2.5F, 18, -1.5F).box(24, 3, 0, 0, 0, 2, 0, 2);
		root.child("top_front_fin", 0, 17, -2.5F, FIN_ANGLE).box(19, 17, -2.5F, -1, 0, 5, 1, 0);
		root.child("top_back_fin", 0, 17, 2.5F, -FIN_ANGLE).box(11, 17, -2.5F, -1, 0, 5, 1, 0);
		root.child("right_front_fin", -2.5F, 22, -2.5F, 0, -FIN_ANGLE, 0).box(5, 17, -1, -5, 0, 1, 5, 0);
		root.child("right_back_fin", -2.5F, 22, 2.5F, 0, FIN_ANGLE, 0).box(9, 17, -1, -5, 0, 1, 5, 0);
		root.child("left_back_fin", 2.5F, 22, 2.5F, 0, -FIN_ANGLE, 0).box(1, 17, 0, -5, 0, 1, 5, 0);
		root.child("left_front_fin", 2.5F, 22, -2.5F, 0, FIN_ANGLE, 0).box(1, 17, 0, -5, 0, 1, 5, 0);
		root.child("bottom_back_fin", -2.5F, 22, 2.5F, FIN_ANGLE).box(18, 20, 0, 0, 0, 5, 1, 0);
		root.child("bottom_front_fin", 0, 22, -2.5F, -FIN_ANGLE).box(17, 19, -2.5F, 0, 0, 5, 1, 1);
	}

	private void addLargeParts() {
		root.child("body", 0, 22, 0).box(0, 0, -4, -8, -4, 8, 8, 8);
		root.child("right_fin", -4, 15, -2).box(24, 0, -2, 0, -1, 2, 1, 2);
		root.child("left_fin", 4, 15, -2).box(24, 3, 0, 0, -1, 2, 1, 2);
		root.child("top_front_fin", 0, 14, -4, FIN_ANGLE).box(15, 17, -4, -1, 0, 8, 1, 0);
		root.child("top_middle_fin", 0, 14, 0).box(14, 16, -4, -1, 0, 8, 1, 1);
		root.child("top_back_fin", 0, 14, 4, -FIN_ANGLE).box(23, 18, -4, -1, 0, 8, 1, 0);
		root.child("right_front_fin", -4, 22, -4, 0, -FIN_ANGLE, 0).box(5, 17, -1, -8, 0, 1, 8, 0);
		root.child("left_front_fin", 4, 22, -4, 0, FIN_ANGLE, 0).box(1, 17, 0, -8, 0, 1, 8, 0);
		root.child("bottom_front_fin", 0, 22, -4, -FIN_ANGLE).box(15, 20, -4, 0, 0, 8, 1, 0);
		root.child("bottom_middle_fin", 0, 22, 0).box(15, 20, -4, 0, 0, 8, 1, 0);
		root.child("bottom_back_fin", 0, 22, 4, FIN_ANGLE).box(15, 20, -4, 0, 0, 8, 1, 0);
		root.child("right_back_fin", -4, 22, 4, 0, FIN_ANGLE, 0).box(9, 17, -1, -8, 0, 1, 8, 0);
		root.child("left_back_fin", 4, 22, 4, 0, -FIN_ANGLE, 0).box(9, 17, 0, -8, 0, 1, 8, 0);
	}

	@Override
	protected void animate(EntityPufferfish fish, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float angle = 0.2F - 0.4F * MathHelper.sin(age * 0.2F);
		root.get("right_fin").rotateAngleZ = -angle;
		root.get("left_fin").rotateAngleZ = angle;
	}
}
