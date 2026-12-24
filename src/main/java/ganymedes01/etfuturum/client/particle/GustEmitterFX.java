package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/**
 * Invisible, creates the gusts of a wind burst.
 */
public class GustEmitterFX extends EntityFX {

	private static final int GUSTS = 3;

	private final double spread;
	private final int delay;

	public GustEmitterFX(World world, double x, double y, double z, double spread, int maxAge, int delay) {
		super(world, x, y, z, 0, 0, 0);
		motionX = motionY = motionZ = 0;
		noClip = true;
		this.spread = spread;
		this.delay = delay;
		particleMaxAge = maxAge;
	}

	@Override
	public void onUpdate() {
		if (particleAge % (delay + 1) == 0) {
			for (int i = 0; i < GUSTS; i++) {
				CustomParticles.spawnGust(worldObj, posX + randomOffset(), posY + randomOffset(), posZ + randomOffset());
			}
		}
		if (particleAge++ >= particleMaxAge) {
			setDead();
		}
	}

	private double randomOffset() {
		return (rand.nextDouble() - rand.nextDouble()) * spread;
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
	}
}
