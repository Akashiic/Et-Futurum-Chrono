package ganymedes01.etfuturum.entities;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.Random;

/**
 * The armor and weapons that mobs from ominous trial spawners have. They never drop them.
 */
public final class TrialEquipment {

	private static final int WEAPON = 0;
	private static final int CHESTPLATE = 3;
	private static final int HELMET = 4;
	private static final int SLOTS = 5;
	private static final int ARMOR_ENCHANTMENT_LEVEL = 4;
	private static final int ARMOR_WEIGHT = 7;
	private static final int CHAINMAIL_WEIGHT = 4;
	private static final int IRON_WEIGHT = 2;
	private static final int SWORD_WEIGHT = 7;

	private TrialEquipment() {
	}

	/**
	 * Only does something for mobs that can use it.
	 */
	public static void equip(EntityLiving mob, Random random) {
		boolean ranged = mob instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == 0;
		if (!ranged && !(mob instanceof EntityZombie)) {
			return;
		}
		int material = random.nextInt(ARMOR_WEIGHT);
		if (random.nextBoolean()) {
			mob.setCurrentItemOrArmor(HELMET, createArmor(chooseArmor(material, Items.chainmail_helmet, Items.iron_helmet, Items.diamond_helmet)));
		}
		if (random.nextBoolean()) {
			mob.setCurrentItemOrArmor(CHESTPLATE, createArmor(chooseArmor(material, Items.chainmail_chestplate, Items.iron_chestplate, Items.diamond_chestplate)));
		}
		mob.setCurrentItemOrArmor(WEAPON, ranged ? createBow(random) : createSword(random));
		for (int slot = 0; slot < SLOTS; slot++) {
			mob.setEquipmentDropChance(slot, 0);
		}
	}

	private static Item chooseArmor(int material, Item chainmail, Item iron, Item diamond) {
		if (material < CHAINMAIL_WEIGHT) {
			return chainmail;
		}
		return material < CHAINMAIL_WEIGHT + IRON_WEIGHT ? iron : diamond;
	}

	private static ItemStack createArmor(Item item) {
		ItemStack stack = new ItemStack(item);
		stack.addEnchantment(Enchantment.protection, ARMOR_ENCHANTMENT_LEVEL);
		stack.addEnchantment(Enchantment.projectileProtection, ARMOR_ENCHANTMENT_LEVEL);
		stack.addEnchantment(Enchantment.fireProtection, ARMOR_ENCHANTMENT_LEVEL);
		return stack;
	}

	private static ItemStack createSword(Random random) {
		int type = random.nextInt(SWORD_WEIGHT);
		ItemStack stack = new ItemStack(type == 0 ? Items.diamond_sword : Items.iron_sword);
		if (type == 1) {
			stack.addEnchantment(Enchantment.sharpness, 1);
		} else if (type == 2) {
			stack.addEnchantment(Enchantment.knockback, 1);
		}
		return stack;
	}

	private static ItemStack createBow(Random random) {
		int type = random.nextInt(4);
		ItemStack stack = new ItemStack(Items.bow);
		if (type == 0) {
			stack.addEnchantment(Enchantment.power, 1);
		} else if (type == 1) {
			stack.addEnchantment(Enchantment.punch, 1);
		}
		return stack;
	}
}
