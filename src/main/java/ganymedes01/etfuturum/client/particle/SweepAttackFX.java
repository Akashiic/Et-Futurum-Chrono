package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class SweepAttackFX extends AnimatedFX {

	public SweepAttackFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, 4, 10, "textures/particles/sweep.png", 8);
		float brightness = rand.nextFloat() * 0.6F + 0.4F;
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		setRBGColorF(brightness, brightness, brightness);
	}

	@Override
	public void onUpdate() {
		if (particleAge++ >= particleMaxAge) {
			setDead();
		}
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
		currentTexture = Math.min((int) ((particleAge + partialTicks) * textures / (particleMaxAge + 1)), textures - 1);
		super.renderParticle(tessellator, partialTicks, rx, rxz, rz, ryz, rxy);
	}
}
