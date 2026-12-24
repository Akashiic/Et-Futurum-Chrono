package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * Flies from the given offset to the position and turns from blue to white.
 */
public class OminousTrailFX extends EtFuturumFXParticle {

	private static final int START_COLOR = 0xFF45AEFE;
	private static final int BRIGHTNESS = 0xF0;

	private final double targetX;
	private final double targetY;
	private final double targetZ;
	private final float startRed;
	private final float startGreen;
	private final float startBlue;

	public OminousTrailFX(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		super(world, x + offsetX, y + offsetY, z + offsetZ, 0, 0, 0, 25 + particleRand.nextInt(5), (particleRand.nextFloat() * 0.5F + 0.2F) * (3 + particleRand.nextFloat() * 2), START_COLOR,
				"textures/particles/ominous_spawning.png", 1);
		targetX = x;
		targetY = y;
		targetZ = z;
		motionX = offsetX;
		motionY = offsetY;
		motionZ = offsetZ;
		startRed = particleRed;
		startGreen = particleGreen;
		startBlue = particleBlue;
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
		float progress = (float) particleAge / particleMaxAge;
		posX = targetX + motionX * (1 - progress);
		posY = targetY + motionY * (1 - progress);
		posZ = targetZ + motionZ * (1 - progress);
		setRBGColorF(startRed + (1 - startRed) * progress, startGreen + (1 - startGreen) * progress, startBlue + (1 - startBlue) * progress);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return super.getBrightnessForRender(partialTicks) & 0xFF0000 | BRIGHTNESS;
	}
}
