package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.entities.EntityCod;
import net.minecraft.util.MathHelper;

public class ModelCod extends AnimatedModel<EntityCod> {

	private static final float FIN_ANGLE = (float) Math.PI / 4F;

	public ModelCod() {
		super(32, 32);
		root.child("body", 0, 22, 0).box(0, 0, -1, -2, 0, 2, 4, 7);
		root.child("head", 0, 22, 0).box(11, 0, -1, -2, -3, 2, 4, 3);
		root.child("nose", 0, 22, -3).box(0, 0, -1, -2, -1, 2, 3, 1);
		root.child("right_fin", -1, 23, 0, 0, 0, -FIN_ANGLE).box(22, 1, -2, 0, -1, 2, 0, 2);
		root.child("left_fin", 1, 23, 0, 0, 0, FIN_ANGLE).box(22, 4, 0, 0, -1, 2, 0, 2);
		root.child("tail_fin", 0, 22, 7).box(22, 3, 0, -2, 0, 0, 4, 4);
		root.child("top_fin", 0, 20, 0).box(20, -6, 0, -1, -1, 0, 1, 6);
	}

	@Override
	protected void animate(EntityCod cod, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		root.get("tail_fin").rotateAngleY = (cod.isInWater() ? -0.45F : -0.675F) * MathHelper.sin(0.6F * age);
	}
}
