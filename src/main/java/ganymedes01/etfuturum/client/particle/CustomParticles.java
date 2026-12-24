package ganymedes01.etfuturum.client.particle;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.NamedParticles;
import ganymedes01.etfuturum.core.utils.RandomXoshiro256StarStar;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityCloudFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.particle.EntityFlameFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Random;

public class CustomParticles {

	private static final double SMASH_RADIUS = 3.5D;
	private static final int SQUID_INK_PARTICLES = 30;

	protected static Random rand = new RandomXoshiro256StarStar();

	public static EntityFX spawnInvisibleBlockParticle(World world, double x, double y, double z) {
		EntityFX particle = new InnerBlockParticleFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnCopperWaxOnParticle(World world, double x, double y, double z) {
		EntityFX particle = new CopperGlowFX(world, x, y, z, 0xFFFFA32C);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnCopperWaxOffParticle(World world, double x, double y, double z) {
		EntityFX particle = new CopperGlowFX(world, x, y, z, 0xFFFFFFFF);
		return spawnParticle(world, particle);

	}

	public static EntityFX spawnCopperScrapeParticle(World world, double x, double y, double z) {
		EntityFX particle = new CopperGlowFX(world, x, y, z, 0xFF78DAC1);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnBlackHeartParticle(World world, double x, double y, double z) {
		EntityFX particle = new BlackHeartFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnEndRodParticle(World world, double x, double y, double z) {
		EntityFX particle = new EndRodFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnFallingDustParticle(World world, double x, double y, double z, int color) {
		EntityFX particle = new FallingDustFX(world, x, y, z, color);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnDrippingParticle(World world, double x, double y, double z, int color) {
		return spawnDrippingParticleWithSound(world, x, y, z, null, color, false);
	}

	public static EntityFX spawnDrippingParticle(World world, double x, double y, double z, int color, boolean splashes) {
		return spawnDrippingParticleWithSound(world, x, y, z, null, color, splashes);
	}

	public static EntityFX spawnDrippingParticleWithSound(World world, double x, double y, double z, String sound, int color) {
		return spawnDrippingParticleWithSound(world, x, y, z, sound, color, false);
	}

	public static EntityFX spawnDrippingParticleWithSound(World world, double x, double y, double z, String sound, int color, boolean splashes) {
		EntityFX particle = new CustomDripFX(world, x, y, z, sound, color, splashes);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSulfurCubeGoo(World world, double x, double y, double z) {
		return spawnParticle(world, new SulfurCubeGooFX(world, x, y, z));
	}

	public static EntityFX spawnSneeze(World world, double x, double y, double z, double mX, double mY, double mZ) {
		EntityFX particle = new EntityCloudFX(world, x, y, z, mX, mY, mZ);
		particle.setRBGColorF(200 / 255F, 50 / 255F, 120 / 255F);
		particle.setAlphaF(0.4F);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnBeeNectarParticle(World world, double x, double y, double z) {
		EntityFX particle = new BeeNectarFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnCrimsonSpore(World world, double x, double y, double z) {
		double d0 = rand.nextFloat() * 0.5D * rand.nextFloat() * 0.1D * 5.0D;
		EntityFX particle = new BiomeFX(world, x, y, z, rand.nextGaussian() * 0.05D, d0, rand.nextGaussian() * 0.05D, 0.02F);
		particle.setRBGColorF(0.9F, 0.4F, 0.5F);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnWarpedSpore(World world, double x, double y, double z) {
		double d0 = rand.nextFloat() * 0.5D * rand.nextFloat() * 0.1D * 5.0D;
		EntityFX particle = new BiomeFX(world, x, y, z, rand.nextGaussian() * 0.05D, d0, rand.nextGaussian() * 0.05D, 0.001F);
		particle.setRBGColorF(0.1F, 0.1F, 0.3F);
		return spawnParticle(world, particle);
	}

	/**
	 * @param white The one of basalt deltas, not the one of soul sand valleys
	 */
	public static EntityFX spawnAshParticle(World world, double x, double y, double z, boolean white) {
		return spawnParticle(world, PuffFX.createAsh(world, x, y, z, white));
	}

	public static EntityFX spawnDragonBreath(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return spawnParticle(world, PuffFX.createDragonBreath(world, x, y, z, mX, mY, mZ));
	}

	public static EntityFX spawnDustPlume(World world, double x, double y, double z) {
		return spawnParticle(world, PuffFX.createDustPlume(world, x, y, z));
	}

	public static EntityFX spawnSnowflake(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return spawnParticle(world, PuffFX.createSnowflake(world, x, y, z, mX, mY, mZ));
	}

	public static EntityFX spawnReversePortal(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return spawnParticle(world, new ReversePortalFX(world, x, y, z, mX, mY, mZ));
	}

	public static EntityFX spawnObsidianTear(World world, double x, double y, double z) {
		return spawnParticle(world, new ObsidianTearFX(world, x, y, z));
	}

	public static EntityFX spawnTrialOmen(World world, double x, double y, double z) {
		return spawnParticle(world, SpriteFX.createEffect(world, x, y, z, "trial_omen"));
	}

	public static EntityFX spawnTrialSpawnerDetection(World world, double x, double y, double z, boolean ominous) {
		return spawnParticle(world, SpriteFX.createDetection(world, x, y, z, ominous));
	}

	/**
	 * Flies to the given position, from the offset.
	 */
	public static EntityFX spawnVaultConnection(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		return spawnParticle(world, new VaultConnectionFX(world, x, y, z, offsetX, offsetY, offsetZ));
	}

	/**
	 * Spawns a particle by its name, which can be used for {@link World#spawnParticle} and the one of the server too.
	 */
	public static void spawnNamed(World world, String name, double x, double y, double z) {
		switch (name) {
			case NamedParticles.PAUSE_GROWTH -> spawnParticle(world, SpriteFX.createGrowth(world, x, y, z, false));
			case NamedParticles.RESET_GROWTH -> spawnParticle(world, SpriteFX.createGrowth(world, x, y, z, true));
			case NamedParticles.TRIAL_OMEN -> spawnTrialOmen(world, x, y, z);
			case NamedParticles.FREEZING -> spawnParticle(world, new FreezingFX(world, x, y, z));
			case NamedParticles.INFESTED -> spawnParticle(world, SpriteFX.createEffect(world, x, y, z, "infested"));
			case NamedParticles.SMALL_GUST -> spawnParticle(world, new AnimatedFX(world, x, y, z, 0, 0, 0, 12 + rand.nextInt(4), 1.5F, "textures/particles/small_gust.png", 7));
			case NamedParticles.SOUL -> spawnParticle(world, SpriteFX.createSoul(world, x, y, z));
			case NamedParticles.SWEEP_ATTACK -> spawnParticle(world, new SweepAttackFX(world, x, y, z));
			default -> {
			}
		}
	}

	public static EntityFX spawnCherryLeaf(World world, double x, double y, double z) {
		return spawnParticle(world, LeafFX.createCherry(world, x, y, z));
	}

	/**
	 * Lets a leaf fall from a block of leaves every now and then, if there is space below.
	 *
	 * @param texture Without the number at the end
	 * @param first   The first number the textures can have
	 */
	public static void spawnFallingLeaf(World world, int x, int y, int z, Random random, float chance, String texture, int first, int textures, int color) {
		if (!ConfigFunctions.enableFallingLeaves || random.nextFloat() >= chance) {
			return;
		}
		Block below = world.getBlock(x, y - 1, z);
		if (!below.isLeaves(world, x, y - 1, z) && !World.doesBlockHaveSolidTopSurface(world, x, y - 1, z)) {
			spawnParticle(world, LeafFX.create(world, x + random.nextDouble(), y - 0.05D, z + random.nextDouble(), texture + "_" + (first + random.nextInt(textures)), color));
		}
	}

	public static EntityFX spawnSoulFlame(World world, double x, double y, double z, double mX, double mY, double mZ) {
		EntityFX particle = new SoulFlameFX(world, x, y, z, mX, mY, mZ);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSoulFlame(World world, double x, double y, double z) {
		EntityFX particle = new SoulFlameFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSculkSoul(World world, double x, double y, double z) {
		EntityFX particle = new AnimatedFX(world, x, y, z, 0, 0.05D, 0, 32, 1.5F, "textures/particle/sculk_soul.png", 11);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSculkChargePop(World world, double x, double y, double z, double mX, double mY, double mZ) {
		EntityFX particle = new AnimatedFX(world, x, y, z, mX, mY, mZ, 6 + rand.nextInt(4), 1.0F, "textures/particle/sculk_charge_pop.png", 4);
		return spawnParticle(world, particle);
	}

	/**
	 * Shows a charge that is on a sculk block.
	 *
	 * @param count The more charge the more particles
	 * @param faces A bit for each side of a sculk vein, or 0 for a full block
	 */
	public static void spawnSculkCharge(World world, int x, int y, int z, int count, int faces) {
		if (rand.nextFloat() < 0.3F + count * 0.1F) {
			world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk.charge", 0.15F + 0.02F * count * count * rand.nextFloat(), 0.4F + 0.3F * count * rand.nextFloat(), false);
		}
		for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
			if (faces != 0 && (faces & 1 << dir.ordinal()) == 0) {
				continue;
			}
			double distance = faces != 0 ? 0.35D : dir.offsetY != 0 ? 0.65D : 0.57D;
			float angle = dir == (faces != 0 ? ForgeDirection.UP : ForgeDirection.DOWN) ? (float) Math.PI : 0;
			int particles = rand.nextInt(count + 1);
			for (int i = 0; i < particles; i++) {
				double posX = x + 0.5D + (dir.offsetX == 0 ? rand.nextDouble() - 0.5D : dir.offsetX * distance);
				double posY = y + 0.5D + (dir.offsetY == 0 ? rand.nextDouble() - 0.5D : dir.offsetY * distance);
				double posZ = z + 0.5D + (dir.offsetZ == 0 ? rand.nextDouble() - 0.5D : dir.offsetZ * distance);
				AnimatedFX particle = new AnimatedFX(world, posX, posY, posZ, dir.offsetX == 0 ? rand.nextDouble() * 0.01D - 0.005D : 0, dir.offsetY == 0 ? rand.nextDouble() * 0.01D - 0.005D : 0,
						dir.offsetZ == 0 ? rand.nextDouble() * 0.01D - 0.005D : 0, 8 + rand.nextInt(12), 1.5F + rand.nextFloat() * 1.5F, "textures/particles/sculk_charge.png", 7);
				particle.particleAngle = particle.prevParticleAngle = angle;
				spawnParticle(world, particle);
			}
		}
	}

	/**
	 * Shows that a charge was used up.
	 */
	public static void spawnSculkDischarge(World world, int x, int y, int z) {
		world.playSound(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":block.sculk.charge", 1.0F, 1.0F, false);
		boolean fullBlock = world.getBlock(x, y, z).renderAsNormalBlock();
		double spread = fullBlock ? 0.45D : 0.25D;
		for (int i = 0; i < (fullBlock ? 40 : 20); i++) {
			double offsetX = rand.nextDouble() * 2 - 1;
			double offsetY = rand.nextDouble() * 2 - 1;
			double offsetZ = rand.nextDouble() * 2 - 1;
			spawnSculkChargePop(world, x + 0.5D + offsetX * spread, y + 0.5D + offsetY * spread, z + 0.5D + offsetZ * spread, offsetX * 0.07D, offsetY * 0.07D, offsetZ * 0.07D);
		}
	}

	public static EntityFX spawnVibration(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int travelTime) {
		EntityFX particle = new VibrationFX(world, x, y, z, targetX, targetY, targetZ, travelTime);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnShriek(World world, double x, double y, double z, int delay) {
		EntityFX particle = new ShriekFX(world, x, y, z, delay);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSonicBoom(World world, double x, double y, double z) {
		EntityFX particle = new AnimatedFX(world, x, y, z, 0, 0, 0, 16, 15, "textures/particles/sonic_boom.png", 16);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnSculkToRedstoneDust(World world, double x, double y, double z, double speedY) {
		EntityFX particle = new DustTransitionFX(world, x, y, z, speedY, 0x39D6E0, 0xFF0000);
		return spawnParticle(world, particle);
	}

	/**
	 * Flies to the given position, from the offset.
	 */
	public static EntityFX spawnNautilus(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		EntityFX particle = new NautilusFX(world, x, y, z, offsetX, offsetY, offsetZ);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnOminousTrail(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		return spawnParticle(world, new OminousTrailFX(world, x, y, z, offsetX, offsetY, offsetZ));
	}

	public static EntityFX spawnElectricSpark(World world, double x, double y, double z, double mX, double mY, double mZ) {
		EntityFX particle = new AnimatedFX(world, x, y, z, mX, mY, mZ, 2 + rand.nextInt(6), 0.75F, "textures/particle/spark.png", 8);
		particle.setRBGColorF(1.0F, 0.9F, 1.0F);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnCopperFlame(World world, double x, double y, double z) {
		EntityFX particle = new SoulFlameFX(world, x, y, z, 0, 0, 0, "textures/particles/copper_fire_flame.png");
		return spawnParticle(world, particle);
	}

	/**
	 * A flame of the normal size, but half as big.
	 */
	public static EntityFX spawnSmallFlame(World world, double x, double y, double z) {
		return spawnSmallFlame(world, x, y, z, 0, 0, 0);
	}

	public static EntityFX spawnSmallFlame(World world, double x, double y, double z, double mX, double mY, double mZ) {
		EntityFX particle = new EntityFlameFX(world, x, y, z, mX, mY, mZ);
		particle.multipleParticleScaleBy(0.5F);
		return spawnParticle(world, particle);
	}

	/**
	 * The smoke of a campfire.
	 *
	 * @param signal If it rises high because there is a hay bale below
	 */
	public static EntityFX spawnCampfireSmoke(World world, double x, double y, double z, boolean signal) {
		return spawnParticle(world, new CampfireSmokeFX(world, x, y, z, signal));
	}

	public static EntityFX spawnBubbleColumnUp(World world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
		EntityFX particle = new BubbleColumnFX(world, x, y, z, xSpeed, ySpeed, zSpeed);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnWaterCurrentDown(World world, double x, double y, double z) {
		EntityFX particle = new WaterCurrentDownFX(world, x, y, z);
		return spawnParticle(world, particle);
	}

	public static EntityFX spawnGlow(World world, double x, double y, double z) {
		return spawnParticle(world, new GlowSquidFX(world, x, y, z));
	}

	/**
	 * A cloud that leaves the squid between its tentacles.
	 */
	public static void spawnSquidInk(EntityLivingBase squid, float pitch, int color) {
		Random rand = squid.getRNG();
		Vec3 start = rotateLikeSquid(squid, pitch, 0, -1, 0);
		for (int i = 0; i < SQUID_INK_PARTICLES; i++) {
			Vec3 direction = rotateLikeSquid(squid, pitch, rand.nextFloat() * 0.6D - 0.3D, -1, rand.nextFloat() * 0.6D - 0.3D);
			double speed = ((squid.isChild() ? 0.1D : 0.3D) + rand.nextFloat() * 2) * 0.1D;
			spawnParticle(squid.worldObj, new SquidInkFX(squid.worldObj, squid.posX + start.xCoord, squid.boundingBox.minY + start.yCoord + 0.5D, squid.posZ + start.zCoord,
					direction.xCoord * speed, direction.yCoord * speed, direction.zCoord * speed, color));
		}
	}

	private static Vec3 rotateLikeSquid(EntityLivingBase squid, float pitch, double x, double y, double z) {
		Vec3 vector = Vec3.createVectorHelper(x, y, z);
		vector.rotateAroundX(pitch * (float) Math.PI / 180);
		vector.rotateAroundY(-squid.prevRenderYawOffset * (float) Math.PI / 180);
		return vector;
	}

	public static EntityFX spawnDolphinTrail(World world, double x, double y, double z) {
		return spawnParticle(world, new DolphinFX(world, x, y, z));
	}

	public static EntityFX spawnFirefly(World world, double x, double y, double z) {
		return spawnParticle(world, new FireflyFX(world, x, y, z));
	}

	/**
	 * Shows that an eyeblossom has opened or closed.
	 */
	public static EntityFX spawnEyeblossomTrail(World world, double x, double y, double z, int color) {
		double duration = 0.5D + rand.nextDouble();
		double targetX = x + (rand.nextDouble() - 0.5D) * duration;
		double targetY = y + (rand.nextDouble() + 1.0D) * duration;
		double targetZ = z + (rand.nextDouble() - 0.5D) * duration;
		return spawnParticle(world, new TrailFX(world, x, y, z, targetX, targetY, targetZ, color, (int) (20 * duration)));
	}

	public static EntityFX spawnTrail(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int color, int time) {
		return spawnParticle(world, new TrailFX(world, x, y, z, targetX, targetY, targetZ, color, time));
	}

	public static EntityFX spawnFallingSpore(World world, double x, double y, double z) {
		return spawnParticle(world, new SporeFX(world, x, y, z, 0, 0.005F, (int) (64 / (rand.nextFloat() * 0.8D + 0.1D))));
	}

	public static EntityFX spawnFloatingSpore(World world, double x, double y, double z) {
		return spawnParticle(world, new SporeFX(world, x, y, z, -0.01D, 0.001F, MathHelper.getRandomIntegerInRange(rand, 500, 1000)));
	}

	public static EntityFX spawnGeyser(World world, double x, double y, double z, int waterHeight) {
		return spawnParticle(world, new GeyserFX(world, x, y, z, waterHeight));
	}

	public static EntityFX spawnNoxiousGas(World world, double x, double y, double z) {
		return spawnParticle(world, new NoxiousGasFX(world, x, y, z));
	}

	public static EntityFX spawnTotemParticle(World world, double x, double y, double z, double mX, double mY, double mZ) {
		return spawnParticle(world, new TotemFX(world, x, y, z, mX, mY, mZ));
	}

	/**
	 * A burst of wind.
	 */
	public static EntityFX spawnGustEmitter(World world, double x, double y, double z, boolean large) {
		return spawnParticle(world, large ? new GustEmitterFX(world, x, y, z, 3, 7, 0) : new GustEmitterFX(world, x, y, z, 1, 3, 2));
	}

	/**
	 * A pillar and a ring of dust above a block.
	 */
	public static void spawnSmashDust(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		int setting = Minecraft.getMinecraft().gameSettings.particleSetting;
		if (block.getMaterial() == Material.air || setting == 2) {
			return;
		}
		int meta = world.getBlockMetadata(x, y, z);
		int count = setting == 0 ? 250 : 125;
		for (int i = 0; i < count * 3; i++) {
			boolean ring = i >= count;
			double particleX = x + 0.5D + rand.nextGaussian() / 2 + (ring ? SMASH_RADIUS * Math.cos(i) : 0);
			double particleZ = z + 0.5D + rand.nextGaussian() / 2 + (ring ? SMASH_RADIUS * Math.sin(i) : 0);
			spawnParticle(world, new DustPillarFX(world, particleX, y + 1, particleZ, rand.nextGaussian() * (ring ? 0.05D : 0.2D), block, meta));
		}
	}

	public static EntityFX spawnGust(World world, double x, double y, double z) {
		return spawnParticle(world, new AnimatedFX(world, x, y, z, 0, 0, 0, 12 + rand.nextInt(4), 10, "textures/particles/gust.png", 12));
	}

	protected static EntityFX spawnParticle(World world, EntityFX entityFX) {
		if (world.isRemote) {
			Minecraft.getMinecraft().effectRenderer.addEffect(entityFX);
			return entityFX;
		}
		return null;
	}
}
