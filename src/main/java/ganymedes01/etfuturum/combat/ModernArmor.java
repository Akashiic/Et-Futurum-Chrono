package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.items.ItemMace;
import ganymedes01.etfuturum.items.equipment.ItemEFRArmour;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.ISpecialArmor;

import java.util.Map;

/**
 * How armor and its enchantments take damage in the newest version: strong hits go through weak armor, toughness helps against that, and
 * enchantments always take the same part.
 */
public final class ModernArmor {

	/** Armor of other mods that protects more than this keeps the rules it was made for */
	private static final int MAX_ARMOR = 20;
	private static final int ZOMBIE_ARMOR = 2;
	private static final float ARMOR_DIVIDER = 25;
	private static final float BASE_TOUGHNESS = 2;
	private static final float MIN_ARMOR_RATIO = 0.2F;
	private static final float BREACH_EFFECT = 0.15F;
	private static final float DAMAGE_PER_DURABILITY = 4;
	private static final int MAX_PROTECTION = 20;
	/** The random numbers of 1.7.10 take this part of the value of an enchantment in the middle */
	private static final float OLD_PROTECTION_AVERAGE = 0.75F;

	/** Goes through armor and its enchantments, but not through resistance */
	public static final String SONIC_BOOM = "sonic_boom";

	private static final int PROTECTION = 0;
	private static final int FIRE_PROTECTION = 1;
	private static final int FEATHER_FALLING = 2;
	private static final int BLAST_PROTECTION = 3;
	private static final int PROJECTILE_PROTECTION = 4;

	private ModernArmor() {
	}

	/**
	 * @return Whether these rules are used for the armor of an entity
	 */
	public static boolean appliesTo(EntityLivingBase entity) {
		return ConfigFunctions.enableModernArmor && entity.getTotalArmorValue() <= MAX_ARMOR && hasKnownArmor(entity.getLastActiveItems());
	}

	private static boolean hasKnownArmor(ItemStack[] equipment) {
		if (equipment != null) {
			for (ItemStack stack : equipment) {
				if (stack != null && stack.getItem() instanceof ISpecialArmor && !(stack.getItem() instanceof ItemEFRArmour)) {
					return false;
				}
			}
		}
		return true;
	}

	public static float absorb(EntityLivingBase entity, DamageSource source, float damage) {
		if (source.isUnblockable() || damage <= 0) {
			return damage;
		}
		int armor = getArmor(entity);
		float toughness = BASE_TOUGHNESS + ArmorRules.getToughness(entity) / 4F;
		float part = MathHelper.clamp_float(armor - damage / toughness, armor * MIN_ARMOR_RATIO, MAX_ARMOR) / ARMOR_DIVIDER;
		part = MathHelper.clamp_float(part - BREACH_EFFECT * getBreach(source), 0, 1);
		return damage * (1 - part);
	}

	/**
	 * Zombies of 1.7.10 cut off what is over the limit, but it still helps against strong hits.
	 */
	private static int getArmor(EntityLivingBase entity) {
		int armor = entity.getTotalArmorValue();
		if (entity instanceof EntityZombie && armor == MAX_ARMOR) {
			int worn = ZOMBIE_ARMOR;
			for (ItemStack stack : entity.getLastActiveItems()) {
				if (stack != null && stack.getItem() instanceof ItemArmor piece) {
					worn += piece.damageReduceAmount;
				}
			}
			return Math.max(armor, worn);
		}
		return armor;
	}

	private static int getBreach(DamageSource source) {
		if (ModEnchantments.breach == null || !(source.getSourceOfDamage() instanceof EntityLivingBase attacker) || attacker != source.getEntity()) {
			return 0;
		}
		ItemStack held = attacker.getHeldItem();
		return held != null && held.getItem() instanceof ItemMace ? EnchantmentHelper.getEnchantmentLevel(ModEnchantments.breach.effectId, held) : 0;
	}

	/**
	 * @return How much falling things damage a helmet, those of mobs stay as they are
	 */
	public static int getHelmetLoss(EntityLivingBase entity, float damage) {
		return entity instanceof EntityPlayer ? getArmorLoss(damage) : 0;
	}

	private static int getArmorLoss(float damage) {
		return (int) Math.max(1, damage / DAMAGE_PER_DURABILITY);
	}

	/**
	 * Every worn piece loses the same, also the ones that protect little.
	 */
	public static void damageArmor(EntityLivingBase entity, ItemStack[] armor, DamageSource source, float damage) {
		if (source.isUnblockable() || damage <= 0) {
			return;
		}
		int loss = getArmorLoss(damage);
		for (int slot = 0; slot < armor.length; slot++) {
			ItemStack stack = armor[slot];
			if (stack == null || !(stack.getItem() instanceof ItemArmor)) {
				continue;
			}
			if (stack.getItem() instanceof ISpecialArmor special) {
				special.damageArmor(entity, stack, source, loss, slot);
			} else {
				stack.damageItem(loss, entity);
			}
			if (stack.stackSize <= 0) {
				armor[slot] = null;
			}
		}
	}

	/**
	 * @return How many 25ths of the damage the enchantments take
	 */
	public static int getProtection(ItemStack[] equipment, DamageSource source) {
		float protection = 0;
		for (ItemStack stack : equipment) {
			if (stack == null || !stack.isItemEnchanted()) {
				continue;
			}
			for (Object entry : EnchantmentHelper.getEnchantments(stack).entrySet()) {
				int id = (Integer) ((Map.Entry<?, ?>) entry).getKey();
				int level = (Integer) ((Map.Entry<?, ?>) entry).getValue();
				Enchantment enchantment = id >= 0 && id < Enchantment.enchantmentsList.length ? Enchantment.enchantmentsList[id] : null;
				if (enchantment != null && enchantment.getClass() == EnchantmentProtection.class) {
					protection += level * getProtectionPerLevel(((EnchantmentProtection) enchantment).protectionType, source);
				} else if (enchantment != null) {
					protection += enchantment.calcModifierDamage(level, source) * OLD_PROTECTION_AVERAGE;
				}
			}
		}
		return MathHelper.clamp_int(Math.round(protection), 0, MAX_PROTECTION);
	}

	private static int getProtectionPerLevel(int type, DamageSource source) {
		if (source.canHarmInCreative() || SONIC_BOOM.equals(source.damageType)) {
			return 0;
		}
		return switch (type) {
			case PROTECTION -> 1;
			case FIRE_PROTECTION -> source.isFireDamage() ? 2 : 0;
			case FEATHER_FALLING -> source == DamageSource.fall || "stalagmite".equals(source.damageType) ? 3 : 0;
			case BLAST_PROTECTION -> source.isExplosion() ? 2 : 0;
			case PROJECTILE_PROTECTION -> source.isProjectile() ? 2 : 0;
			default -> 0;
		};
	}
}
