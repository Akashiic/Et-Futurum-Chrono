package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityDolphin;
import net.minecraft.util.MathHelper;

public class ModelDolphin extends AnimatedModel<EntityDolphin> {

	private static final float FIN_PITCH = (float) Math.PI / 3;
	private static final float FIN_ROLL = (float) Math.PI * 2 / 3;
	private static final double MIN_SPEED = 3.0E-4D;

	private ModelDolphin() {
		super(64, 64);
	}

	public static ModelDolphin createAdult() {
		ModelDolphin model = new ModelDolphin();
		AnimatedPart body = model.root.child("body", 0, 22, -5).box(22, 0, -4, -7, 0, 8, 7, 13);
		body.child("back_fin", 0, 0, 0, FIN_PITCH).box(51, 0, -0.5F, 0, 8, 1, 4, 5);
		body.child("left_fin", 2, -2, 4, FIN_PITCH, 0, FIN_ROLL).mirroredBox(48, 20, -0.5F, -4, 0, 1, 4, 7, 0);
		body.child("right_fin", -2, -2, 4, FIN_PITCH, 0, -FIN_ROLL).box(48, 20, -0.5F, -4, 0, 1, 4, 7);
		body.child("tail", 0, -2.5F, 11, -0.1047F).box(0, 19, -2, -2.5F, 0, 4, 5, 11).child("tail_fin", 0, 0, 9).box(19, 20, -5, -0.5F, 0, 10, 1, 6);
		body.child("head", 0, -4, -3).box(0, 0, -4, -3, -3, 8, 7, 6).child("nose", 0, 0, 0).box(0, 13, -1, 2, -7, 2, 2, 4);
		return model;
	}

	public static ModelDolphin createBaby() {
		ModelDolphin model = new ModelDolphin();
		AnimatedPart body = model.root.child("body", 0, 21.5F, 0).box(20, 0, -3, -2.5F, -4, 6, 5, 8);
		body.child("head", 0, 1, -4).box(0, 0, -3, -3.5F, -4, 6, 5, 4).child("nose", 0, 0.5F, -4).box(0, 9, -1, -1, -2, 2, 2, 2);
		body.child("left_fin", 1.8F, 0.85F, -2.6F, 0.8727F, 0, 1.7017F).box(34, 18, -0.5F, -1.5F, -0.5F, 1, 3, 6);
		body.child("right_fin", -1.8F, 0.85F, -2.6F, 0.8727F, 0, -1.7017F).mirroredBox(48, 18, -0.5F, -1.5F, -0.5F, 1, 3, 6, 0);
		body.child("tail", 0, 1, 4).box(0, 13, -2, -1.5F, 0, 4, 3, 7).child("tail_fin", 0, 0, 6).box(22, 13, -4, -0.5F, -1, 8, 1, 4);
		body.child("back_fin", 0, -1, -2.7F, 0.8727F).box(42, 0, -0.5F, -1, 1, 1, 3, 4);
		return model;
	}

	@Override
	protected void animate(EntityDolphin dolphin, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		AnimatedPart body = root.get("body");
		body.rotateAngleX = headPitch * RADIANS;
		body.rotateAngleY = headYaw * RADIANS;
		double x = dolphin.posX - dolphin.prevPosX;
		double z = dolphin.posZ - dolphin.prevPosZ;
		if (x * x + z * z > MIN_SPEED * MIN_SPEED) {
			float swing = MathHelper.cos(age * 0.3F);
			body.rotateAngleX -= 0.05F + 0.05F * swing;
			root.get("tail").rotateAngleX = -0.1F * swing;
			root.get("tail_fin").rotateAngleX = -0.2F * swing;
		}
	}
}
