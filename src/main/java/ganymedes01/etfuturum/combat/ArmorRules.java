package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.items.ItemHorseArmor;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import ganymedes01.etfuturum.items.equipment.ItemEFRArmour;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

/**
 * What the armor of the newest version does besides its armor points.
 */
public final class ArmorRules {

	private static final int ARMOR_SLOTS = 4;
	private static final int DIAMOND_HORSE_ARMOR = 3;
	private static final int DIAMOND_TOUGHNESS = 2;
	private static final int NETHERITE_TOUGHNESS = 3;
	private static final double NETHERITE_KNOCKBACK_RESISTANCE = 0.1D;

	private ArmorRules() {
	}

	/**
	 * @return How much of the armor stays against strong hits
	 */
	public static int getToughness(ItemStack stack) {
		Item item = stack.getItem();
		if (isNetherite(stack)) {
			return NETHERITE_TOUGHNESS;
		}
		boolean isDiamond = item instanceof ItemArmor armor && armor.getArmorMaterial() == ItemArmor.ArmorMaterial.DIAMOND && Items.diamond_helmet.getClass() == item.getClass() || item == Items.diamond_horse_armor
				|| item instanceof ItemNautilusArmor && ItemNautilusArmor.Tier.byId(stack.getItemDamage()) == ItemNautilusArmor.Tier.DIAMOND;
		return isDiamond ? DIAMOND_TOUGHNESS : 0;
	}

	public static double getKnockbackResistance(ItemStack stack) {
		return isNetherite(stack) ? NETHERITE_KNOCKBACK_RESISTANCE : 0;
	}

	/**
	 * @return The toughness of everything that an entity wears
	 */
	public static int getToughness(EntityLivingBase entity) {
		if (entity instanceof EntityHorse horse) {
			int armor = horse.func_110241_cb/*getHorseArmorIndex*/();
			return armor == DIAMOND_HORSE_ARMOR ? DIAMOND_TOUGHNESS : ItemHorseArmor.Type.fromIndex(armor) == ItemHorseArmor.Type.NETHERITE ? NETHERITE_TOUGHNESS : 0;
		} else if (entity instanceof EntityAbstractNautilus nautilus) {
			ItemNautilusArmor.Tier armor = nautilus.getArmor();
			return armor == ItemNautilusArmor.Tier.NETHERITE ? NETHERITE_TOUGHNESS : armor == ItemNautilusArmor.Tier.DIAMOND ? DIAMOND_TOUGHNESS : 0;
		}
		int toughness = 0;
		for (int slot = 1; slot <= ARMOR_SLOTS; slot++) {
			ItemStack stack = entity.getEquipmentInSlot(slot);
			if (stack != null && stack.getItem() instanceof ItemArmor) {
				toughness += getToughness(stack);
			}
		}
		return toughness;
	}

	/**
	 * @return The knockback resistance of the armor that an entity wears. The one of armor for animals is an attribute already.
	 */
	public static double getKnockbackResistance(EntityLivingBase entity) {
		double resistance = 0;
		for (int slot = 1; slot <= ARMOR_SLOTS; slot++) {
			ItemStack stack = entity.getEquipmentInSlot(slot);
			if (stack != null && stack.getItem() instanceof ItemArmor) {
				resistance += getKnockbackResistance(stack);
			}
		}
		return resistance;
	}

	private static boolean isNetherite(ItemStack stack) {
		Item item = stack.getItem();
		return item instanceof ItemEFRArmour || item instanceof ItemHorseArmor horseArmor && horseArmor.getType() == ItemHorseArmor.Type.NETHERITE
				|| item instanceof ItemNautilusArmor && ItemNautilusArmor.Tier.byId(stack.getItemDamage()) == ItemNautilusArmor.Tier.NETHERITE;
	}

	/**
	 * @return The armor points of armor for animals, or 0
	 */
	public static int getAnimalArmor(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof ItemHorseArmor horseArmor) {
			return horseArmor.getType().protection;
		} else if (item instanceof ItemNautilusArmor) {
			return ItemNautilusArmor.Tier.byId(stack.getItemDamage()).protection;
		}
		return item == ModItems.WOLF_ARMOR.get() && item != null || item == Items.diamond_horse_armor ? 11 : item == Items.golden_horse_armor ? 7 : item == Items.iron_horse_armor ? 5 : 0;
	}
}
