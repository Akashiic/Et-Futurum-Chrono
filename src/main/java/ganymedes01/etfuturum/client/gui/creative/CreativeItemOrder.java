package ganymedes01.etfuturum.client.gui.creative;

import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.items.ItemArrowTipped;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.potion.ModernPotion;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The order of potions and enchanted books in newer versions, which can't be written as a list of metadata.
 */
final class CreativeItemOrder {

	private static final int LOW_BITS = 127;
	private static final int AWKWARD = 16;
	private static final int THICK = 32;

	/** Whose index is the place of the potion. The last effect of the turtle master is resistance. */
	private static final List<Potion> EFFECTS = Arrays.asList(Potion.nightVision, Potion.invisibility, Potion.jump, Potion.fireResistance, Potion.moveSpeed,
			Potion.moveSlowdown, Potion.resistance, Potion.waterBreathing, Potion.heal, Potion.harm, Potion.poison, Potion.regeneration, Potion.damageBoost,
			Potion.weakness, ModPotions.luck, ModPotions.slowFalling, ModPotions.windCharged, ModPotions.weaving, ModPotions.oozing, ModPotions.infested,
			ModPotions.freezing);

	/** Those of newer versions, sorted by their ID */
	private static final Enchantment[] ENCHANTMENTS = {Enchantment.aquaAffinity, Enchantment.baneOfArthropods, ModEnchantments.bindingCurse,
			Enchantment.blastProtection, ModEnchantments.breach, ModEnchantments.channeling, ModEnchantments.density, ModEnchantments.depthStrider,
			Enchantment.efficiency, Enchantment.featherFalling, Enchantment.fireAspect, Enchantment.fireProtection, Enchantment.flame, Enchantment.fortune,
			ModEnchantments.frostWalker, ModEnchantments.impaling, Enchantment.infinity, Enchantment.knockback, Enchantment.looting, ModEnchantments.loyalty,
			Enchantment.field_151370_z/*luckOfTheSea*/, ModEnchantments.lunge, Enchantment.field_151369_A/*lure*/, ModEnchantments.mending,
			ModEnchantments.multishot, ModEnchantments.piercing, Enchantment.power, Enchantment.projectileProtection, Enchantment.protection,
			Enchantment.punch, ModEnchantments.quickCharge, Enchantment.respiration, ModEnchantments.riptide, Enchantment.sharpness, Enchantment.silkTouch,
			Enchantment.smite, ModEnchantments.soulSpeed, ModEnchantments.sweepingEdge, ModEnchantments.swiftSneak, Enchantment.thorns,
			Enchantment.unbreaking, ModEnchantments.vanishingCurse, ModEnchantments.windBurst};

	private static final Comparator<ItemStack> POTIONS = Comparator.comparingInt(CreativeItemOrder::getPlace)
			.thenComparingInt(stack -> getLastEffect(stack) == null ? 0 : getLastEffect(stack).getAmplifier())
			.thenComparingInt(stack -> getLastEffect(stack) == null ? 0 : getLastEffect(stack).getDuration());

	private CreativeItemOrder() {
	}

	/**
	 * Sorts the types of an item, if it is one whose order is not right already.
	 */
	static void sort(Item item, List<ItemStack> stacks) {
		if (item instanceof ItemPotion || item instanceof ItemArrowTipped) {
			stacks.sort(POTIONS);
		}
	}

	/**
	 * All that have books, those of other mods after the others.
	 */
	static Set<Enchantment> getEnchantments() {
		Set<Enchantment> enchantments = new LinkedHashSet<>(Arrays.asList(ENCHANTMENTS));
		enchantments.addAll(Arrays.asList(Enchantment.enchantmentsList));
		//The ones that are turned off are null, and other mods may have replaced some
		enchantments.removeIf(enchantment -> enchantment == null || enchantment.type == null || Enchantment.enchantmentsList[enchantment.effectId] != enchantment);
		return enchantments;
	}

	private static int getPlace(ItemStack stack) {
		PotionEffect effect = getLastEffect(stack);
		if (effect == null) {
			return getPlaceWithoutEffect(stack.getItemDamage()) - 4;
		}
		int index = EFFECTS.indexOf(Potion.potionTypes[effect.getPotionID()]);
		return index < 0 ? EFFECTS.size() : index;
	}

	private static int getPlaceWithoutEffect(int metadata) {
		if (metadata == 0 || ModernPotion.get(metadata) == ModernPotion.WATER) {
			return 0;
		}
		return switch (metadata & LOW_BITS) {
			case THICK -> 2;
			case AWKWARD -> 3;
			default -> 1;
		};
	}

	private static PotionEffect getLastEffect(ItemStack stack) {
		Item item = stack.getItem();
		List<PotionEffect> effects = item instanceof ItemPotion potion ? potion.getEffects(stack) : ((ItemArrowTipped) item).getEffects(stack);
		return effects == null || effects.isEmpty() ? null : effects.get(effects.size() - 1);
	}
}
