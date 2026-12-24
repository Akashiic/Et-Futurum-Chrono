package ganymedes01.etfuturum.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The ink of a glow squid, which falls when it is not in water.
 */
public class GlowInkFX extends EtFuturumFXParticle {

	private static final int COLOR = 0xFF33CC99;
	private static final double FRICTION = 0.92D;
	private static final double AIR_GRAVITY = 0.0074D;
	private static final int TEXTURES = 8;

	public GlowInkFX(World world, double x, double y, double z, double mX, double mY, double mZ) {
		super(world, x, y, z, mX, mY, mZ, (int) (6 / (particleRand.nextDouble() * 0.8D + 0.2D)), 5, COLOR, "textures/particle/particles.png", TEXTURES);
		motionX = mX;
		motionY = mY;
		motionZ = mZ;
		setParticleTextureIndex(TEXTURES - 1);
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
		if (particleAge > particleMaxAge / 2) {
			setAlphaF(1 - (float) (particleAge - particleMaxAge / 2) / particleMaxAge);
		}
		setParticleTextureIndex(Math.max(TEXTURES - 1 - particleAge * TEXTURES / particleMaxAge, 0));
		moveEntity(motionX, motionY, motionZ);
		motionX *= FRICTION;
		motionY *= FRICTION;
		motionZ *= FRICTION;
		if (worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)).getMaterial() == Material.air) {
			motionY -= AIR_GRAVITY;
		}
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 0xF000F0;
	}
}
