package ganymedes01.etfuturum.items.equipment;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModMaterials;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ItemCopperArmour extends ItemArmor {

	private static final String[] NAMES = {"copper_helmet", "copper_chestplate", "copper_leggings", "copper_boots"};
	private static final int LEGGINGS = 2;

	public ItemCopperArmour(int type) {
		super(ModMaterials.COPPER_ARMOUR, 0, type);
		setUnlocalizedName(Utils.getUnlocalisedName(NAMES[type]));
		setTextureName(NAMES[type]);
		setCreativeTab(EtFuturum.creativeTabItems);
	}

	@Override
	public boolean getIsRepairable(ItemStack stack, ItemStack material) {
		return EtFuturum.hasDictTag(material, "ingotCopper");
	}

	@Override
	public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
		return "textures/models/armor/copper_layer_" + (armorType == LEGGINGS ? 2 : 1) + ".png";
	}
}
