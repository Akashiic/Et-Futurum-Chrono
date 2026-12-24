package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityTadpole;
import net.minecraft.util.MathHelper;

public class ModelTadpole extends AnimatedModel<EntityTadpole> {

	public ModelTadpole() {
		super(16, 16);
		root.child("body", 0, 22, -3).box(0, 0, -1.5F, -1, 0, 3, 2, 3);
		root.child("tail", 0, 22, 0).box(0, 0, 0, -1, 0, 0, 2, 7);
	}

	@Override
	protected void animate(EntityTadpole tadpole, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		root.get("tail").rotateAngleY = (tadpole.isInWater() ? -0.25F : -0.375F) * MathHelper.sin(0.3F * age);
	}
}
