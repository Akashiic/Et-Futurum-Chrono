package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class SwiftSneak extends Enchantment {

	public SwiftSneak() {
		super(ConfigEnchantsPotions.swiftSneakID, 1, EnumEnchantmentType.armor_legs);
		Enchantment.addToBookList(this);
		setName("swift_sneak");
	}

	@Override
	public int getMinEnchantability(int enchantmentLevel) {
		return enchantmentLevel * 25;
	}

	@Override
	public int getMaxEnchantability(int enchantmentLevel) {
		return this.getMinEnchantability(enchantmentLevel) + 50;
	}

	@Override
	public int getMaxLevel() {
		return 3;
	}

	/**
	 * No enchanting table gives it, not even to books.
	 */
	@Override
	public boolean canApplyAtEnchantingTable(ItemStack stack) {
		return false;
	}

	/**
	 * Books from the enchanting table never have it, only those that are found or bought.
	 */
	@Override
	public boolean isAllowedOnBooks() {
		return false;
	}
}
