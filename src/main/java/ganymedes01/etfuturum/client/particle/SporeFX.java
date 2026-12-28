package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * A small dot that slowly falls down, from a spore blossom or a bee. There can be many of these, so they are drawn together with the ones of
 * vanilla.
 */
public class SporeFX extends EntityFX {

	private static final int TEXTURE = 112;
	private static final int MAX_FLOATING = 1000;

	private static long lastTick;
	private static int floatingNow;
	private static int floatingBefore;

	private final boolean floats;
	private final double gravity;

	private SporeFX(World world, double x, double y, double z, double gravity, boolean floats) {
		super(world, x, y, z, 0, floats ? -0.8D : 0, 0);
		if (!floats) {
			motionX = motionY = motionZ = 0;
		}
		this.gravity = gravity;
		this.floats = floats;
		noClip = floats;
		setSize(0.01F, 0.01F);
		setParticleTextureIndex(TEXTURE);
	}

	static SporeFX createFalling(World world, double x, double y, double z) {
		SporeFX particle = new SporeFX(world, x, y, z, 0.005D, false);
		particle.setRBGColorF(0.32F, 0.5F, 0.22F);
		particle.particleMaxAge = (int) (64 / (particle.rand.nextFloat() * 0.8F + 0.1F));
		return particle;
	}

	/**
	 * @return null if there are too many of them already
	 */
	static SporeFX createFloating(World world, double x, double y, double z) {
		if (Math.max(floatingBefore, floatingNow) >= MAX_FLOATING && world.getTotalWorldTime() - lastTick <= 1) {
			return null;
		}
		SporeFX particle = new SporeFX(world, x, y - 0.125D, z, 0.0004D, true);
		particle.setRBGColorF(0.32F, 0.5F, 0.22F);
		particle.particleScale *= particle.rand.nextFloat() * 0.6F + 0.6F;
		particle.particleMaxAge = 500 + particle.rand.nextInt(501);
		return particle;
	}

	static SporeFX createNectar(World world, double x, double y, double z) {
		SporeFX particle = new SporeFX(world, x, y, z, 0.007D, false);
		particle.setRBGColorF(0.92F, 0.782F, 0.72F);
		particle.particleMaxAge = (int) (16 / (particle.rand.nextFloat() * 0.8D + 0.2D));
		return particle;
	}

	private static void countFloating(long tick) {
		if (tick != lastTick) {
			floatingBefore = floatingNow;
			floatingNow = 0;
			lastTick = tick;
		}
		floatingNow++;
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
		motionY -= gravity;
		moveEntity(motionX, motionY, motionZ);
		if (floats) {
			countFloating(worldObj.getTotalWorldTime());
			return;
		}
		motionY *= 0.98D;
		if (onGround) {
			setDead();
		}
	}
}
