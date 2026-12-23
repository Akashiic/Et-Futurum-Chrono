package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * A cloud that rises slowly and fades at the end.
 */
public class CampfireSmokeFX extends EtFuturumFXParticle {

	private static final int TEXTURES = 12;

	public CampfireSmokeFX(World world, double x, double y, double z, boolean signal) {
		super(world, x, y, z, 0, 0, 0, particleRand.nextInt(50) + (signal ? 280 : 80), 3 * (signal ? 1.6F : 1), 0xFFFFFFFF,
				"textures/particles/big_smoke_" + particleRand.nextInt(TEXTURES) + ".png", 1);
		particleGravity = 3.0E-6F;
		motionX = 0;
		motionY = 0.07D + particleRand.nextFloat() / 500;
		motionZ = 0;
		particleAlpha = signal ? 0.95F : 0.9F;
		setSize(0.25F, 0.25F);
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (particleAge++ >= particleMaxAge || particleAlpha <= 0) {
			setDead();
			return;
		}
		motionX += particleRand.nextFloat() / 5000 * (particleRand.nextBoolean() ? 1 : -1);
		motionZ += particleRand.nextFloat() / 5000 * (particleRand.nextBoolean() ? 1 : -1);
		motionY -= particleGravity;
		moveEntity(motionX, motionY, motionZ);
		if (particleAge >= particleMaxAge - 60 && particleAlpha > 0.01F) {
			particleAlpha -= 0.015F;
		}
	}
}
