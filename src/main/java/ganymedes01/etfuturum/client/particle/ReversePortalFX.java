package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/**
 * Looks like the particles of portals, but starts slowly, speeds up and shrinks.
 */
public class ReversePortalFX extends EntityFX {

	private final float size;

	public ReversePortalFX(World world, double x, double y, double z, double mX, double mY, double mZ) {
		super(world, x, y, z, 0, 0, 0);
		motionX = mX;
		motionY = mY;
		motionZ = mZ;
		noClip = true;
		size = (rand.nextFloat() * 0.2F + 0.5F) * 1.5F;
		float brightness = rand.nextFloat() * 0.6F + 0.4F;
		setRBGColorF(brightness * 0.9F, brightness * 0.3F, brightness);
		particleMaxAge = 60 + rand.nextInt(2);
		setParticleTextureIndex(rand.nextInt(8));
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
		double speed = (double) particleAge / particleMaxAge;
		moveEntity(motionX * speed, motionY * speed, motionZ * speed);
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
		particleScale = size * (1 - (particleAge + partialTicks) / (particleMaxAge * 1.5F));
		super.renderParticle(tessellator, partialTicks, rx, rxz, rz, ryz, rxy);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		int light = super.getBrightnessForRender(partialTicks);
		float age = (float) particleAge / particleMaxAge;
		int blockLight = Math.min((light & 0xFF) + (int) (age * age * age * age * 0xF0), 0xF0);
		return light & 0xFF0000 | blockLight;
	}
}
