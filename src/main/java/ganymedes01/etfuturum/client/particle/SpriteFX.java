package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * A particle with a texture of its own that slows down, and can rise or shine.
 */
public class SpriteFX extends EtFuturumFXParticle {

	private static final double FRICTION = 0.96D;
	private static final double LIFT = 0.004D;

	private final boolean rises;
	private final boolean glows;

	private SpriteFX(World world, double x, double y, double z, double mX, double mY, double mZ, int maxAge, float scale, String texture, int textures, boolean rises, boolean glows) {
		super(world, x, y, z, 0, 0, 0, maxAge, scale, 0xFFFFFFFF, "textures/particles/" + texture + ".png", textures);
		motionX = mX;
		motionY = mY;
		motionZ = mZ;
		this.rises = rises;
		this.glows = glows;
	}

	private static float randomScale() {
		return particleRand.nextFloat() + 1;
	}

	/**
	 * Rises like the bubbles of other effects.
	 */
	static SpriteFX createEffect(World world, double x, double y, double z, String texture) {
		return new SpriteFX(world, x, y, z, particleRand.nextGaussian() * 0.01D, 0.02D + particleRand.nextDouble() * 0.02D, particleRand.nextGaussian() * 0.01D,
				(int) (8 / (particleRand.nextDouble() * 0.8D + 0.2D)), randomScale() * 0.75F, texture, 1, true, false);
	}

	/**
	 * Escapes from below the feet of those who run on soul sand.
	 */
	static SpriteFX createSoul(World world, double x, double y, double z) {
		return new SpriteFX(world, x, y, z, particleRand.nextGaussian() * 0.01D, 0.1D, particleRand.nextGaussian() * 0.01D, (int) (8 / (particleRand.nextDouble() * 0.8D + 0.2D)) + 4,
				randomScale() * 1.5F, "soul", 11, false, false);
	}

	/**
	 * Shows that a trial spawner has seen a player.
	 */
	static SpriteFX createDetection(World world, double x, double y, double z, boolean ominous) {
		return new SpriteFX(world, x, y, z, 0, 0.09D + particleRand.nextDouble() * 0.05D, 0, (int) (12 / (0.5F + particleRand.nextFloat() * 0.5F)), randomScale() * 1.125F,
				ominous ? "trial_spawner_detection_ominous" : "trial_spawner_detection", 5, true, true);
	}

	/**
	 * Shows that a baby stops growing, or that it grows again.
	 */
	static SpriteFX createGrowth(World world, double x, double y, double z, boolean upwards) {
		return new SpriteFX(world, x, y, z, 0, upwards ? 0.03D : -0.03D, 0, 8, randomScale() * (particleRand.nextFloat() * 0.6F + 0.5F), "glint", 1, false, false);
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (particleAge++ >= particleMaxAge) {
			setDead();
			return;
		}
		currentTexture = Math.min(particleAge * textures / particleMaxAge, textures - 1);
		if (rises) {
			motionY += LIFT;
		}
		moveEntity(motionX, motionY, motionZ);
		motionX *= FRICTION;
		motionY *= FRICTION;
		motionZ *= FRICTION;
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		int light = super.getBrightnessForRender(partialTicks);
		return glows ? light & 0xFF0000 | 0xF0 : light;
	}
}
