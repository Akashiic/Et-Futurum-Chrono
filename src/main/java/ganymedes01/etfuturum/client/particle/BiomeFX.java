package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * The spores of the forests of the Nether, which fly straight on until they disappear.
 */
public class BiomeFX extends EntityFX {

	private int brightness = -1;

	/**
	 * The motion is only a hint, like for most particles of vanilla.
	 */
	public BiomeFX(World world, double x, double y, double z, double mX, double mY, double mZ) {
		super(world, x, y - 0.125D, z, mX, mY, mZ);
		setSize(0.01F, 0.01F);
		particleScale *= rand.nextFloat() * 0.6F + 0.6F;
		particleMaxAge = (int) (16 / (rand.nextFloat() * 0.8D + 0.2D));
		noClip = true;
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		brightness = -1;
		if (particleAge++ >= particleMaxAge) {
			setDead();
			return;
		}
		moveEntity(motionX, motionY, motionZ);
	}

	/**
	 * Looked up once per tick instead of every frame, there are many of these.
	 */
	@Override
	public int getBrightnessForRender(float partialTicks) {
		if (brightness == -1) {
			brightness = super.getBrightnessForRender(partialTicks);
		}
		return brightness;
	}
}
