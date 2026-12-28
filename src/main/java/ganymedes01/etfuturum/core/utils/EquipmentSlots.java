package ganymedes01.etfuturum.core.utils;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/**
 * The slots of getEquipmentInSlot.
 */
public final class EquipmentSlots {

	public static final int NONE = -1;
	public static final int HAND = 0;
	public static final int HEAD = 4;

	private static final int ARMOR_TYPES = 4;

	private EquipmentSlots() {
	}

	/**
	 * Unlike EntityLiving.getArmorPosition it knows what is worn but isn't an armor, such as elytra.
	 *
	 * @return The slot for the armor, or NONE
	 */
	public static int getArmorSlot(ItemStack stack, EntityLivingBase wearer) {
		Item item = stack.getItem();
		if (item instanceof ItemArmor armor && armor.armorType < ARMOR_TYPES) {
			return HEAD - armor.armorType;
		}
		if (item == Items.skull || item == Item.getItemFromBlock(Blocks.pumpkin)) {
			return HEAD;
		}
		for (int type = 0; type < ARMOR_TYPES; type++) {
			if (item.isValidArmor(stack, type, wearer)) {
				return HEAD - type;
			}
		}
		return NONE;
	}
}
