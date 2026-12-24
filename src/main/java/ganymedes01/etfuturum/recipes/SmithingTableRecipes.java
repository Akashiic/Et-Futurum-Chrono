package ganymedes01.etfuturum.recipes;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.items.ItemNautilusArmor;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;

public class SmithingTableRecipes {

	private static final SmithingTableRecipes instance = new SmithingTableRecipes();
	private final List<SmithingTableRecipe> recipes = new ArrayList<>();

	public static SmithingTableRecipes getInstance() {
		return instance;
	}

	public static void init() {
		if (ConfigBlocksItems.enableNetherite) {
			int others = instance.recipes.size();
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_PICKAXE.get()), "ingotNetherite", new ItemStack(Items.diamond_pickaxe, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_AXE.get()), "ingotNetherite", new ItemStack(Items.diamond_axe, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_SPADE.get()), "ingotNetherite", new ItemStack(Items.diamond_shovel, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_SWORD.get()), "ingotNetherite", new ItemStack(Items.diamond_sword, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_HOE.get()), "ingotNetherite", new ItemStack(Items.diamond_hoe, 1, OreDictionary.WILDCARD_VALUE));

			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_HELMET.get()), "ingotNetherite", new ItemStack(Items.diamond_helmet, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_CHESTPLATE.get()), "ingotNetherite", new ItemStack(Items.diamond_chestplate, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_LEGGINGS.get()), "ingotNetherite", new ItemStack(Items.diamond_leggings, 1, OreDictionary.WILDCARD_VALUE));
			SmithingTableRecipes.getInstance().addRecipe(new ItemStack(ModItems.NETHERITE_BOOTS.get()), "ingotNetherite", new ItemStack(Items.diamond_boots, 1, OreDictionary.WILDCARD_VALUE));

			if (ModItems.NETHERITE_SPEAR.isEnabled()) {
				SmithingTableRecipes.getInstance().addRecipe(ModItems.NETHERITE_SPEAR.newItemStack(), "ingotNetherite", ModItems.DIAMOND_SPEAR.newItemStack(1, OreDictionary.WILDCARD_VALUE));
			}
			if (ModItems.NETHERITE_HORSE_ARMOR.isEnabled()) {
				SmithingTableRecipes.getInstance().addRecipe(ModItems.NETHERITE_HORSE_ARMOR.newItemStack(), "ingotNetherite", new ItemStack(Items.diamond_horse_armor));
			}
			if (ModItems.NAUTILUS_ARMOR.isEnabled()) {
				SmithingTableRecipes.getInstance().addRecipe(ModItems.NAUTILUS_ARMOR.newItemStack(1, ItemNautilusArmor.Tier.NETHERITE.ordinal()), "ingotNetherite", ModItems.NAUTILUS_ARMOR.newItemStack(1, ItemNautilusArmor.Tier.DIAMOND.ordinal()));
			}
			for (SmithingTableRecipe recipe : instance.recipes.subList(others, instance.recipes.size())) {
				recipe.netheriteUpgrade = true;
			}
		}
	}

	public void addRecipe(ItemStack result, Object materialSlot, Object toolSlot) {
		instance.recipes.add(new SmithingTableRecipe(toolSlot, materialSlot, result, true));
	}

	public void addRecipeNoNBT(ItemStack result, Object materialSlot, Object toolSlot) {
		instance.recipes.add(new SmithingTableRecipe(toolSlot, materialSlot, result, false));
	}

	public void addRecipe(SmithingTableRecipe recipe) {
		instance.recipes.add(recipe);
	}

	public List<SmithingTableRecipe> getRecipes() {
		return recipes;
	}

	public ItemStack findMatchingRecipe(InventoryCrafting p_82787_1_, World p_82787_2_) {
		for (SmithingTableRecipe recipe : this.recipes) {
			if (recipe.matches(p_82787_1_, p_82787_2_)) {
				return recipe.getCraftingResult(p_82787_1_);
			}
		}

		return null;
	}

	public static class SmithingTableRecipe implements IRecipe {
		/**
		 * Should we copy the NBT values from the tool slot?
		 */
		private final boolean copyNBT;
		private final Object input;
		private final Object material;
		private final ItemStack output;
		private boolean netheriteUpgrade;

		public SmithingTableRecipe(Object toolSlot, Object materialSlot, ItemStack result, boolean copy) {
			copyNBT = copy;

			output = result;

			Object[] recipe = new Object[]{toolSlot, materialSlot};

			for (int idx = 0; idx < 2; idx++) {
				Object in = recipe[idx];

				if (in instanceof ItemStack) {
					recipe[idx] = ((ItemStack) in).copy();
				} else if (in instanceof Item) {
					recipe[idx] = new ItemStack((Item) in);
				} else if (in instanceof Block) {
					recipe[idx] = new ItemStack((Block) in, 1, OreDictionary.WILDCARD_VALUE);
				} else if (in instanceof String) {
					recipe[idx] = OreDictionary.getOres((String) in);
				} else {
					String ret = "Invalid smithing table recipe: ";
					for (Object tmp : recipe) {
						ret += tmp + ", ";
					}
					ret += output;
					throw new RuntimeException(ret);
				}
			}

			input = recipe[0];
			material = recipe[1];
		}

		/**
		 * @return If it is one of the recipes for which the netherite upgrade template is made
		 */
		public boolean isNetheriteUpgrade() {
			return netheriteUpgrade;
		}

		@Override
		public ItemStack getCraftingResult(InventoryCrafting inventory) {
			return getResult(inventory.getStackInSlot(0));
		}

		public ItemStack getResult(ItemStack tool) {
			ItemStack stack = output.copy();
			if (copyNBT) {
				if (tool.hasTagCompound()) {
					stack.setTagCompound((NBTTagCompound) tool.getTagCompound().copy());
				}
				if (tool.isItemStackDamageable() && stack.isItemStackDamageable()) {
					stack.setItemDamage(tool.getItemDamage());
				}
			}
			return stack;
		}

		/**
		 * Returns the size of the recipe area
		 */
		@Override
		public int getRecipeSize() {
			return 2;
		}

		@Override
		public ItemStack getRecipeOutput() {
			return output;
		}

		public Object getInputItem() {
			return input;
		}

		public Object getMaterial() {
			return material;
		}

		/**
		 * Used to check if a recipe matches current crafting inventory
		 */
		@Override
		public boolean matches(InventoryCrafting inventory, World world) {
			return matches(inventory.getStackInSlot(0), inventory.getStackInSlot(1));
		}

		public boolean matches(ItemStack tool, ItemStack addition) {
			return isInput(tool) && isMaterial(addition);
		}

		public boolean isInput(ItemStack stack) {
			return matches(input, stack);
		}

		public boolean isMaterial(ItemStack stack) {
			return matches(material, stack);
		}

		private static boolean matches(Object target, ItemStack stack) {
			if (target instanceof ItemStack) {
				return OreDictionary.itemMatches((ItemStack) target, stack, false);
			}
			for (Object ore : (List<?>) target) {
				if (OreDictionary.itemMatches((ItemStack) ore, stack, false)) {
					return true;
				}
			}
			return false;
		}
	}
}
