package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

/**
 * A small green dot that slowly falls down.
 */
public class SporeFX extends EntityFX {

	public SporeFX(World world, double x, double y, double z, double speedY, float gravity, int maxAge) {
		super(world, x, y, z);
		motionX = 0;
		motionY = speedY;
		motionZ = 0;
		particleGravity = gravity;
		particleMaxAge = maxAge;
		particleScale *= 0.6F + rand.nextFloat() * 0.6F;
		setRBGColorF(0.32F, 0.5F, 0.22F);
		setSize(0.01F, 0.01F);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (onGround || isInWater()) {
			setDead();
		}
	}
}
