package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityHappyGhast;
import net.minecraft.util.MathHelper;

public class ModelHappyGhast extends AnimatedModel<EntityHappyGhast> {

	private static final float HARNESSED_SCALE = 0.9375F;
	private static final float[][] TENTACLES = {{-3.75F, -5, 5}, {1.25F, -5, 7}, {6.25F, -5, 4}, {-6.25F, 0, 5}, {-1.25F, 0, 5}, {3.75F, 0, 7}, {-3.75F, 5, 8}, {1.25F, 5, 8}, {6.25F, 5, 5}};

	public ModelHappyGhast(boolean baby) {
		this(baby, 0);
	}

	/**
	 * @param grow How much bigger the boxes are on each side
	 */
	public ModelHappyGhast(boolean baby, float grow) {
		super(64, 64);
		AnimatedPart body = root.child("body", 0, 16, 0).box(0, 0, -8, -8, -8, 16, 16, 16, grow);
		if (baby) {
			body.child("inner_body", 0, 8, 0).box(0, 32, -8, -16, -8, 16, 16, 16, grow - 0.5F);
		}
		for (int i = 0; i < TENTACLES.length; i++) {
			body.child("tentacle" + i, TENTACLES[i][0], 7, TENTACLES[i][1]).box(0, 0, -1, 0, -1, 2, (int) TENTACLES[i][2], 2, grow);
		}
	}

	@Override
	protected void animate(EntityHappyGhast ghast, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		if (ghast.hasHarness()) {
			AnimatedPart body = root.get("body");
			body.scaleX = body.scaleY = body.scaleZ = HARNESSED_SCALE;
		}
		for (int i = 0; i < TENTACLES.length; i++) {
			root.get("tentacle" + i).rotateAngleX = 0.2F * MathHelper.sin(age * 0.3F + i) + 0.4F;
		}
	}
}
