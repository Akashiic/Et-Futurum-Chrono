package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class FallingDustFX extends EtFuturumFXParticle {
	float oSize;
	final float rotSpeed;

	public FallingDustFX(World world, double x, double y, double z, int color) {
		super(world, x, y, z, 0, 0, 0, 1, 1, color, "textures/particle/particles.png", 8);
		motionX = motionY = motionZ = 0;
		oSize = (particleRand.nextFloat() + 1) * 0.675F;
		particleMaxAge = Math.max((int) ((int) (32 / (particleRand.nextFloat() * 0.8D + 0.2D)) * 0.9F), 1);
		rotSpeed = (particleRand.nextFloat() - 0.5F) * 0.1F;
		particleAngle = prevParticleAngle = particleRand.nextFloat() * (float) Math.PI * 2;
		noClip = false;
		setParticleTextureIndex(7);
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
		setParticleTextureIndex(7 - getFrame());
		prevParticleAngle = particleAngle;
		particleAngle += (float) Math.PI * rotSpeed * 2;
		if (onGround) {
			prevParticleAngle = particleAngle = 0;
		}
		moveEntity(motionX, motionY, motionZ);
		motionY = Math.max(motionY - 0.003D, -0.14D);
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz,
							   float ryz, float rxy) {
		float f = ((float) this.particleAge + partialTicks) / (float) this.particleMaxAge * 32.0F;
		f = MathHelper.clamp_float(f, 0.0F, 1.0F);
		this.particleScale = this.oSize * f;
		super.renderParticle(tessellator, partialTicks, rx, rxz, rz, ryz, rxy);
	}
}
