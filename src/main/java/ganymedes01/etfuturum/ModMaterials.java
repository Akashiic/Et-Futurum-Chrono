package ganymedes01.etfuturum;

import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.util.EnumHelper;

public class ModMaterials {
	public static final ItemArmor.ArmorMaterial NETHERITE_ARMOUR = EnumHelper.addArmorMaterial("Netherite_Armour", ConfigBlocksItems.netheriteArmourDurabilityFactor, new int[]{ConfigBlocksItems.netheriteHelmetProtection, ConfigBlocksItems.netheriteChestplateProtection, ConfigBlocksItems.netheriteLeggingsProtection, ConfigBlocksItems.netheriteBootsProtection}, ConfigBlocksItems.netheriteEnchantability);
	public static final Item.ToolMaterial NETHERITE_TOOL = EnumHelper.addToolMaterial("Netherite_Tool", ConfigBlocksItems.netheriteHarvestLevel, ConfigBlocksItems.netheriteToolDurability, ConfigBlocksItems.netheriteSpeed, ConfigBlocksItems.netheriteDamageBase, ConfigBlocksItems.netheriteEnchantability);
	/** The multiplier of its durability is 25, like in newer versions. */
	public static final ItemArmor.ArmorMaterial TURTLE_ARMOUR = EnumHelper.addArmorMaterial("Turtle_Armour", 25, new int[]{2, 6, 5, 2}, 9);

	public static final ItemArmor.ArmorMaterial COPPER_ARMOUR = EnumHelper.addArmorMaterial("Copper_Armour", 11, new int[]{2, 4, 3, 1}, 8);
	public static final Item.ToolMaterial COPPER_TOOL = EnumHelper.addToolMaterial("Copper_Tool", 1, 190, 5, 1, 13);

	static {
		ModMaterials.NETHERITE_TOOL.setRepairItem(new ItemStack(ModItems.NETHERITE_INGOT.get()));
		ModMaterials.NETHERITE_ARMOUR.customCraftingMaterial = ModItems.NETHERITE_INGOT.get();
	}
}
