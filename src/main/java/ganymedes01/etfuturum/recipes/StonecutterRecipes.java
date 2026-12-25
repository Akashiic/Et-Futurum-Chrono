package ganymedes01.etfuturum.recipes;

import cpw.mods.fml.common.registry.GameRegistry;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The results of the stonecutter. The ones of the game are read from stonecutting.txt.
 */
public final class StonecutterRecipes {

	private static final String FILE = "/assets/etfuturum/stonecutting.txt";
	private static final List<Recipe> RECIPES = new ArrayList<>();

	private StonecutterRecipes() {
	}

	/**
	 * Skips the recipes of which an item is disabled.
	 */
	public static void init() {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				int separator = line.indexOf('=');
				if (line.startsWith("#") || separator < 0) {
					continue;
				}
				ItemStack input = parse(line.substring(0, separator).trim());
				if (input == null) {
					continue;
				}
				for (String result : line.substring(separator + 1).split(",")) {
					ItemStack output = parse(result.trim());
					if (output != null) {
						addRecipe(input, output);
					}
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read the stonecutter recipes: " + e);
		}
	}

	/**
	 * @param text mod:name, mod:name/metadata or mod:name/metadata*count
	 */
	private static ItemStack parse(String text) {
		int count = 1;
		int countStart = text.indexOf('*');
		if (countStart >= 0) {
			count = Integer.parseInt(text.substring(countStart + 1));
			text = text.substring(0, countStart);
		}
		int meta = 0;
		int metaStart = text.indexOf('/');
		if (metaStart >= 0) {
			meta = Integer.parseInt(text.substring(metaStart + 1));
			text = text.substring(0, metaStart);
		}
		int nameStart = text.indexOf(':');
		Item item = GameRegistry.findItem(text.substring(0, nameStart), text.substring(nameStart + 1));
		return item == null ? null : new ItemStack(item, count, meta);
	}

	/**
	 * @param input {@link OreDictionary#WILDCARD_VALUE} as metadata accepts all of them
	 */
	public static void addRecipe(ItemStack input, ItemStack output) {
		RECIPES.add(new Recipe(input.copy(), output.copy()));
	}

	public static List<Recipe> getRecipes() {
		return RECIPES;
	}

	public static List<ItemStack> getResults(ItemStack input) {
		List<ItemStack> results = null;
		for (Recipe recipe : RECIPES) {
			if (OreDictionary.itemMatches(recipe.input, input, false)) {
				if (results == null) {
					results = new ArrayList<>();
				}
				results.add(recipe.output);
			}
		}
		return results == null ? Collections.emptyList() : results;
	}

	public static final class Recipe {

		public final ItemStack input;
		public final ItemStack output;

		public Recipe(ItemStack input, ItemStack output) {
			this.input = input;
			this.output = output;
		}
	}
}
