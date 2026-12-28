package ganymedes01.etfuturum.client.combat;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.combat.AttackSpeeds;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Weapons show their whole damage and their attack speed like in newer versions, instead of what they add to the damage of the hand.
 */
public final class WeaponTooltip {

	public static final WeaponTooltip INSTANCE = new WeaponTooltip();

	private static final String DAMAGE = SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName();
	private static final DecimalFormat NUMBER = new DecimalFormat("#.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

	private WeaponTooltip() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	@SuppressWarnings("unchecked")
	public void onTooltip(ItemTooltipEvent event) {
		ItemStack stack = event.itemStack;
		if (!AttackCooldown.isEnabledOnClient() || stack == null || stack.getItem() == null) {
			return;
		}
		double speed = AttackSpeeds.getForTooltip(stack);
		if (Double.isNaN(speed)) {
			return;
		}
		List<String> lines = event.toolTip;
		String header = EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.modifiers.mainhand");
		String speedLine = getLine(speed, AttackSpeeds.ATTRIBUTE);
		for (AttributeModifier modifier : (Collection<AttributeModifier>) stack.getAttributeModifiers().get(DAMAGE)) {
			int line = modifier.getOperation() == 0 ? lines.indexOf(getOldLine(stack, modifier)) : -1;
			if (line >= 0) {
				lines.set(line, header);
				lines.add(line + 1, getLine(modifier.getAmount() + 1, DAMAGE));
				lines.add(line + 2, speedLine);
				return;
			}
		}
		//Hoes, and weapons of mods that write about their damage themselves
		lines.add("");
		lines.add(header);
		if (stack.getItem() instanceof ItemHoe || stack.getItem() instanceof ItemSpear) {
			lines.add(getLine(1, DAMAGE));
		}
		lines.add(speedLine);
	}

	/**
	 * The game adds the enchantments to it.
	 */
	private static String getOldLine(ItemStack stack, AttributeModifier modifier) {
		double amount = modifier.getAmount() + EnchantmentHelper.func_152377_a/*getModifierForCreature*/(stack, EnumCreatureAttribute.UNDEFINED);
		return EnumChatFormatting.BLUE + StatCollector.translateToLocalFormatted("attribute.modifier.plus.0", ItemStack.field_111284_a/*DECIMALFORMAT*/.format(amount), StatCollector.translateToLocal("attribute.name." + DAMAGE));
	}

	private static String getLine(double value, String attribute) {
		return EnumChatFormatting.DARK_GREEN + " " + StatCollector.translateToLocalFormatted("attribute.modifier.equals.0", NUMBER.format(value), StatCollector.translateToLocal("attribute.name." + attribute));
	}
}
