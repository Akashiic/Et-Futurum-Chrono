package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * A piece of the texture that falls down, like the particles of slimes.
 */
public class SulfurCubeGooFX extends EtFuturumFXParticle {

	private static final String TEXTURE = "textures/particles/sulfur_cube_goo.png";

	/**
	 * How many pieces the texture has along each side.
	 */
	private static final int PIECES = 4;

	private final float u = particleRand.nextFloat() * (PIECES - 1) / PIECES;
	private final float v = particleRand.nextFloat() * (PIECES - 1) / PIECES;

	public SulfurCubeGooFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, (int) (4 / (particleRand.nextFloat() * 0.9F + 0.1F)), (particleRand.nextFloat() * 0.5F + 0.5F), 0xFFFFFFFF, TEXTURE, 1);
		double speed = (particleRand.nextDouble() + particleRand.nextDouble() + 1) * 0.06D;
		double angle = particleRand.nextDouble() * Math.PI * 2;
		double height = particleRand.nextDouble() * 2 - 1;
		double horizontal = Math.sqrt(1 - height * height) * speed;
		motionX = Math.cos(angle) * horizontal;
		motionY = height * speed + 0.1D;
		motionZ = Math.sin(angle) * horizontal;
		particleGravity = 1;
		noClip = false;
	}

	@Override
	protected float getMinU() {
		return u;
	}

	@Override
	protected float getMaxU() {
		return u + 1F / PIECES;
	}

	@Override
	protected float getMinV() {
		return v;
	}

	@Override
	protected float getMaxV() {
		return v + 1F / PIECES;
	}
}
