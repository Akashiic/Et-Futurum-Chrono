package ganymedes01.etfuturum.mixins.early.enchantments;

import ganymedes01.etfuturum.enchantment.EnchantmentRules;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Hoes are tools like the others.
 */
@Mixin(ItemHoe.class)
public class MixinItemHoe extends Item {

	@Shadow
	protected ToolMaterial theToolMaterial;

	@Override
	public int getItemEnchantability() {
		return theToolMaterial.getEnchantability();
	}

	@Override
	public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
		stack.damageItem(2, attacker);
		return true;
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack repair) {
		ItemStack material = theToolMaterial.getRepairItemStack();
		return material != null && OreDictionary.itemMatches(material, repair, false) || EnchantmentRules.isRepairable(theToolMaterial, repair) || super.getIsRepairable(stack, repair);
	}
}
