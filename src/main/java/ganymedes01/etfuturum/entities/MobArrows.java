package ganymedes01.etfuturum.entities;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;

public final class MobArrows {

	private MobArrows() {
	}

	/**
	 * Gives the arrow the damage of arrows from skeletons, and what the enchantments of the bow add.
	 *
	 * @param power How far the bow was drawn, from 0 to 1
	 */
	public static void applyBow(EntityArrow arrow, EntityLivingBase shooter, float power) {
		ItemStack bow = shooter.getHeldItem();
		double damage = power * 2 + shooter.getRNG().nextGaussian() * 0.25D + shooter.worldObj.difficultySetting.getDifficultyId() * 0.11F;
		int powerLevel = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, bow);
		if (powerLevel > 0) {
			damage += powerLevel * 0.5D + 0.5D;
		}
		arrow.setDamage(damage);
		int punchLevel = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, bow);
		if (punchLevel > 0) {
			arrow.setKnockbackStrength(punchLevel);
		}
		if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, bow) > 0) {
			arrow.setFire(100);
		}
	}
}
