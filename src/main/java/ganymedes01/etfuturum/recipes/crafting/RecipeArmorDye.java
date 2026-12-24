package ganymedes01.etfuturum.recipes.crafting;

import ganymedes01.etfuturum.items.ItemHorseArmor;
import ganymedes01.etfuturum.items.ItemWolfArmor;
import ganymedes01.etfuturum.recipes.ModRecipes;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;

/**
 * Mixes the colors in the same way as for leather armor.
 */
public class RecipeArmorDye implements IRecipe {

	private static final int NO_DYE = -1;

	private static boolean isDyeable(ItemStack stack) {
		return stack.getItem() instanceof ItemWolfArmor || ItemHorseArmor.isDyeable(stack.getItem());
	}

	private static int getDye(ItemStack stack) {
		for (int id : OreDictionary.getOreIDs(stack)) {
			int dye = ArrayUtils.indexOf(ModRecipes.ore_dyes, OreDictionary.getOreName(id));
			if (dye >= 0) {
				return 15 - dye;
			}
		}
		return NO_DYE;
	}

	@Override
	public boolean matches(InventoryCrafting inventory, World world) {
		boolean hasArmor = false;
		boolean hasDye = false;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			ItemStack stack = inventory.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			if (isDyeable(stack)) {
				if (hasArmor) {
					return false;
				}
				hasArmor = true;
			} else if (getDye(stack) != NO_DYE) {
				hasDye = true;
			} else {
				return false;
			}
		}
		return hasArmor && hasDye;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inventory) {
		ItemStack armor = null;
		float[] sum = new float[3];
		float brightness = 0;
		int count = 0;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			ItemStack stack = inventory.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			float[] color;
			if (isDyeable(stack)) {
				armor = stack.copy();
				armor.stackSize = 1;
				int old = ItemWolfArmor.getColor(stack);
				if (old == ItemWolfArmor.NO_COLOR) {
					continue;
				}
				color = new float[]{(old >> 16 & 255) / 255F, (old >> 8 & 255) / 255F, (old & 255) / 255F};
			} else {
				color = EntitySheep.fleeceColorTable[getDye(stack)];
			}
			brightness += Math.max(color[0], Math.max(color[1], color[2]));
			for (int j = 0; j < sum.length; j++) {
				sum[j] += color[j];
			}
			count++;
		}
		if (armor == null || count == 0) {
			return null;
		}
		float max = Math.max(sum[0], Math.max(sum[1], sum[2]));
		float gain = max == 0 ? 0 : brightness / count / max * 255;
		ItemWolfArmor.setColor(armor, (int) (sum[0] * gain) << 16 | (int) (sum[1] * gain) << 8 | (int) (sum[2] * gain));
		return armor;
	}

	@Override
	public int getRecipeSize() {
		return 10;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return null;
	}
}
