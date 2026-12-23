package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.world.World;

/**
 * Dust that changes its color.
 */
public class DustTransitionFX extends EntityReddustFX {

	private final float[] fromColor;
	private final float[] toColor;

	public DustTransitionFX(World world, double x, double y, double z, double speedY, int fromColor, int toColor) {
		super(world, x, y, z, 1.0F, 1.0F, 1.0F, 1.0F);
		this.motionY += speedY;
		float brightness = rand.nextFloat() * 0.4F + 0.6F;
		this.fromColor = randomizeColor(fromColor, brightness);
		this.toColor = randomizeColor(toColor, brightness);
		updateColor();
	}

	private float[] randomizeColor(int color, float brightness) {
		float[] result = new float[3];
		for (int i = 0; i < 3; i++) {
			result[i] = (color >> 16 - i * 8 & 255) / 255.0F * brightness * (rand.nextFloat() * 0.2F + 0.8F);
		}
		return result;
	}

	private void updateColor() {
		float progress = particleAge / (particleMaxAge + 1.0F);
		particleRed = fromColor[0] + (toColor[0] - fromColor[0]) * progress;
		particleGreen = fromColor[1] + (toColor[1] - fromColor[1]) * progress;
		particleBlue = fromColor[2] + (toColor[2] - fromColor[2]) * progress;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		updateColor();
	}
}
