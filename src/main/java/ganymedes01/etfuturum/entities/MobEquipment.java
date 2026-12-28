package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.combat.ArmorRules;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

import java.util.Random;

/**
 * What monsters wear when they spawn, and what they take from the ground. Before, they took things that were more broken than their own, and
 * knew no weapons other than swords.
 */
public final class MobEquipment {

	private static final int WITHER_SKELETON = 1;
	/** In this version these are gold, chainmail, iron and diamond after leather. */
	private static final int COPPER_TIER = 1;
	private static final int ARMOR_TYPES = 4;
	/** Even the most used piece that drops can be used a few times. */
	private static final int MIN_USES = 3;

	private MobEquipment() {
	}

	/* What they spawn with */

	public static boolean hasCopper() {
		return ModItems.COPPER_HELMET.isEnabled();
	}

	/**
	 * @param slot 1 are the boots
	 * @param tier With copper after leather
	 */
	public static Item getArmor(int slot, int tier) {
		if (tier == COPPER_TIER) {
			ModItems[] copper = {ModItems.COPPER_BOOTS, ModItems.COPPER_LEGGINGS, ModItems.COPPER_CHESTPLATE, ModItems.COPPER_HELMET};
			return slot > 0 && slot <= ARMOR_TYPES ? copper[slot - 1].get() : null;
		}
		return EntityLiving.getArmorItemForSlot(slot, tier > COPPER_TIER ? tier - 1 : tier);
	}

	/**
	 * @return The damage of a piece that drops
	 */
	public static int getDropDamage(ItemStack stack, Random rand) {
		return stack.getMaxDamage() - rand.nextInt(1 + rand.nextInt(Math.max(stack.getMaxDamage() - MIN_USES, 1)));
	}

	/* What they take */

	/**
	 * @return The slot that the item goes to, or EquipmentSlots.NONE if the mob leaves it
	 */
	public static int getSlotFor(EntityLiving mob, ItemStack stack) {
		if (!wants(mob, stack)) {
			return EquipmentSlots.NONE;
		}
		int slot = EquipmentSlots.getArmorSlot(stack, mob);
		if (slot != EquipmentSlots.NONE) {
			ItemStack worn = mob.getEquipmentInSlot(slot);
			if (worn == null || isBetterArmor(stack, worn)) {
				return slot;
			}
			return mob.getHeldItem() == null ? EquipmentSlots.HAND : EquipmentSlots.NONE;
		}
		ItemStack held = mob.getHeldItem();
		return held == null || isBetterWeapon(mob, stack, held) ? EquipmentSlots.HAND : EquipmentSlots.NONE;
	}

	private static boolean wants(EntityLiving mob, ItemStack stack) {
		Item item = stack.getItem();
		if (mob instanceof EntityZombie zombie) {
			if (isEgg(item) && zombie.isChild() && zombie.ridingEntity != null) {
				return false;
			}
			if (mob instanceof EntityDrowned && item instanceof ItemSpear) {
				return false;
			}
			return mob instanceof EntityPigZombie || item != ModItems.GLOW_INK_SAC.get();
		}
		if (mob instanceof EntitySkeleton skeleton) {
			return !(item instanceof ItemSpear) && !(skeleton.getSkeletonType() == WITHER_SKELETON && (item == Items.bow || item == ModItems.CROSSBOW.get()));
		}
		return true;
	}

	private static boolean isEgg(Item item) {
		return item == Items.egg || item == ModItems.BROWN_EGG.get() || item == ModItems.BLUE_EGG.get();
	}

	private static Item getPreferredWeapon(EntityLiving mob) {
		if (mob instanceof EntityDrowned) {
			return ModItems.TRIDENT.get();
		}
		if (mob instanceof EntityFrostbite) {
			return ModItems.ICE_BALL.get();
		}
		return mob instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() != WITHER_SKELETON ? Items.bow : null;
	}

	private static boolean isBetterArmor(ItemStack stack, ItemStack worn) {
		if (Curse.isBound(worn)) {
			return false;
		}
		int armor = getArmor(stack);
		int wornArmor = getArmor(worn);
		if (armor != wornArmor) {
			return armor > wornArmor;
		}
		int toughness = ArmorRules.getToughness(stack);
		int wornToughness = ArmorRules.getToughness(worn);
		return toughness != wornToughness ? toughness > wornToughness : isBetterPiece(stack, worn);
	}

	private static int getArmor(ItemStack stack) {
		return stack.getItem() instanceof ItemArmor armor ? armor.damageReduceAmount : 0;
	}

	private static boolean isBetterWeapon(EntityLiving mob, ItemStack stack, ItemStack held) {
		if (mob instanceof EntityDrowned && held.getItem() == ModItems.NAUTILUS_SHELL.get()) {
			return false;
		}
		Item preferred = getPreferredWeapon(mob);
		if (preferred != null && (stack.getItem() == preferred) != (held.getItem() == preferred)) {
			return stack.getItem() == preferred;
		}
		double damage = getAttackDamage(mob, stack);
		double heldDamage = getAttackDamage(mob, held);
		return damage != heldDamage ? damage > heldDamage : isBetterPiece(stack, held);
	}

	private static double getAttackDamage(EntityLiving mob, ItemStack stack) {
		IAttributeInstance attribute = mob.getEntityAttribute(SharedMonsterAttributes.attackDamage);
		double base = attribute == null ? 0 : attribute.getBaseValue();
		double damage = base;
		for (Object modifier : stack.getAttributeModifiers().get(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName())) {
			AttributeModifier change = (AttributeModifier) modifier;
			damage += switch (change.getOperation()) {
				case 0 -> change.getAmount();
				case 1 -> change.getAmount() * base;
				default -> change.getAmount() * damage;
			};
		}
		return damage;
	}

	private static boolean isBetterPiece(ItemStack stack, ItemStack other) {
		int enchantments = EnchantmentHelper.getEnchantments(stack).size();
		int otherEnchantments = EnchantmentHelper.getEnchantments(other).size();
		if (enchantments != otherEnchantments) {
			return enchantments > otherEnchantments;
		}
		int damage = stack.isItemStackDamageable() ? stack.getItemDamage() : 0;
		int otherDamage = other.isItemStackDamageable() ? other.getItemDamage() : 0;
		return damage != otherDamage ? damage < otherDamage : stack.hasDisplayName() && !other.hasDisplayName();
	}

	/**
	 * Only one piece of armor is taken from a stack.
	 */
	public static ItemStack take(EntityLiving mob, EntityItem item, int slot) {
		ItemStack stack = item.getEntityItem();
		if (slot == EquipmentSlots.HAND || stack.stackSize == 1) {
			mob.onItemPickup(item, stack.stackSize);
			item.setDead();
			return stack;
		}
		ItemStack rest = stack.copy();
		ItemStack taken = rest.splitStack(1);
		item.setEntityItemStack(rest);
		return taken;
	}
}
