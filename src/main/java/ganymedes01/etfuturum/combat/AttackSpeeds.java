package ganymedes01.etfuturum.combat;

import ganymedes01.etfuturum.ModMaterials;
import ganymedes01.etfuturum.items.ItemMace;
import ganymedes01.etfuturum.items.ItemShield;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.items.ItemTrident;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import java.util.Collection;
import java.util.Set;

/**
 * The attack speed, in attacks per second. It is not a real attribute, because the client of this version can't join a server that sends one it
 * doesn't know. An item with its own modifier for {@link #ATTRIBUTE}, from its NBT or from the code of its mod, uses that one.
 */
public final class AttackSpeeds {

	public static final String ATTRIBUTE = "generic.attackSpeed";

	private static final double HAND = 4;
	private static final double MAX = 1024;
	private static final double SWORD = -2.4D;
	private static final double PICKAXE = -2.8D;
	private static final double SHOVEL = -3;
	private static final double MACE = -3.4D;
	private static final double TRIDENT = -2.9D;
	private static final double EFFECT = 0.1D;
	/** Unknown items that do at least as much damage as the weakest sword are weapons. */
	private static final double WEAPON_DAMAGE = 4;
	private static final int EQUIPMENT_SLOTS = 5;
	private static final double TICKS_PER_SECOND = 20;

	private AttackSpeeds() {
	}

	public static double get(EntityPlayer player) {
		double speed = HAND;
		double base = 0;
		double total = 1;
		for (int slot = 0; slot < EQUIPMENT_SLOTS; slot++) {
			ItemStack stack = player.getEquipmentInSlot(slot);
			if (stack == null || stack.getItem() == null) {
				continue;
			}
			Collection<AttributeModifier> modifiers = getModifiers(stack, ATTRIBUTE);
			if (modifiers.isEmpty() && slot == 0) {
				speed += getModifier(stack);
			}
			for (AttributeModifier modifier : modifiers) {
				switch (modifier.getOperation()) {
					case 0 -> speed += modifier.getAmount();
					case 1 -> base += modifier.getAmount();
					default -> total *= 1 + modifier.getAmount();
				}
			}
		}
		total *= 1 + EFFECT * getLevel(player, Potion.digSpeed);
		total *= 1 - EFFECT * getLevel(player, Potion.digSlowdown);
		return Math.max(0, Math.min(MAX, (speed + speed * base) * total));
	}

	private static int getLevel(EntityPlayer player, Potion potion) {
		PotionEffect effect = player.getActivePotionEffect(potion);
		return effect == null ? 0 : effect.getAmplifier() + 1;
	}

	/**
	 * @return Ticks until an attack with what the player holds is recharged
	 */
	public static float getDelay(EntityPlayer player) {
		return AttackCharge.getDelay(get(player));
	}

	/**
	 * @return NaN if it is not a tool or weapon, or if it has its own modifier, which the game shows already
	 */
	public static double getForTooltip(ItemStack stack) {
		double modifier = getModifier(stack);
		return (modifier != 0 || stack.getItem() instanceof ItemHoe) && getModifiers(stack, ATTRIBUTE).isEmpty() ? HAND + modifier : Double.NaN;
	}

	@SuppressWarnings("unchecked")
	private static Collection<AttributeModifier> getModifiers(ItemStack stack, String attribute) {
		return stack.getAttributeModifiers().get(attribute);
	}

	private static double getModifier(ItemStack stack) {
		Item item = stack.getItem();
		if (item instanceof ItemSpear spear) {
			return TICKS_PER_SECOND / spear.getType().attackTicks - HAND;
		}
		if (item instanceof ItemMace) {
			return MACE;
		}
		if (item instanceof ItemTrident) {
			return TRIDENT;
		}
		if (item instanceof ItemShield) {
			return 0;
		}
		if (item instanceof ItemSword) {
			return SWORD;
		}
		if (item instanceof ItemAxe axe) {
			return getAxeModifier(axe.func_150913_i/*getToolMaterial*/());
		}
		if (item instanceof ItemPickaxe) {
			return PICKAXE;
		}
		if (item instanceof ItemSpade) {
			return SHOVEL;
		}
		if (item instanceof ItemHoe hoe) {
			return getHoeModifier(hoe.getToolMaterialName());
		}
		return getUnknownModifier(stack);
	}

	/**
	 * For tools and weapons of mods that don't extend the ones of the game, like those of Tinkers' Construct.
	 */
	private static double getUnknownModifier(ItemStack stack) {
		Item item = stack.getItem();
		if (item.getItemUseAction(stack) == EnumAction.block) {
			return SWORD;
		}
		Set<String> classes = item.getToolClasses(stack);
		if (classes.contains("axe")) {
			return getAxeModifier(null);
		}
		if (classes.contains("pickaxe")) {
			return PICKAXE;
		}
		if (classes.contains("shovel")) {
			return SHOVEL;
		}
		for (AttributeModifier modifier : getModifiers(stack, SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName())) {
			if (modifier.getOperation() == 0 && modifier.getAmount() >= WEAPON_DAMAGE) {
				return SWORD;
			}
		}
		return 0;
	}

	private static double getAxeModifier(ToolMaterial material) {
		if (material == ToolMaterial.WOOD || material == ToolMaterial.STONE || material == ModMaterials.COPPER_TOOL) {
			return -3.2D;
		}
		return material == ToolMaterial.IRON ? -3.1D : -3;
	}

	private static double getHoeModifier(String material) {
		if (material.equals(ToolMaterial.WOOD.name()) || material.equals(ToolMaterial.GOLD.name())) {
			return -3;
		}
		if (material.equals(ToolMaterial.STONE.name()) || material.equals(ModMaterials.COPPER_TOOL.name())) {
			return -2;
		}
		return material.equals(ToolMaterial.IRON.name()) ? -1 : 0;
	}
}
