package ganymedes01.etfuturum.potion;

import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.StatCollector;

import java.util.List;

/**
 * 1.7.10 puts "Splash" in front of the name of a potion, which is wrong in most languages. Newer versions have a name for every kind of every potion.
 */
public final class PotionNames {

	private static final String MUNDANE = "potion.prefix.mundane";

	private PotionNames() {
	}

	/**
	 * @param type    "potion", "splash_potion" or "lingering_potion"
	 * @param effects What the potion does, may be null
	 * @return The full name, or null if there is no such name and it has to be put together like in 1.7.10
	 */
	public static String getName(ItemStack stack, String type, List<PotionEffect> effects) {
		String potion = ModernPotion.getOwnName(stack);
		if (potion == null) {
			if (effects != null && !effects.isEmpty()) {
				potion = effects.get(0).getEffectName();
			} else if (stack.getItemDamage() == 0) {
				potion = "potion.water";
			} else {
				//The extended mundane potion, which newer versions no longer have
				potion = (stack.getItemDamage() & 127) == 64 ? MUNDANE : PotionHelper.func_77905_c(stack.getItemDamage());
			}
		}
		String key = "item.etfuturum." + type + "." + potion + ".name";
		return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : null;
	}
}
