package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockBerryBush;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWeb;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * How falls hurt in newer versions.
 */
public final class FallRules {

	/** The distance is added up as floats, so three blocks can be a bit less than that. */
	private static final float ROUNDING = 0.001F;
	private static final float SAFE_DISTANCE = 3;
	private static final float HONEY_DAMAGE = 0.2F;
	/** Width * width * height of the biggest animals that don't trample farmland. */
	private static final float MAX_CAREFUL_SIZE = 0.512F;
	/** Farmland and paths are one pixel lower than dirt. */
	private static final double PATH_HEIGHT = 0.9375D;

	private FallRules() {
	}

	public static boolean isImmune(Entity mob) {
		return mob instanceof EntityIronGolem || mob instanceof EntitySnowman || mob instanceof EntityBat || mob instanceof EntityBlaze || mob instanceof EntityGhast
				|| mob instanceof EntityChicken || mob instanceof EntityMagmaCube || mob instanceof EntityOcelot || mob instanceof EntityWither || mob instanceof EntityShulker
				|| mob instanceof EntityAllay || mob instanceof EntityBee || mob instanceof EntityHappyGhast || mob instanceof EntityPhantom || mob instanceof EntityParrot
				|| mob instanceof EntityBreeze || mob instanceof EntityCopperGolem;
	}

	/**
	 * @param distance Without what is safe to fall, for example because of a jump boost
	 */
	public static int getDamage(EntityLivingBase entity, float distance) {
		return MathHelper.floor_float((distance + ROUNDING) * getDamageMultiplier(getBlockBelow(entity)));
	}

	/**
	 * Riders fall as far as their mounts, but without strong legs like theirs.
	 */
	public static void hurtRider(Entity rider, float distance) {
		if (rider instanceof EntityLivingBase) {
			int damage = getRiderDamage((EntityLivingBase) rider, distance);
			if (damage > 0) {
				rider.attackEntityFrom(DamageSource.fall, damage);
			}
		}
	}

	public static int getRiderDamage(EntityLivingBase rider, float distance) {
		PotionEffect boost = rider.getActivePotionEffect(Potion.jump);
		return getDamage(rider, distance - SAFE_DISTANCE - (boost == null ? 0 : boost.getAmplifier() + 1));
	}

	public static int getDamage(float distance, float multiplier) {
		return MathHelper.floor_float((distance + ROUNDING - SAFE_DISTANCE) * multiplier);
	}

	private static float getDamageMultiplier(Block ground) {
		if (ground == Blocks.hay_block && ConfigFunctions.enableHayBaleFalls) {
			return ConfigFunctions.hayBaleReducePercent / 100F;
		}
		return ground == ModBlocks.HONEY_BLOCK.get() ? HONEY_DAMAGE : 1;
	}

	private static Block getBlockBelow(Entity entity) {
		return entity.worldObj.getBlock(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posY - 0.2D - entity.yOffset), MathHelper.floor_double(entity.posZ));
	}

	/**
	 * Cobwebs, berry bushes and everything that can be climbed stop a fall, no matter how fast it is.
	 *
	 * @param distance How far it fell in this tick
	 */
	public static boolean fellThroughSoftBlock(EntityLivingBase entity, double distance) {
		int x = MathHelper.floor_double(entity.posX);
		int z = MathHelper.floor_double(entity.posZ);
		int minY = MathHelper.floor_double(entity.boundingBox.minY);
		int maxY = MathHelper.floor_double(entity.boundingBox.minY + distance);
		for (int y = minY; y <= maxY; y++) {
			Block block = entity.worldObj.getBlock(x, y, z);
			if (block instanceof BlockWeb || block instanceof BlockBerryBush || block.isLadder(entity.worldObj, x, y, z, entity)) {
				return true;
			}
		}
		return false;
	}

	public static boolean isTooSmallToTrample(Entity entity) {
		return entity.width * entity.width * entity.height <= MAX_CAREFUL_SIZE;
	}

	/**
	 * To call after farmland or a path became a full block, or who stands on it would sink into it.
	 */
	public static void pushUp(World world, int x, int y, int z) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x, y + PATH_HEIGHT, z, x + 1, y + 1, z + 1);
		for (Entity entity : (List<Entity>) world.getEntitiesWithinAABBExcludingEntity(null, box)) {
			pushUp(entity, y);
		}
	}

	public static void pushUp(Entity entity, int y) {
		double bottom = entity.boundingBox.minY;
		if (bottom >= y + PATH_HEIGHT - 0.01D && bottom < y + 1) {
			entity.setPosition(entity.posX, entity.posY + y + 1 - bottom, entity.posZ);
		}
	}
}
