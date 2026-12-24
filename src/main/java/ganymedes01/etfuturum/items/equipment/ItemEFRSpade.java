package ganymedes01.etfuturum.items.equipment;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

public class ItemEFRSpade extends ItemSpade {

	private final String repairOre;

	public ItemEFRSpade(ToolMaterial material, int durabilityOverride) {
		this(material, durabilityOverride, "netherite_spade", "netherite_shovel", "ingotNetherite");
	}

	public ItemEFRSpade(ToolMaterial material, int durabilityOverride, String name, String texture, String repairOre) {
		super(material);
		this.repairOre = repairOre;
		this.setMaxDamage(durabilityOverride > -1 ? durabilityOverride : material.getMaxUses());
		this.setUnlocalizedName(Utils.getUnlocalisedName(name));
		this.setTextureName(texture);
		this.setCreativeTab(EtFuturum.creativeTabItems);
	}

	@Override
	public boolean getIsRepairable(ItemStack par1ItemStack, ItemStack par2ItemStack) {
		return EtFuturum.hasDictTag(par2ItemStack, repairOre) || super.getIsRepairable(par1ItemStack, par2ItemStack);
	}
}
