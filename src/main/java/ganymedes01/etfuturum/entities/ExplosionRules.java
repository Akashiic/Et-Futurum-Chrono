package ganymedes01.etfuturum.entities;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

/**
 * What explosions do to entities in newer versions.
 */
public final class ExplosionRules {

	private static final double DAMAGE = 7;
	private static final double KNOCKBACK_RESISTANCE = 0.15D;

	private ExplosionRules() {
	}

	/**
	 * @param distance From 0 in the middle to 1 where the explosion ends
	 * @param exposure How much of the entity isn't behind blocks, from 0 to 1
	 * @param reach    Twice the size of the explosion
	 */
	public static float getDamage(double distance, double exposure, float reach) {
		double power = (1 - distance) * exposure;
		return (float) ((power * power + power) / 2 * DAMAGE * reach + 1);
	}

	/**
	 * Only blocks that can be collided with protect from an explosion, and not grass or flowers.
	 */
	public static float getExposure(World world, Vec3 center, AxisAlignedBB box) {
		double stepX = 1 / ((box.maxX - box.minX) * 2 + 1);
		double stepY = 1 / ((box.maxY - box.minY) * 2 + 1);
		double stepZ = 1 / ((box.maxZ - box.minZ) * 2 + 1);
		if (!(stepX > 0 && stepY > 0 && stepZ > 0)) {
			return 0;
		}
		double offsetX = (1 - Math.floor(1 / stepX) * stepX) / 2;
		double offsetZ = (1 - Math.floor(1 / stepZ) * stepZ) / 2;
		int seen = 0;
		int count = 0;
		for (double x = 0; x <= 1; x += stepX) {
			for (double y = 0; y <= 1; y += stepY) {
				for (double z = 0; z <= 1; z += stepZ) {
					Vec3 from = Vec3.createVectorHelper(box.minX + (box.maxX - box.minX) * x + offsetX, box.minY + (box.maxY - box.minY) * y, box.minZ + (box.maxZ - box.minZ) * z + offsetZ);
					Vec3 to = Vec3.createVectorHelper(center.xCoord, center.yCoord, center.zCoord);
					if (world.func_147447_a/*rayTraceBlocks*/(from, to, false, true, false) == null) {
						seen++;
					}
					count++;
				}
			}
		}
		return (float) seen / count;
	}

	/**
	 * @return How much of the push of an explosion the entity takes, from 0 to 1
	 */
	public static double getPush(Entity entity) {
		if (entity.ridingEntity != null || entity instanceof EntityPlayer player && player.capabilities.isCreativeMode && player.capabilities.isFlying) {
			return 0;
		}
		if (!(entity instanceof EntityLivingBase living)) {
			return 1;
		}
		int protection = 0;
		for (int slot = 1; slot <= 4; slot++) {
			ItemStack armor = living.getEquipmentInSlot(slot);
			if (armor != null) {
				protection += EnchantmentHelper.getEnchantmentLevel(Enchantment.blastProtection.effectId, armor);
			}
		}
		return MathHelper.clamp_double(1 - protection * KNOCKBACK_RESISTANCE, 0, 1);
	}

	public static boolean isIgnoredBy(Entity entity, Explosion explosion, World world) {
		boolean griefing = world.getGameRules().getGameRuleBooleanValue("mobGriefing");
		if (entity instanceof EntityItem) {
			return !griefing && !explosion.isSmoking;
		}
		if (entity instanceof EntityArmourStand) {
			return !griefing && !explosion.isSmoking || entity.isInvisible();
		}
		if (entity instanceof EntityHanging) {
			return explosion.exploder != null && explosion.exploder.isInWater() || !griefing && !explosion.isSmoking;
		}
		if (entity instanceof EntityBoat || entity instanceof EntityMinecart || entity instanceof EntityNewBoat) {
			EntityLivingBase source = explosion.getExplosivePlacedBy();
			return !griefing && source != null && !(source instanceof EntityPlayer);
		}
		return false;
	}
}
