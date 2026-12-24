package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * Flies away fast, and then sinks slowly while it gets smaller.
 */
public class TotemFX extends EtFuturumFXParticle {

	private static final int TEXTURES = 8;
	private static final float DRAG = 0.6F;
	/** What the super class slows it down by. */
	private static final float NORMAL_DRAG = 0.98F;

	public TotemFX(World world, double x, double y, double z, double mX, double mY, double mZ) {
		super(world, x, y, z, 0, 0, 0, 60 + particleRand.nextInt(12), 0.75F + particleRand.nextFloat() * 0.75F, 0xFFFFFFFF, "textures/particle/glitter.png", TEXTURES);
		motionX = mX;
		motionY = mY;
		motionZ = mZ;
		particleGravity = 1.25F;
		noClip = false;
		fadeAway = true;
		currentTexture = TEXTURES - 1;
		if (particleRand.nextInt(4) == 0) {
			setRBGColorF(0.6F + particleRand.nextFloat() * 0.2F, 0.6F + particleRand.nextFloat() * 0.3F, particleRand.nextFloat() * 0.2F);
		} else {
			setRBGColorF(0.1F + particleRand.nextFloat() * 0.2F, 0.4F + particleRand.nextFloat() * 0.3F, particleRand.nextFloat() * 0.2F);
		}
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		motionX *= DRAG / NORMAL_DRAG;
		motionY *= DRAG / NORMAL_DRAG;
		motionZ *= DRAG / NORMAL_DRAG;
		currentTexture = Math.max(TEXTURES - 1 - particleAge * TEXTURES / particleMaxAge, 0);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 0xF000F0;
	}
}
