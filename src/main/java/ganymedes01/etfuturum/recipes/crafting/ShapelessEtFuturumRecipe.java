package ganymedes01.etfuturum.recipes.crafting;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ShapelessEtFuturumRecipe extends ShapelessOreRecipe {

	/**
	 * Used to sort all Et Futurum recipes before the default ones to solve recipe conflicts
	 *
	 * @param recipe What {@link ShapelessOreRecipe} takes, or a list of stacks for an ingredient that can be any of them
	 */
	public ShapelessEtFuturumRecipe(ItemStack result, Object[] recipe) {
		super(result, Arrays.stream(recipe).filter(ingredient -> !(ingredient instanceof List)).toArray());
		for (Object ingredient : recipe) {
			if (ingredient instanceof List<?> stacks) {
				getInput().add(new ArrayList<>(stacks)); //The class matches these like the stacks of an ore name
			}
		}
	}

}
