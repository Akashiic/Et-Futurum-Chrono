package ganymedes01.etfuturum.recipebook;

import cpw.mods.fml.relauncher.ReflectionHelper;
import ganymedes01.etfuturum.recipes.BlastFurnaceRecipes;
import ganymedes01.etfuturum.recipes.SmokerRecipes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * All the recipes that the book can show. The ones of other mods that have their own class of recipe are not here, because what they need
 * can't be known.
 */
public final class RecipeBook {

	private static RecipeBook current;

	private final Object[] source;
	private final Map<Long, BookRecipe> recipes = new LinkedHashMap<>();
	private final Map<Item, List<BookRecipe>> recipesByIngredient = new IdentityHashMap<>();

	private RecipeBook(Object[] source) {
		this.source = source;
		for (Object recipe : CraftingManager.getInstance().getRecipeList().toArray()) {
			addCrafting((IRecipe) recipe);
		}
		List<ItemStack> inputs = new ArrayList<>(getInputs(FurnaceRecipes.smelting().getSmeltingList()));
		addSmelting(RecipeBookType.FURNACE, inputs, FurnaceRecipes.smelting()::getSmeltingResult);
		addSmelting(RecipeBookType.BLAST_FURNACE, join(inputs, BlastFurnaceRecipes.smelting().smeltingList.keySet()), BlastFurnaceRecipes.smelting()::getSmeltingResult);
		addSmelting(RecipeBookType.SMOKER, join(inputs, SmokerRecipes.smelting().smeltingList.keySet()), SmokerRecipes.smelting()::getSmeltingResult);
	}

	/**
	 * Other mods can change the recipes at any time, so it is made again when their amount or the last one is not the same.
	 */
	public static synchronized RecipeBook get() {
		Object[] source = getSource();
		if (current == null || !Arrays.equals(source, current.source)) {
			current = new RecipeBook(source);
		}
		return current;
	}

	private static Object[] getSource() {
		List<?> crafting = CraftingManager.getInstance().getRecipeList();
		int size = crafting.size();
		return new Object[]{size, size == 0 ? null : crafting.get(size - 1), FurnaceRecipes.smelting().getSmeltingList().size(),
				BlastFurnaceRecipes.smelting().smeltingList.size(), SmokerRecipes.smelting().smeltingList.size()};
	}

	@SuppressWarnings("unchecked")
	private static Collection<ItemStack> getInputs(Map<?, ?> smeltingList) {
		return (Collection<ItemStack>) smeltingList.keySet();
	}

	private static List<ItemStack> join(List<ItemStack> inputs, Collection<ItemStack> more) {
		List<ItemStack> all = new ArrayList<>(inputs);
		all.addAll(more);
		return all;
	}

	private void addCrafting(IRecipe recipe) {
		int width = 0;
		int height = 0;
		Object[] input;
		if (recipe instanceof ShapedRecipes) {
			width = ((ShapedRecipes) recipe).recipeWidth;
			height = ((ShapedRecipes) recipe).recipeHeight;
			input = ((ShapedRecipes) recipe).recipeItems;
		} else if (recipe instanceof ShapedOreRecipe) {
			width = ReflectionHelper.getPrivateValue(ShapedOreRecipe.class, (ShapedOreRecipe) recipe, "width");
			height = ReflectionHelper.getPrivateValue(ShapedOreRecipe.class, (ShapedOreRecipe) recipe, "height");
			input = ((ShapedOreRecipe) recipe).getInput();
		} else if (recipe instanceof ShapelessRecipes) {
			input = ((ShapelessRecipes) recipe).recipeItems.toArray();
		} else if (recipe instanceof ShapelessOreRecipe) {
			input = ((ShapelessOreRecipe) recipe).getInput().toArray();
		} else {
			return;
		}
		if (width > 3 || height > 3 || input.length > 9 || width * height > input.length) {
			return;
		}
		List<List<ItemStack>> ingredients = new ArrayList<>();
		boolean isEmpty = true;
		for (Object object : input) {
			List<ItemStack> ingredient = getIngredient(object);
			if (ingredient != null && !areValid(ingredient)) {
				return;
			}
			isEmpty &= ingredient == null;
			ingredients.add(ingredient);
		}
		if (!isEmpty) {
			add(RecipeBookType.CRAFTING, recipe, recipe.getRecipeOutput(), width, height, ingredients);
		}
	}

	@SuppressWarnings("unchecked")
	private static List<ItemStack> getIngredient(Object object) {
		if (object instanceof ItemStack) {
			return Collections.singletonList((ItemStack) object);
		}
		return object instanceof List ? (List<ItemStack>) object : object == null ? null : Collections.<ItemStack>emptyList();
	}

	private static boolean areValid(List<ItemStack> stacks) {
		for (ItemStack stack : stacks) {
			if (!isValid(stack)) {
				return false;
			}
		}
		return !stacks.isEmpty();
	}

	private static boolean isValid(ItemStack stack) {
		return stack != null && stack.getItem() != null && Item.itemRegistry.getNameForObject(stack.getItem()) != null;
	}

	private void addSmelting(RecipeBookType type, List<ItemStack> inputs, UnaryOperator<ItemStack> smelting) {
		for (ItemStack input : inputs) {
			if (isValid(input)) {
				ItemStack example = input.copy();
				if (example.getItemDamage() == OreDictionary.WILDCARD_VALUE) {
					example.setItemDamage(0);
				}
				add(type, null, smelting.apply(example), 0, 0, Collections.singletonList(Collections.singletonList(input)));
			}
		}
	}

	private void add(RecipeBookType type, IRecipe recipe, ItemStack output, int width, int height, List<List<ItemStack>> ingredients) {
		if (!isValid(output)) {
			return;
		}
		BookRecipe bookRecipe = new BookRecipe(type, recipe, output, width, height, ingredients);
		if (recipes.putIfAbsent(bookRecipe.id, bookRecipe) != null) {
			return;
		}
		Set<Item> items = new HashSet<>();
		for (List<ItemStack> ingredient : ingredients) {
			if (ingredient != null) {
				for (ItemStack stack : ingredient) {
					if (items.add(stack.getItem())) {
						recipesByIngredient.computeIfAbsent(stack.getItem(), item -> new ArrayList<>()).add(bookRecipe);
					}
				}
			}
		}
	}

	public BookRecipe getRecipe(long id) {
		return recipes.get(id);
	}

	public Collection<BookRecipe> getRecipes() {
		return recipes.values();
	}

	public List<BookRecipe> getRecipesWith(Item ingredient) {
		return recipesByIngredient.getOrDefault(ingredient, Collections.emptyList());
	}
}
