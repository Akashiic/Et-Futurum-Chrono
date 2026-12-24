package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityTropicalFish;
import net.minecraft.util.MathHelper;

public class ModelTropicalFish extends AnimatedModel<EntityTropicalFish> {

	private static final float FIN_ANGLE = (float) Math.PI / 4F;

	/**
	 * @param grow How much bigger the boxes are, for the pattern on top of the fish
	 */
	public ModelTropicalFish(boolean large, float grow) {
		super(32, 32);
		if (large) {
			root.child("body", 0, 19, 0).box(0, 20, -1, -3, -3, 2, 6, 6, grow);
			root.child("tail", 0, 19, 3).box(21, 16, 0, -3, 0, 0, 6, 5, grow);
			root.child("right_fin", -1, 20, 0, 0, FIN_ANGLE, 0).box(2, 16, -2, 0, 0, 2, 2, 0, grow);
			root.child("left_fin", 1, 20, 0, 0, -FIN_ANGLE, 0).box(2, 12, 0, 0, 0, 2, 2, 0, grow);
			root.child("top_fin", 0, 16, -3).box(20, 11, 0, -4, 0, 0, 4, 6, grow);
			root.child("bottom_fin", 0, 22, -3).box(20, 21, 0, 0, 0, 0, 4, 6, grow);
		} else {
			root.child("body", 0, 22, 0).box(0, 0, -1, -1.5F, -3, 2, 3, 6, grow);
			root.child("tail", 0, 22, 3).box(22, -6, 0, -1.5F, 0, 0, 3, 6, grow);
			root.child("right_fin", -1, 22.5F, 0, 0, FIN_ANGLE, 0).box(2, 16, -2, -1, 0, 2, 2, 0, grow);
			root.child("left_fin", 1, 22.5F, 0, 0, -FIN_ANGLE, 0).box(2, 12, 0, -1, 0, 2, 2, 0, grow);
			root.child("top_fin", 0, 20.5F, -3).box(10, -5, 0, -3, 0, 0, 3, 6, grow);
		}
	}

	@Override
	protected void animate(EntityTropicalFish fish, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		root.get("tail").rotateAngleY = (fish.isInWater() ? -0.45F : -0.675F) * MathHelper.sin(0.6F * age);
	}
}
