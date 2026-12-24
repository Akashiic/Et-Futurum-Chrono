package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * A leaf that falls from a tree. The ones of cherry trees drift away with the wind, the others whirl around.
 */
public class LeafFX extends EtFuturumFXParticle {

	private static final int LIFETIME = 300;
	private static final double ACCELERATION = 0.0025D;

	private final double driftX;
	private final double driftZ;
	private final double whirlSpeed;
	private final float side;
	private final boolean whirls;
	private final double fallAcceleration;
	private final float spinAcceleration;
	private float spin;

	private LeafFX(World world, double x, double y, double z, String texture, int color, float scale, float fall, float side, boolean whirls, double startSpeed) {
		super(world, x, y, z, 0, 0, 0, LIFETIME, scale * (particleRand.nextBoolean() ? 0.5F : 0.75F), 0xFF000000 | color, "textures/" + texture + ".png", 1);
		setSize(particleScale * 0.1F, particleScale * 0.1F);
		setPosition(x, y, z);
		noClip = false;
		motionX = 0;
		motionY = -startSpeed;
		motionZ = 0;
		this.side = side;
		this.whirls = whirls;
		fallAcceleration = fall * 1.2D * ACCELERATION;
		float random = rand.nextFloat();
		driftX = Math.cos(Math.toRadians(random * 60)) * side;
		driftZ = Math.sin(Math.toRadians(random * 60)) * side;
		whirlSpeed = Math.toRadians(1000 + random * 3000);
		spin = (float) Math.toRadians(rand.nextBoolean() ? -30 : 30);
		spinAcceleration = (float) Math.toRadians(rand.nextBoolean() ? -5 : 5);
	}

	static LeafFX createCherry(World world, double x, double y, double z) {
		return new LeafFX(world, x, y, z, "particle/cherry_" + particleRand.nextInt(12), 0xFFFFFF, 1, 0.25F, 2, false, 0);
	}

	static LeafFX create(World world, double x, double y, double z, String texture, int color) {
		return new LeafFX(world, x, y, z, "particles/" + texture, color, 2, 0.07F, 10, true, 0.021D);
	}

	@Override
	protected ResourceLocation[] loadTextures(World world, double x, double y, double z, ResourceLocation texture) {
		return new ResourceLocation[]{texture};
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (particleAge++ >= LIFETIME) {
			setDead();
			return;
		}
		double age = (double) particleAge / LIFETIME;
		if (whirls) {
			motionX += age * Math.cos(age * whirlSpeed) * side * ACCELERATION;
			motionZ += age * Math.sin(age * whirlSpeed) * side * ACCELERATION;
		} else {
			double strength = Math.pow(age, 1.25D) * ACCELERATION;
			motionX += driftX * strength;
			motionZ += driftZ * strength;
		}
		motionY -= fallAcceleration;
		spin += spinAcceleration / 20;
		prevParticleAngle = particleAngle;
		particleAngle += spin / 20;
		moveEntity(motionX, motionY, motionZ);
		if (onGround || particleAge > 1 && (motionX == 0 || motionZ == 0)) {
			setDead();
		}
	}
}
