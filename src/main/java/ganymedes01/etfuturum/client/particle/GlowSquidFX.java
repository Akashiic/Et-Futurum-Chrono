package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * A dot that floats around glow squids. It is brightest right before it disappears.
 */
public class GlowSquidFX extends EtFuturumFXParticle {

	private static final int LIGHT_COLOR = 0xFF99FFCC;
	private static final int DARK_COLOR = 0xFF146666;
	private static final double FRICTION = 0.96D;

	public GlowSquidFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, (int) (8 / (particleRand.nextDouble() * 0.8D + 0.2D)), 0.75F + particleRand.nextFloat() * 0.75F,
				particleRand.nextBoolean() ? LIGHT_COLOR : DARK_COLOR, "textures/particle/glow.png", 1);
		motionX = (particleRand.nextDouble() - 0.5D) * 0.01D;
		motionY = 0.01D + particleRand.nextDouble() * 0.02D;
		motionZ = (particleRand.nextDouble() - 0.5D) * 0.01D;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		motionX *= FRICTION / 0.98D;
		motionY *= FRICTION / 0.98D;
		motionZ *= FRICTION / 0.98D;
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		int brightness = super.getBrightnessForRender(partialTicks);
		int glow = (int) (MathHelper.clamp_float((particleAge + partialTicks) / particleMaxAge, 0, 1) * 240);
		return brightness & 0xFFFF0000 | Math.min((brightness & 0xFFFF) + glow, 240);
	}
}
