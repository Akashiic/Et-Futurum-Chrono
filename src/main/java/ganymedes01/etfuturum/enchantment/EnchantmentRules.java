package ganymedes01.etfuturum.enchantment;

import ganymedes01.etfuturum.items.ItemMace;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.enchantment.EnchantmentFireAspect;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.enchantment.EnchantmentThorns;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

/**
 * How the enchantments of 1.7.10 and the repair of tools work in newer versions.
 */
public final class EnchantmentRules {

	private static final int CHESTPLATE = 1;
	/** How many levels above the lowest one most enchantments still appear. */
	private static final int RANGE = 50;
	/** The same for each type of protection. */
	private static final int[] PROTECTION_RANGES = {11, 8, 6, 8, 6};

	private EnchantmentRules() {
	}

	/**
	 * @param original What it is in 1.7.10
	 * @return Up to which level of the enchanting table the level of the enchantment appears
	 */
	public static int getMaxCost(Enchantment enchantment, int level, int original) {
		if (enchantment.getClass() == EnchantmentProtection.class) {
			return enchantment.getMinEnchantability(level) + PROTECTION_RANGES[((EnchantmentProtection) enchantment).protectionType];
		}
		if (enchantment == Enchantment.thorns || enchantment == Enchantment.knockback || enchantment == Enchantment.fireAspect
				|| enchantment == Enchantment.looting || enchantment == Enchantment.efficiency || enchantment == Enchantment.silkTouch
				|| enchantment == Enchantment.unbreaking || enchantment == Enchantment.fortune
				|| enchantment == Enchantment.field_151370_z/*luckOfTheSea*/ || enchantment == Enchantment.field_151369_A/*lure*/) {
			return enchantment.getMinEnchantability(level) + RANGE;
		}
		return original;
	}

	/**
	 * @return If the enchanting table does not give the enchantment to the item, although an anvil does
	 */
	public static boolean isOnlyFromBooks(Enchantment enchantment, ItemStack stack) {
		Item item = stack.getItem();
		if (enchantment instanceof EnchantmentDamage) {
			return item instanceof ItemAxe || item instanceof ItemMace;
		}
		if (enchantment instanceof EnchantmentFireAspect) {
			return item instanceof ItemMace;
		}
		return enchantment instanceof EnchantmentThorns && item instanceof ItemArmor armor && armor.armorType != CHESTPLATE;
	}

	/**
	 * @return If it is one of the other kinds of planks or stones that repair tools too
	 */
	public static boolean isRepairable(ToolMaterial material, ItemStack repair) {
		String ore = material == ToolMaterial.WOOD ? "plankWood" : material == ToolMaterial.STONE ? "cobblestone" : null;
		if (ore != null && repair != null && repair.getItem() != null) {
			for (int id : OreDictionary.getOreIDs(repair)) {
				if (OreDictionary.getOreName(id).equals(ore)) {
					return true;
				}
			}
		}
		return false;
	}
}
