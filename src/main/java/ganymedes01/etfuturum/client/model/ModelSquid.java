package ganymedes01.etfuturum.client.model;

import net.minecraft.entity.Entity;

/**
 * For glow squids, and for the babies of both squids. The renderer has to give it the angle of the tentacles instead of the age.
 */
public class ModelSquid<T extends Entity> extends AnimatedModel<T> {

	private static final int TENTACLES = 8;

	public ModelSquid(boolean baby) {
		super(baby ? 32 : 64, 32);
		if (baby) {
			root.child("body", 0, 13, 0).box(0, 0, -4, -5, -4, 8, 10, 8);
		} else {
			root.child("body", 0, 8, 0).box(0, 0, -6, -8, -6, 12, 16, 12, 0.02F);
		}
		for (int i = 0; i < TENTACLES; i++) {
			double angle = i * Math.PI * 2 / TENTACLES;
			float yaw = (float) (Math.PI / 2 - angle);
			float x = (float) Math.cos(angle);
			float z = (float) Math.sin(angle);
			if (baby) {
				root.child("tentacle" + i, x * 3, 18.5F, z * 3, 0, yaw, 0).box(0, 18, -1, -0.5F, -1, 2, 6, 2);
			} else {
				root.child("tentacle" + i, x * 5, 15, z * 5, 0, yaw, 0).box(48, 0, -1, 0, -1, 2, 18, 2);
			}
		}
	}

	@Override
	protected void animate(T squid, float limbSwing, float limbSwingAmount, float tentacleAngle, float headYaw, float headPitch) {
		for (int i = 0; i < TENTACLES; i++) {
			root.get("tentacle" + i).rotateAngleX = tentacleAngle;
		}
	}
}
