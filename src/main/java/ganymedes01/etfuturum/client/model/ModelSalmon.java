package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntitySalmon;
import net.minecraft.util.MathHelper;

public class ModelSalmon extends AnimatedModel<EntitySalmon> {

	private static final float FIN_ANGLE = (float) Math.PI / 4F;

	public ModelSalmon() {
		super(32, 32);
		AnimatedPart front = root.child("body_front", 0, 20, -7.2F).box(0, 0, -1.5F, -2.5F, 0, 3, 5, 8);
		front.child("top_front_fin", 0, -4.5F, 5).box(2, 1, 0, 0, 0, 0, 2, 3);
		AnimatedPart back = root.child("body_back", 0, 20, 0.8F).box(0, 13, -1.5F, -2.5F, 0, 3, 5, 8);
		back.child("back_fin", 0, 0, 8).box(20, 10, 0, -2.5F, 0, 0, 5, 6);
		back.child("top_back_fin", 0, -4.5F, -1).box(0, 2, 0, 0, 0, 0, 2, 4);
		root.child("head", 0, 20, -7.2F).box(22, 0, -1, -2, -3, 2, 4, 3);
		root.child("right_fin", -1.5F, 21.5F, -7.2F, 0, 0, -FIN_ANGLE).box(-4, 0, -2, 0, 0, 2, 0, 2);
		root.child("left_fin", 1.5F, 21.5F, -7.2F, 0, 0, FIN_ANGLE).box(0, 0, 0, 0, 0, 2, 0, 2);
	}

	@Override
	protected void animate(EntitySalmon salmon, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		root.get("body_back").rotateAngleY = salmon.isInWater() ? -0.25F * MathHelper.sin(0.6F * age) : -0.325F * MathHelper.sin(1.02F * age);
	}
}
