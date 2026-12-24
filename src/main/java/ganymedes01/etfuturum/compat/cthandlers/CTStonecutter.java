package ganymedes01.etfuturum.compat.cthandlers;

import ganymedes01.etfuturum.compat.CompatCraftTweaker;
import ganymedes01.etfuturum.recipes.StonecutterRecipes;
import minetweaker.IUndoableAction;
import minetweaker.MineTweakerAPI;
import minetweaker.api.item.IIngredient;
import minetweaker.api.item.IItemStack;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import stanhebben.zenscript.annotations.ZenClass;
import stanhebben.zenscript.annotations.ZenMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * mods.etfuturum.stonecutter.addRecipe(output, input);
 * mods.etfuturum.stonecutter.remove(output);
 */
@ZenClass("mods.etfuturum.stonecutter")
public class CTStonecutter {

	@ZenMethod
	public static void addRecipe(IItemStack output, IIngredient input) {
		if (output == null || input == null || input.getItems() == null) {
			MineTweakerAPI.logError("The input or the output of a stonecutter recipe is not valid");
			return;
		}
		List<StonecutterRecipes.Recipe> recipes = new ArrayList<>();
		for (IItemStack item : input.getItems()) {
			recipes.add(new StonecutterRecipes.Recipe(CompatCraftTweaker.getItemStack(item), CompatCraftTweaker.getItemStack(output)));
		}
		MineTweakerAPI.apply(new ChangeAction(recipes, true));
	}

	@ZenMethod
	public static void remove(IItemStack output) {
		ItemStack stack = output == null ? null : CompatCraftTweaker.getItemStack(output);
		List<StonecutterRecipes.Recipe> recipes = new ArrayList<>();
		if (stack != null) {
			for (StonecutterRecipes.Recipe recipe : StonecutterRecipes.getRecipes()) {
				if (OreDictionary.itemMatches(stack, recipe.output, false)) {
					recipes.add(recipe);
				}
			}
		}
		if (recipes.isEmpty()) {
			MineTweakerAPI.logWarning("No stonecutter recipes for " + output);
		} else {
			MineTweakerAPI.apply(new ChangeAction(recipes, false));
		}
	}

	private static class ChangeAction implements IUndoableAction {

		private final List<StonecutterRecipes.Recipe> recipes;
		private final boolean add;

		private ChangeAction(List<StonecutterRecipes.Recipe> recipes, boolean add) {
			this.recipes = Collections.unmodifiableList(recipes);
			this.add = add;
		}

		private void change(boolean add) {
			if (add) {
				StonecutterRecipes.getRecipes().addAll(recipes);
			} else {
				StonecutterRecipes.getRecipes().removeAll(recipes);
			}
		}

		@Override
		public void apply() {
			change(add);
		}

		@Override
		public boolean canUndo() {
			return true;
		}

		@Override
		public void undo() {
			change(!add);
		}

		@Override
		public String describe() {
			return (add ? "Adding " : "Removing ") + recipes.size() + " stonecutter recipes";
		}

		@Override
		public String describeUndo() {
			return (add ? "Removing " : "Restoring ") + recipes.size() + " stonecutter recipes";
		}

		@Override
		public Object getOverrideKey() {
			return null;
		}
	}
}
