package ganymedes01.etfuturum.core.utils;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.tileentities.IExperienceStorage;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.function.ToDoubleFunction;

/**
 * How furnaces, blast furnaces and smokers work in newer versions. The slots are the ingredient, the fuel and the result.
 */
public final class FurnaceRules {

	private static final int INGREDIENT = 0;
	private static final int FUEL = 1;
	private static final int COOLING_SPEED = 2;
	private static final int WET_SPONGE = 1;
	private static final String EXPERIENCE_TAG = "EtFuturumExperience";

	private FurnaceRules() {
	}

	public static boolean isEnabled() {
		return ConfigFunctions.enableModernFurnaces;
	}

	/**
	 * @return If the furnace has nothing to do, then the progress goes back bit by bit. It stood still in 1.7.10.
	 */
	public static boolean coolsDown(int burnTime, ItemStack[] slots) {
		return isEnabled() && burnTime == 0 && (slots[INGREDIENT] == null || slots[FUEL] == null);
	}

	public static int coolDown(int cookTime) {
		return Math.max(0, cookTime - COOLING_SPEED);
	}

	/**
	 * @return If the progress is lost when the ingredient is replaced
	 */
	public static boolean startsAgain(ItemStack before, ItemStack after) {
		return isEnabled() && (before == null || after == null || !before.isItemEqual(after) || !ItemStack.areItemStackTagsEqual(before, after));
	}

	/**
	 * The water of a sponge goes into the bucket in the slot for fuel. Has to be called before the ingredient is taken away.
	 */
	public static void fillBucket(ItemStack[] slots) {
		if (isEnabled() && isWetSponge(slots[INGREDIENT]) && isBucket(slots[FUEL]) && slots[FUEL].stackSize == 1) {
			slots[FUEL] = new ItemStack(Items.water_bucket);
		}
	}

	private static boolean isWetSponge(ItemStack stack) {
		return stack != null && ModBlocks.SPONGE.isEnabled() && stack.getItem() == ModBlocks.SPONGE.getItem() && stack.getItemDamage() == WET_SPONGE;
	}

	public static boolean isBucket(ItemStack stack) {
		return stack != null && stack.getItem() == Items.bucket;
	}

	/**
	 * @param fuel What is in the slot for fuel
	 * @return If hoppers can put the stack there although it doesn't burn
	 */
	public static boolean canAddBucket(ItemStack fuel, ItemStack stack) {
		return isEnabled() && isBucket(stack) && !isBucket(fuel);
	}

	/**
	 * @return If hoppers can take it out of the slot for fuel, besides empty buckets
	 */
	public static boolean canTakeFuel(ItemStack stack) {
		return isEnabled() && stack.getItem() == Items.water_bucket;
	}

	/* Experience */

	/**
	 * @param result      What lies in the furnace. In older worlds its experience isn't stored yet.
	 * @param experiences How much one item gives
	 */
	public static float readExperience(NBTTagCompound nbt, ItemStack result, ToDoubleFunction<ItemStack> experiences) {
		if (!isEnabled()) {
			return 0;
		} else if (nbt.hasKey(EXPERIENCE_TAG)) {
			return nbt.getFloat(EXPERIENCE_TAG);
		}
		return result == null || result.getItem() == null ? 0 : (float) experiences.applyAsDouble(result) * result.stackSize;
	}

	public static void writeExperience(NBTTagCompound nbt, float experience) {
		if (isEnabled()) {
			nbt.setFloat(EXPERIENCE_TAG, experience);
		}
	}

	/**
	 * @return If the inventory stores the experience, so that the slot must not give it
	 */
	public static boolean storesExperience(IInventory inventory) {
		return isEnabled() && inventory instanceof IExperienceStorage storage && storage.etfu$storesExperience();
	}

	/**
	 * Drops all that the furnace has stored.
	 */
	public static void dropExperience(World world, Object furnace, double x, double y, double z) {
		if (world.isRemote || !(furnace instanceof IInventory inventory) || !storesExperience(inventory)) {
			return;
		}
		float experience = ((IExperienceStorage) furnace).etfu$takeExperience();
		int amount = MathHelper.floor_float(experience);
		if (world.rand.nextFloat() < experience - amount) {
			amount++;
		}
		while (amount > 0) {
			int split = EntityXPOrb.getXPSplit(amount);
			amount -= split;
			world.spawnEntityInWorld(new EntityXPOrb(world, x, y, z, split));
		}
	}
}
