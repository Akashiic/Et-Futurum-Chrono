package ganymedes01.etfuturum.client.model;

import ganymedes01.etfuturum.client.animation.AnimatedPart;
import ganymedes01.etfuturum.entities.EntityEvokerFangs;
import net.minecraft.util.MathHelper;

public class ModelEvokerFangs extends AnimatedModel<EntityEvokerFangs> {

	private static final float OPEN_ANGLE = 63 * RADIANS;

	public ModelEvokerFangs() {
		super(64, 32);
		AnimatedPart base = root.child("base", -5, 24, -5).box(0, 0, 0, 0, 0, 10, 12, 10);
		base.child("upper_jaw", 6.5F, 0, 1).box(40, 0, 0, 0, 0, 4, 14, 8);
		base.child("lower_jaw", 3.5F, 0, 9, 0, (float) Math.PI, 0).box(40, 0, 0, 0, 0, 4, 14, 8);
	}

	@Override
	protected void animate(EntityEvokerFangs fangs, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
		float progress = fangs.getBiteProgress(age - fangs.ticksExisted);
		float closed = Math.min(progress * 2, 1);
		float open = 1 - closed * closed * closed;
		root.get("upper_jaw").rotateAngleZ = (float) Math.PI - open * OPEN_ANGLE;
		root.get("lower_jaw").rotateAngleZ = (float) Math.PI + open * OPEN_ANGLE;
		root.get("base").rotationPointY -= (progress + MathHelper.sin(progress * 2.7F)) * 7.2F;
		float size = progress > 0.9F ? (1 - progress) / 0.1F : 1;
		root.rotationPointY = 24 - 20 * size;
		root.scaleX = root.scaleY = root.scaleZ = size;
	}
}
