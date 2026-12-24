package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.entity.EntityLivingBase;

/**
 * Moving in water is as fast as on land.
 */
public class DepthStrider extends Enchantment {

	private static final float FULL_LEVEL = 3;

	public DepthStrider() {
		super(ConfigEnchantsPotions.depthStriderID, 2, EnumEnchantmentType.armor_feet);
		setName("waterWalker");
		Enchantment.addToBookList(this);
	}

	/**
	 * @return From 0, as slow as usual, to 1, as fast as on land
	 */
	public static float getEfficiency(EntityLivingBase entity) {
		if (ModEnchantments.depthStrider == null) {
			return 0;
		}
		int level = EnchantmentHelper.getEnchantmentLevel(ModEnchantments.depthStrider.effectId, entity.getEquipmentInSlot(1));
		float efficiency = Math.min(level, FULL_LEVEL) / FULL_LEVEL;
		return entity.onGround ? efficiency : efficiency / 2;
	}

	@Override
	public int getMinEnchantability(int level) {
		return level * 10;
	}

	@Override
	public int getMaxEnchantability(int level) {
		return getMinEnchantability(level) + 15;
	}

	@Override
	public int getMaxLevel() {
		return 3;
	}

	@Override
	public boolean canApplyTogether(Enchantment other) {
		return super.canApplyTogether(other) && other != ModEnchantments.frostWalker;
	}
}
