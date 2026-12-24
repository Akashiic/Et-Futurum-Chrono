package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * A snowflake that sinks from someone who freezes and stays on the ground for a moment.
 */
public class FreezingFX extends EtFuturumFXParticle {

	private static final double MAX_SPEED = -0.14D;
	private static final int TIME_ON_GROUND = 20;

	private final float rollSpeed;
	private boolean landed;

	public FreezingFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, Math.max((int) (28.8D / (particleRand.nextFloat() * 0.8D + 0.2D)), 10), (particleRand.nextFloat() + 1) * 0.81F, 0xFFFFFFFF,
				"textures/particles/freezing_" + particleRand.nextInt(6) + ".png", 1);
		noClip = false;
		setSize(0.1F, 0.1F);
		setPosition(x, y, z);
		motionX = (rand.nextFloat() * 2 - 1) * 0.01D;
		motionY = (rand.nextFloat() * 2 - 1) * 0.0025D;
		motionZ = (rand.nextFloat() * 2 - 1) * 0.01D;
		rollSpeed = (rand.nextFloat() - 0.5F) * 0.1F;
		particleAngle = prevParticleAngle = rollSpeed * 5;
	}

	@Override
	protected ResourceLocation[] loadTextures(World world, double x, double y, double z, ResourceLocation texture) {
		return new ResourceLocation[]{texture};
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
		prevParticleAngle = particleAngle;
		particleAngle += (float) (Math.PI * rollSpeed * 2 * Math.exp(particleAge / -8F));
		if (onGround && !landed) {
			particleMaxAge = particleAge + TIME_ON_GROUND;
			landed = true;
		}
		moveEntity(motionX, motionY, motionZ);
		motionY = Math.max(motionY - 0.003D, MAX_SPEED);
	}
}
