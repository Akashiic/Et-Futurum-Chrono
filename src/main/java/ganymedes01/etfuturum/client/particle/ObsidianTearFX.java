package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * A tear that hangs on crying obsidian for a while, falls and stays on the ground for a moment.
 */
public class ObsidianTearFX extends EntityFX {

	private static final int HANGING_SPRITE = 113;
	private static final int FALLING_SPRITE = 112;
	private static final int LANDED_SPRITE = 114;
	private static final int HANGING_TIME = 100;

	private boolean landed;

	public ObsidianTearFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0);
		motionX = motionY = motionZ = 0;
		setSize(0.01F, 0.01F);
		setPosition(x, y, z);
		setRBGColorF(0.5117F, 0.03125F, 0.8906F);
		setParticleTextureIndex(HANGING_SPRITE);
		particleMaxAge = HANGING_TIME + randomTime(64);
	}

	private int randomTime(double ticks) {
		return (int) (ticks / (rand.nextFloat() * 0.8D + 0.2D));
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
		if (landed) {
			return;
		}
		boolean hangs = particleAge <= HANGING_TIME;
		motionY -= hangs ? 0.0006D : 0.01D;
		moveEntity(motionX, motionY, motionZ);
		motionY *= hangs ? 0.02D : 0.98D;
		if (!hangs) {
			setParticleTextureIndex(FALLING_SPRITE);
			if (onGround) {
				landed = true;
				setParticleTextureIndex(LANDED_SPRITE);
				particleMaxAge = particleAge + randomTime(28);
			}
		}
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return super.getBrightnessForRender(partialTicks) & 0xFF0000 | 0xF0;
	}
}
