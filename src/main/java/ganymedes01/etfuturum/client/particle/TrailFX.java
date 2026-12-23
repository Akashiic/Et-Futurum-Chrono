package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * A glowing dot that moves to a target and disappears there.
 */
public class TrailFX extends EntityFX {

	private final double targetX;
	private final double targetY;
	private final double targetZ;

	public TrailFX(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int color, int maxAge) {
		super(world, x, y, z);
		this.targetX = targetX;
		this.targetY = targetY;
		this.targetZ = targetZ;
		particleMaxAge = maxAge;
		particleScale *= 1.5F;
		float brightness = 0.875F + rand.nextFloat() * 0.25F;
		setRBGColorF(Math.min((color >> 16 & 255) / 255.0F * brightness, 1), Math.min((color >> 8 & 255) / 255.0F * brightness, 1), Math.min((color & 255) / 255.0F * brightness, 1));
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
		double step = 1.0D / (particleMaxAge - particleAge + 1);
		posX += (targetX - posX) * step;
		posY += (targetY - posY) * step;
		posZ += (targetZ - posZ) * step;
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return 0xF000F0;
	}

	@Override
	public float getBrightness(float partialTicks) {
		return 1;
	}
}
