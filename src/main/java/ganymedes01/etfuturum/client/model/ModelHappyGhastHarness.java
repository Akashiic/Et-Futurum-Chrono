package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityHappyGhast;

public class ModelHappyGhastHarness extends AnimatedModel<EntityHappyGhast> {

	public ModelHappyGhastHarness() {
		super(64, 64);
		root.child("harness", 0, 24, 0).box(0, 0, -8, -16, -8, 16, 16, 16);
		root.child("goggles", 0, 14, -5.5F).box(0, 32, -8, -2.5F, -2.5F, 16, 5, 5, 0.15F);
	}

	@Override
	protected void animate(EntityHappyGhast ghast, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (!ghast.isRidden()) {
			AnimatedPart goggles = root.get("goggles");
			goggles.rotateAngleX = -45 * RADIANS;
			goggles.rotationPointY = 9;
		}
	}
}
