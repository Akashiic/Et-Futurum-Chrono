package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The steam at the lower end of a geyser, it quickly moves to all sides.
 */
public class GeyserSteamFX extends EtFuturumFXParticle {

	private static final double FRICTION = 0.725D;
	private static final int TEXTURES = 8;

	public GeyserSteamFX(World world, double x, double y, double z, int waterHeight, float baseSpeed, String texture) {
		super(world, x, y, z, 0, 0, 0, 20 + particleRand.nextInt(6), 1, 0xFFFFFFFF, texture, TEXTURES);
		setPosition(x + (rand.nextFloat() - 0.5D) * 0.5D, y + (rand.nextFloat() - 0.5D) * 0.5D + 0.2D, z + (rand.nextFloat() - 0.5D) * 0.5D);
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		particleScale = (rand.nextFloat() * 0.5F + 0.5F) * 1.5F * (3 + 0.125F * waterHeight);

		double directionX = rand.nextDouble() * 2 - 1;
		double directionY = rand.nextDouble() * 2 - 1;
		double directionZ = rand.nextDouble() * 2 - 1;
		double length = Math.max(MathHelper.sqrt_double(directionX * directionX + directionY * directionY + directionZ * directionZ), 0.01D);
		double speed = (rand.nextFloat() + rand.nextFloat() + 1) * 0.06D / length * (baseSpeed + 0.25D * waterHeight);
		motionX = directionX * speed;
		motionY = Math.abs(directionY * speed + 0.1D * (baseSpeed + 0.25D * waterHeight));
		motionZ = directionZ * speed;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		motionX *= FRICTION;
		motionY *= FRICTION;
		motionZ *= FRICTION;
		currentTexture = Math.min(particleAge * textures / particleMaxAge, textures - 1);
	}
}
