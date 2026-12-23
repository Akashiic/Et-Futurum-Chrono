package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * Plays all of its textures once over its lifetime and always glows.
 */
public class AnimatedFX extends EtFuturumFXParticle {

	public AnimatedFX(World world, double x, double y, double z, double mX, double mY, double mZ, int maxAge, float scale, String texture, int textures) {
		super(world, x, y, z, mX, mY, mZ, maxAge, scale, 0xFFFFFFFF, texture, textures);
		this.motionX = mX;
		this.motionY = mY;
		this.motionZ = mZ;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		currentTexture = Math.min(particleAge * textures / particleMaxAge, textures - 1);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 0xF000F0;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return 1.0F;
	}
}
