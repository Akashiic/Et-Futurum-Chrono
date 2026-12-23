package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Flies around in random directions and disappears when it touches a block.
 */
public class FireflyFX extends EtFuturumFXParticle {

	public FireflyFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, 0, 0, 0x00FFFFFF, "textures/particles/firefly.png", 1);
		particleMaxAge = MathHelper.getRandomIntegerInRange(rand, 200, 300);
		particleScale = (rand.nextFloat() * 0.5F + 0.5F) * 2.25F;
		setRandomSpeed();
	}

	private void setRandomSpeed() {
		motionX = rand.nextFloat() * 0.1D - 0.05D;
		motionY = rand.nextFloat() * 0.1D - 0.05D;
		motionZ = rand.nextFloat() * 0.1D - 0.05D;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!worldObj.isAirBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
			setDead();
			return;
		}
		motionX *= 0.98D;
		motionY *= 0.98D;
		motionZ *= 0.98D;
		if (rand.nextFloat() > 0.95F) {
			setRandomSpeed();
		}
		setAlphaF(getFade((float) particleAge / particleMaxAge, 0.5F, 0.3F));
	}

	private static float getFade(float progress, float fadeInEnd, float fadeOutLength) {
		return MathHelper.clamp_float(Math.min(progress / fadeInEnd, (1 - progress) / fadeOutLength), 0, 1);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		int light = (int) (240 * getFade((particleAge + partialTicks) / particleMaxAge, 0.3F, 0.1F));
		int worldLight = super.getBrightnessForRender(partialTicks);
		return worldLight & 0xFF0000 | Math.max(worldLight & 0xFF, light);
	}
}
