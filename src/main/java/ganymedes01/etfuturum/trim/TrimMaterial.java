package ganymedes01.etfuturum.trim;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.ModMaterials;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.oredict.OreDictionary;

public enum TrimMaterial {
	AMETHYST("amethyst", "gemAmethyst", EnumChatFormatting.DARK_PURPLE, null),
	COPPER("copper", "ingotCopper", EnumChatFormatting.GOLD, ModMaterials.COPPER_ARMOUR),
	DIAMOND("diamond", "gemDiamond", EnumChatFormatting.AQUA, ArmorMaterial.DIAMOND),
	EMERALD("emerald", "gemEmerald", EnumChatFormatting.DARK_GREEN, null),
	GOLD("gold", "ingotGold", EnumChatFormatting.YELLOW, ArmorMaterial.GOLD),
	IRON("iron", "ingotIron", EnumChatFormatting.WHITE, ArmorMaterial.IRON),
	LAPIS("lapis", "gemLapis", EnumChatFormatting.BLUE, null),
	NETHERITE("netherite", "ingotNetherite", EnumChatFormatting.DARK_GRAY, ModMaterials.NETHERITE_ARMOUR),
	QUARTZ("quartz", "gemQuartz", EnumChatFormatting.WHITE, null),
	REDSTONE("redstone", "dustRedstone", EnumChatFormatting.DARK_RED, null),
	RESIN("resin", null, EnumChatFormatting.GOLD, null);

	public static final TrimMaterial[] VALUES = values();

	public final String name;
	public final EnumChatFormatting color;
	private final String oreName;
	private final ArmorMaterial sameArmor;

	TrimMaterial(String name, String oreName, EnumChatFormatting color, ArmorMaterial sameArmor) {
		this.name = name;
		this.oreName = oreName;
		this.color = color;
		this.sameArmor = sameArmor;
	}

	/**
	 * On armor of the same material the trim has darker colors, to be seen.
	 */
	public boolean isDarkerOn(Item armor) {
		return sameArmor != null && armor instanceof ItemArmor && ((ItemArmor) armor).getArmorMaterial() == sameArmor;
	}

	public boolean hasDarkerColors() {
		return sameArmor != null;
	}

	private boolean matches(ItemStack stack) {
		if (this == RESIN) {
			return ModItems.RESIN_BRICK.isEnabled() && stack.getItem() == ModItems.RESIN_BRICK.get();
		}
		int id = OreDictionary.getOreID(oreName);
		for (int ore : OreDictionary.getOreIDs(stack)) {
			if (ore == id) {
				return true;
			}
		}
		return false;
	}

	public static TrimMaterial byItem(ItemStack stack) {
		for (TrimMaterial material : VALUES) {
			if (material.matches(stack)) {
				return material;
			}
		}
		return null;
	}

	public static TrimMaterial byName(String name) {
		for (TrimMaterial material : VALUES) {
			if (material.name.equals(name)) {
				return material;
			}
		}
		return null;
	}
}
