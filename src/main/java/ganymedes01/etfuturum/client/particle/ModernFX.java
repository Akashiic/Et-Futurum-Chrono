package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Moves, grows and shines like the particles of 26.4.1 do, with the numbers given by what creates it.
 */
public class ModernFX extends EtFuturumFXParticle {

	private static final String SHEET = "textures/particle/particles.png";
	/**
	 * The sprites that most clouds use, from the biggest to the smallest.
	 */
	private static final int CLOUD_SPRITES = 8;
	private static final int FULL_LIGHT = 0xF000F0;

	/**
	 * GROWING starts with the light of the world and ends with the one of a torch, BLOCK is always as bright as a torch.
	 */
	protected enum Light {
		WORLD, GROWING, BLOCK, FULL
	}

	private double friction = 0.98D;
	private Light light = Light.WORLD;
	/**
	 * If it gets its size in the first ticks.
	 */
	private boolean growsIn;
	private boolean faster;
	private float size;

	protected ModernFX(World world, double x, double y, double z, String texture, int textures) {
		super(world, x, y, z, 0, 0, 0, 1, 1, 0xFFFFFFFF, texture, textures);
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		size = getRandomSize();
		updateTexture();
	}

	private static ModernFX createCloud(World world, double x, double y, double z) {
		return new ModernFX(world, x, y, z, SHEET, CLOUD_SPRITES);
	}

	/**
	 * The size of every particle that says nothing else.
	 */
	protected static float getRandomSize() {
		return particleRand.nextFloat() + 1;
	}

	protected static int getRandomAge(double ticks) {
		return Math.max((int) (ticks / (particleRand.nextFloat() * 0.8D + 0.2D)), 1);
	}

	protected ModernFX setMotion(double x, double y, double z) {
		motionX = x;
		motionY = y;
		motionZ = z;
		return this;
	}

	/**
	 * Flies in a random direction, which is a bit more likely to be the given one, and up.
	 */
	protected ModernFX setRandomMotion(double x, double y, double z) {
		x += randomDirection() * 0.4D;
		y += randomDirection() * 0.4D;
		z += randomDirection() * 0.4D;
		double speed = (particleRand.nextFloat() + particleRand.nextFloat() + 1) * 0.06D / Math.max(Math.sqrt(x * x + y * y + z * z), 1.0E-4D);
		return setMotion(x * speed, y * speed + 0.1D, z * speed);
	}

	private static double randomDirection() {
		return particleRand.nextFloat() * 2 - 1;
	}

	protected ModernFX setAge(int ticks) {
		particleMaxAge = ticks;
		return this;
	}

	protected ModernFX setSize(float size) {
		this.size = size;
		return this;
	}

	protected ModernFX setPhysics(double gravity, double friction, boolean collides) {
		particleGravity = (float) gravity;
		this.friction = friction;
		noClip = !collides;
		return this;
	}

	protected ModernFX setLight(Light light) {
		this.light = light;
		return this;
	}

	private ModernFX setColor(float red, float green, float blue) {
		setRBGColorF(red, green, blue);
		return this;
	}

	/**
	 * The black hearts of an attack that hurt a lot.
	 */
	static ModernFX createDamage(World world, double x, double y, double z, double mX, double mY, double mZ) {
		ModernFX particle = new ModernFX(world, x, y, z, "textures/particle/damage.png", 1) {
			@Override
			public void onUpdate() {
				super.onUpdate();
				particleGreen *= 0.96F;
				particleBlue *= 0.9F;
			}
		};
		particle.setRandomMotion(0, 0, 0);
		particle.setMotion(particle.motionX * 0.1D + mX * 0.4D, particle.motionY * 0.1D + (mY + 1) * 0.4D, particle.motionZ * 0.1D + mZ * 0.4D);
		float brightness = particleRand.nextFloat() * 0.3F + 0.6F;
		particle.setColor(brightness, brightness, brightness).setPhysics(0.5D, 0.7D, false).setSize(getRandomSize() * 0.75F).setAge(20);
		particle.growsIn = true;
		particle.onUpdate();
		return particle;
	}

	private static ModernFX createGlow(World world, double x, double y, double z) {
		ModernFX particle = new ModernFX(world, x, y, z, "textures/particle/glow.png", 1);
		particle.faster = true;
		return particle.setPhysics(0, 0.96D, false).setSize(getRandomSize() * 0.75F).setLight(Light.GROWING);
	}

	static ModernFX createSpark(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return createGlow(world, x, y, z).setMotion(mX * 0.25D, mY * 0.25D, mZ * 0.25D).setAge(2 + particleRand.nextInt(2)).setColor(1.0F, 0.9F, 1.0F);
	}

	private static ModernFX createCopper(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return createGlow(world, x, y, z).setMotion(mX, mY, mZ).setAge(10 + particleRand.nextInt(30));
	}

