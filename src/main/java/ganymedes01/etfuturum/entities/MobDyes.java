package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * What players dye fleeces and collars with.
 */
public class MobDyes {

	private static final int INK_SAC = 0;
	private static final int COCOA_BEANS = 3;
	private static final int LAPIS_LAZULI = 4;
	private static final int BONE_MEAL = 15;

	/**
	 * @return The color in the order of wool, or a negative number. Those with a dye of their own aren't dyes anymore.
	 */
	public static int getColor(ItemStack stack) {
		return isIngredient(stack) ? -1 : ModRecipes.getDyeColor(stack);
	}

	public static boolean isIngredient(ItemStack stack) {
		if (stack == null || stack.getItem() != Items.dye || !ModItems.DYE.isEnabled()) {
			return false;
		}
		int damage = stack.getItemDamage();
		return damage == INK_SAC || damage == COCOA_BEANS || damage == LAPIS_LAZULI || damage == BONE_MEAL;
	}

	public static void playSound(Entity mob) {
		mob.worldObj.playSoundAtEntity(mob, Reference.MCAssetVer + ":item.dye.use", 1, 1);
	}
}
