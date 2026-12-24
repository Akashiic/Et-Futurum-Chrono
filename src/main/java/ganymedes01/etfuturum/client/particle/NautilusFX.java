package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * Flies from the given offset to the position and gets brighter.
 */
public class NautilusFX extends EtFuturumFXParticle {

	private static final double DROP = 1.2D;

	private final double targetX;
	private final double targetY;
	private final double targetZ;

	public NautilusFX(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		this(world, x, y, z, offsetX, offsetY, offsetZ, "textures/particles/nautilus.png");
	}

	protected NautilusFX(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ, String texture) {
		super(world, x + offsetX, y + offsetY, z + offsetZ, 0, 0, 0, 30 + particleRand.nextInt(10), 0.2F + particleRand.nextFloat() * 0.5F, 0xFFFFFFFF, texture, 1);
		targetX = x;
		targetY = y;
		targetZ = z;
		motionX = offsetX;
		motionY = offsetY;
		motionZ = offsetZ;
		float brightness = rand.nextFloat() * 0.6F + 0.4F;
		setRBGColorF(brightness * 0.9F, brightness * 0.9F, brightness);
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
		double progress = (double) particleAge / particleMaxAge;
		posX = targetX + motionX * (1 - progress);
		posY = targetY + motionY * (1 - progress) - Math.pow(progress, 4) * DROP;
		posZ = targetZ + motionZ * (1 - progress);
	}
}
