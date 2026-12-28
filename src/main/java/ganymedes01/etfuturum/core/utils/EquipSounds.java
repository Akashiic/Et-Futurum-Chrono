package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.items.equipment.ItemCopperArmour;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import java.util.Locale;
import java.util.Set;

/**
 * The sounds of armor that is put on.
 */
public final class EquipSounds {

	private EquipSounds() {
	}

	/**
	 * @return The sound for what is worn now, or null if it is still the same or silent. Damage makes no difference.
	 */
	public static String getSound(ItemStack last, ItemStack current) {
		if (current == null || last != null && last.getItem() == current.getItem() && ItemStack.areItemStackTagsEqual(last, current)) {
			return null;
		}
		String name = getName(current);
		return name == null ? null : Reference.MCAssetVer + ":item.armor.equip_" + name;
	}

	private static String getName(ItemStack armor) {
		String name = armor.getUnlocalizedName().toLowerCase(Locale.ROOT);
		if (EtFuturum.stringListContainsPhrase(ConfigSounds.newArmorEquipCustomRulesNone, name)) {
			return null;
		}
		if (matches(name, "chain", ConfigSounds.newArmorEquipCustomRulesChain)) {
			return "chain";
		}
		if (matches(name, "diamond", ConfigSounds.newArmorEquipCustomRulesDiamond)) {
			return "diamond";
		}
		if (armor.getItem() instanceof ItemCopperArmour || EtFuturum.stringListContainsPhrase(ConfigSounds.newArmorEquipCustomRulesCopper, name)) {
			return "copper";
		}
		if (matches(name, "gold", ConfigSounds.newArmorEquipCustomRulesGold)) {
			return "gold";
		}
		if (matches(name, "iron", ConfigSounds.newArmorEquipCustomRulesIron)) {
			return "iron";
		}
		if (matches(name, "leather", ConfigSounds.newArmorEquipCustomRulesLeather)) {
			return "leather";
		}
		if (matches(name, "netherite", ConfigSounds.newArmorEquipCustomRulesNetherite)) {
			return "netherite";
		}
		if (matches(name, "elytra", ConfigSounds.newArmorEquipCustomRulesElytra)) {
			return "elytra";
		}
		if (matches(name, "turtle", ConfigSounds.newArmorEquipCustomRulesTurtle)) {
			return "turtle";
		}
		return armor.getItem() instanceof ItemArmor || EtFuturum.stringListContainsPhrase(ConfigSounds.newArmorEquipCustomRulesGeneric, name) ? "generic" : null;
	}

	private static boolean matches(String name, String material, Set<String> customRules) {
		return name.contains(material) || EtFuturum.stringListContainsPhrase(customRules, name);
	}
}