	static ModernFX createWaxOn(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return createCopper(world, x, y, z, mX * 0.005D, mY * 0.01D, mZ * 0.005D).setColor(0.91F, 0.55F, 0.08F);
	}

	static ModernFX createWaxOff(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return createCopper(world, x, y, z, mX * 0.005D, mY * 0.01D, mZ * 0.005D).setColor(1.0F, 0.9F, 1.0F);
	}

	static ModernFX createScrape(World world, double x, double y, double z, double mX, double mY, double mZ) {
		ModernFX particle = createCopper(world, x, y, z, mX * 0.01D, mY * 0.01D, mZ * 0.01D);
		return particleRand.nextBoolean() ? particle.setColor(0.29F, 0.58F, 0.51F) : particle.setColor(0.43F, 0.77F, 0.62F);
	}

	/**
	 * The dots that float around glow squids.
	 */
	static ModernFX createSquidGlow(World world, double x, double y, double z) {
		ModernFX particle = createGlow(world, x, y, z).setAge(getRandomAge(8));
		particle.setRandomMotion(0.5D - particleRand.nextDouble(), 0, 0.5D - particleRand.nextDouble());
		particle.setMotion(particle.motionX * 0.1D, particle.motionY * 0.2D, particle.motionZ * 0.1D);
		return particleRand.nextBoolean() ? particle.setColor(0.6F, 1.0F, 0.8F) : particle.setColor(0.08F, 0.4F, 0.4F);
	}

	/**
	 * Rises like the bubbles of other effects.
	 */
	static ModernFX createEffect(World world, double x, double y, double z, String texture) {
		ModernFX particle = new ModernFX(world, x, y, z, "textures/particles/" + texture + ".png", 1);
		particle.setRandomMotion(0.5D - particleRand.nextDouble(), 0, 0.5D - particleRand.nextDouble());
		particle.setMotion(particle.motionX * 0.1D, particle.motionY * 0.2D, particle.motionZ * 0.1D);
		particle.faster = true;
		return particle.setPhysics(-0.1D, 0.96D, false).setSize(getRandomSize() * 0.75F).setAge(getRandomAge(8));
	}

	/**
	 * Escapes from below the feet of those who run on soul sand, and from mobs that die next to a sculk catalyst.
	 */
	static ModernFX createSoul(World world, double x, double y, double z, double mX, double mY, double mZ, boolean sculk) {
		ModernFX particle = new ModernFX(world, x + randomOffset(), y + randomOffset(), z + randomOffset(), sculk ? "textures/particle/sculk_soul.png" : "textures/particles/soul.png", 11);
		particle.setRandomMotion(mX, mY, mZ);
		particle.setMotion(particle.motionX * 0.01D + mX, particle.motionY * 0.01D + mY, particle.motionZ * 0.01D + mZ);
		return particle.setPhysics(0, 0.96D, true).setSize(getRandomSize() * 1.5F).setAge(getRandomAge(8) + 4).setLight(sculk ? Light.BLOCK : Light.WORLD);
	}

	private static double randomOffset() {
		return (particleRand.nextFloat() - particleRand.nextFloat()) * 0.05D;
	}

	/**
	 * A charge that is on a sculk block, or a piece of one that was used up.
	 */
	static ModernFX createSculkCharge(World world, double x, double y, double z, double mX, double mY, double mZ, float angle, boolean pop) {
		ModernFX particle = pop ? new ModernFX(world, x, y, z, "textures/particle/sculk_charge_pop.png", 4) : new ModernFX(world, x, y, z, "textures/particles/sculk_charge.png", 7);
		particle.particleAngle = particle.prevParticleAngle = angle;
		return particle.setMotion(mX, mY, mZ).setPhysics(0, 0.96D, false).setSize(getRandomSize() * (pop ? 1 : 1.5F)).setAge(pop ? 6 + particleRand.nextInt(4) : 8 + particleRand.nextInt(12))
				.setLight(Light.BLOCK);
	}

	/**
	 * Shows that a trial spawner has seen a player.
	 */
	static ModernFX createDetection(World world, double x, double y, double z, boolean ominous) {
		ModernFX particle = new ModernFX(world, x, y, z, ominous ? "textures/particles/trial_spawner_detection_ominous.png" : "textures/particles/trial_spawner_detection.png", 5);
		particle.setRandomMotion(0, 0, 0);
		particle.setMotion(0, particle.motionY * 0.9D, 0);
		particle.faster = true;
		particle.growsIn = true;
		return particle.setPhysics(-0.1D, 0.96D, true).setSize(getRandomSize() * 1.125F).setAge((int) (12 / (0.5F + particleRand.nextFloat() * 0.5F))).setLight(Light.BLOCK);
	}

