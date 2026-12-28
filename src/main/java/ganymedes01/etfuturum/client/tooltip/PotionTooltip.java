package ganymedes01.etfuturum.client.tooltip;

import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The effects of potions, tipped arrows and similar items like in the newest version.
 */
public final class PotionTooltip {

	private static final int TICKS_PER_SECOND = 20;

	private PotionTooltip() {
	}

	public static void add(List<PotionEffect> effects, List<String> lines) {
		if (effects == null || effects.isEmpty()) {
			lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("potion.empty").trim());
			return;
		}
		List<String> modifiers = new ArrayList<>();
		for (PotionEffect effect : effects) {
			lines.add(getLine(effect));
			addModifiers(effect, modifiers);
		}
		if (!modifiers.isEmpty()) {
			lines.add("");
			lines.add(EnumChatFormatting.DARK_PURPLE + StatCollector.translateToLocal("potion.effects.whenDrank"));
			lines.addAll(modifiers);
		}
	}

	public static String getLine(PotionEffect effect) {
		String line = StatCollector.translateToLocal(effect.getEffectName()).trim();
		if (effect.getAmplifier() > 0) {
			line += " " + StatCollector.translateToLocal("potion.potency." + effect.getAmplifier()).trim();
		}
		if (effect.getDuration() > TICKS_PER_SECOND) {
			line += " (" + formatDuration(effect) + ")";
		}
		return (Potion.potionTypes[effect.getPotionID()].isBadEffect() ? EnumChatFormatting.RED : EnumChatFormatting.BLUE) + line;
	}

	private static String formatDuration(PotionEffect effect) {
		if (effect.getIsPotionDurationMax()) {
			return Potion.getDurationString(effect);
		}
		int seconds = effect.getDuration() / TICKS_PER_SECOND;
		int minutes = seconds / 60;
		int hours = minutes / 60;
		return hours > 0 ? String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60) : String.format("%02d:%02d", minutes, seconds % 60);
	}

	@SuppressWarnings("unchecked")
	private static void addModifiers(PotionEffect effect, List<String> lines) {
		Potion potion = Potion.potionTypes[effect.getPotionID()];
		Map<IAttribute, AttributeModifier> modifiers = potion.func_111186_k();
		if (modifiers == null) {
			return;
		}
		for (Map.Entry<IAttribute, AttributeModifier> entry : modifiers.entrySet()) {
			double amount = potion.func_111183_a(effect.getAmplifier(), entry.getValue());
			if (amount != 0) {
				int operation = entry.getValue().getOperation();
				String value = ItemStack.field_111284_a/*DECIMALFORMAT*/.format(Math.abs(operation == 0 ? amount : amount * 100));
				String name = StatCollector.translateToLocal("attribute.name." + entry.getKey().getAttributeUnlocalizedName());
				lines.add((amount > 0 ? EnumChatFormatting.BLUE : EnumChatFormatting.RED) + StatCollector.translateToLocalFormatted("attribute.modifier." + (amount > 0 ? "plus." : "take.") + operation, value, name));
			}
		}
	}
}
