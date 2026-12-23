package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;

public final class DyeUtils {

	private DyeUtils() {
	}

	/**
	 * @return The color of a dye with the same number as for wool, or -1 if it isn't a dye
	 */
	public static int getWoolColor(ItemStack stack) {
		if (stack != null) {
			for (int id : OreDictionary.getOreIDs(stack)) {
				int dye = ArrayUtils.indexOf(ModRecipes.ore_dyes, OreDictionary.getOreName(id));
				if (dye >= 0) {
					return 15 - dye;
				}
			}
		}
		return -1;
	}
}