	/**
	 * Shows that a baby stops growing, or that it grows again.
	 */
	static ModernFX createGrowth(World world, double x, double y, double z, boolean upwards) {
		return new ModernFX(world, x, y, z, "textures/particles/glint.png", 1).setMotion(0, upwards ? 0.03D : -0.03D, 0).setPhysics(0, 0.96D, false)
				.setSize(getRandomSize() * (particleRand.nextFloat() * 0.6F + 0.5F)).setAge(8);
	}

	/**
	 * A flash of light that doesn't move, in a random shade of gray if it is from an explosion.
	 */
	static ModernFX createBlast(World world, double x, double y, double z, String texture, int textures, float size, int ticks, boolean gray) {
		ModernFX particle = new ModernFX(world, x, y, z, texture, textures).setMotion(0, 0, 0).setSize(size).setAge(ticks).setLight(Light.FULL);
		float brightness = gray ? particleRand.nextFloat() * 0.6F + 0.4F : 1;
		return particle.setColor(brightness, brightness, brightness);
	}

	/**
	 * @param sinks If it was spat by a llama, and not blown up
	 */
	static ModernFX createPoof(World world, double x, double y, double z, double mX, double mY, double mZ, boolean sinks) {
		float brightness = particleRand.nextFloat() * 0.3F + 0.7F;
		return createCloud(world, x, y, z).setMotion(mX + randomDirection() * 0.05D, mY + randomDirection() * 0.05D, mZ + randomDirection() * 0.05D).setColor(brightness, brightness, brightness)
				.setPhysics(sinks ? 0.5D : -0.1D, 0.9D, true).setSize(particleRand.nextFloat() * particleRand.nextFloat() * 6 + 1).setAge(getRandomAge(16) + 2);
	}

	/**
	 * The smoke of crafters and dried ghasts.
	 */
	static ModernFX createWhiteSmoke(World world, double x, double y, double z, double mX, double mY, double mZ) {
		ModernFX particle = createCloud(world, x, y, z).setRandomMotion(0, 0, 0);
		particle.setMotion(particle.motionX * 0.1D + mX, particle.motionY * 0.1D + mY, particle.motionZ * 0.1D + mZ);
		particle.faster = true;
		particle.growsIn = true;
		return particle.setColor(0.7294118F, 0.69411767F, 0.7607843F).setPhysics(-0.1D, 0.96D, true).setSize(getRandomSize() * 0.75F).setAge(getRandomAge(8));
	}

	/**
	 * What is left of the bubbles of a column that reach the surface.
	 */
	static ModernFX createBubblePop(World world, double x, double y, double z) {
		return new ModernFX(world, x, y, z, "textures/particles/bubble_pop.png", 5).setMotion(0, 0, 0).setPhysics(0.2D, 1, true).setAge(4);
	}

	static ModernFX createEndRod(World world, double x, double y, double z, double mX, double mY, double mZ) {
		ModernFX particle = new ModernFX(world, x, y, z, "textures/particle/glitter.png", 8) {
			@Override
			protected void updateTexture() {
				currentTexture = textures - 1 - getFrame();
			}
		};
		particle.fadeAway = true;
		particle.setColorFade(0xF2DEC9);
		return particle.setMotion(mX, mY, mZ).setPhysics(0.0125D, 0.91D, true).setSize(getRandomSize() * 0.75F).setAge(60 + particleRand.nextInt(12)).setLight(Light.FULL);
	}

	protected void updateTexture() {
		if (usesSheet) {
			setParticleTextureIndex(textures - 1 - getFrame());
		} else {
			currentTexture = getFrame();
		}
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
		motionY -= 0.04D * particleGravity;
		moveEntity(motionX, motionY, motionZ);
		if (faster && posY == prevPosY) {
			motionX *= 1.1D;
			motionZ *= 1.1D;
		}
		motionX *= friction;
		motionY *= friction;
		motionZ *= friction;
		if (onGround) {
			motionX *= 0.7D;
			motionZ *= 0.7D;
		}
		updateTexture();
		updateFading();
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
		particleScale = growsIn ? size * MathHelper.clamp_float((particleAge + partialTicks) / particleMaxAge * 32, 0, 1) : size;
		super.renderParticle(tessellator, partialTicks, rx, rxz, rz, ryz, rxy);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		if (light == Light.FULL) {
			return FULL_LIGHT;
		}
		int brightness = super.getBrightnessForRender(partialTicks);
		return switch (light) {
			case BLOCK -> brightness & 0xFF0000 | 0xF0;
			case GROWING -> brightness & 0xFF0000 | Math.min((brightness & 0xFF) + (int) (MathHelper.clamp_float((particleAge + partialTicks) / particleMaxAge, 0, 1) * 240), 240);
			default -> brightness;
		};
	}

	@Override
	public float getBrightness(float partialTicks) {
		return light == Light.WORLD ? super.getBrightness(partialTicks) : 1;
	}
}
