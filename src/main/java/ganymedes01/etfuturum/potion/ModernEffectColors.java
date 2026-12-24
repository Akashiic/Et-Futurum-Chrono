package ganymedes01.etfuturum.potion;

import net.minecraft.potion.Potion;

/**
 * The colors that the effects of 1.7.10 have in newer versions. Potions and arrows use them too.
 */
public final class ModernEffectColors {

	private ModernEffectColors() {
	}

	public static void apply() {
		Potion.moveSpeed.liquidColor = 0x33EBFF;
		Potion.moveSlowdown.liquidColor = 0x8BAFE0;
		Potion.damageBoost.liquidColor = 0xFFC700;
		Potion.harm.liquidColor = 0xA9656A;
		Potion.jump.liquidColor = 0xFDFF84;
		Potion.resistance.liquidColor = 0x9146F0;
		Potion.fireResistance.liquidColor = 0xFF9900;
		Potion.waterBreathing.liquidColor = 0x98DAC0;
		Potion.invisibility.liquidColor = 0xF6F6F6;
		Potion.nightVision.liquidColor = 0xC2FF66;
		Potion.poison.liquidColor = 0x87A363;
		Potion.wither.liquidColor = 0x736156;
		Potion.field_76434_w/*healthBoost*/.liquidColor = 0xF87D23;
	}
}
