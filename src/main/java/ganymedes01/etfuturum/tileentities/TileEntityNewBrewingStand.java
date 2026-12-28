package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.BrewingFuelRegistry;
import ganymedes01.etfuturum.configuration.configs.ConfigEnchantsPotions;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModernBrewing;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionHelper;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.Arrays;
import java.util.List;

/*
 * Class copied from vanilla and modified to fit my needs.
 *
 * Mojang code everywhere!
 *
 */
public class TileEntityNewBrewingStand extends TileEntityBrewingStand {

	private static final int[] TOP_SLOTS = new int[]{3};
	private static final int[] SLOTS_FOR_DOWN = new int[]{0, 1, 2, 3};
	private static final int[] OUTPUT_SLOTS = new int[]{0, 1, 2, 4};

	private ItemStack[] inventory = new ItemStack[5];
	private int brewTime;
	private int prevFilledSlots;
	private Item ingredientID;
	private int fuel, currentFuel;

	@Override
	public int getSizeInventory() {
		return inventory.length;
	}

	@Override
	public void updateEntity() {
		if (fuel <= 0 && inventory[4] != null && BrewingFuelRegistry.isFuel(inventory[4])) {
			fuel = currentFuel = BrewingFuelRegistry.getBrewingAmount(inventory[4]);
			if (--inventory[4].stackSize <= 0) {
				inventory[4] = inventory[4].getItem().hasContainerItem(inventory[4]) ? inventory[4].getItem().getContainerItem(inventory[4]) : null;
			}
			markDirty();
		}

		if (brewTime > 0) {
			brewTime--;

			if (brewTime == 0) {
				brewPotions();
				markDirty();
			} else if (!canBrew()) {
				brewTime = 0;
				markDirty();
			} else if (ingredientID != inventory[3].getItem()) {
				brewTime = 0;
				markDirty();
			}
		} else if (fuel > 0 && canBrew()) {
			fuel--;
			brewTime = 400;
			ingredientID = inventory[3].getItem();
			markDirty();
		}

		int filledSlots = getFilledSlots();
		if (filledSlots != prevFilledSlots) {
			prevFilledSlots = filledSlots;
			worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, filledSlots, 2);
		}
	}

	@Override
	public int getBrewTime() {
		return brewTime;
	}

	private boolean canBrew() {
		if (inventory[3] != null && inventory[3].stackSize > 0) {
			ItemStack itemstack = inventory[3];

			if (!itemstack.getItem().isPotionIngredient(itemstack))
				return false;
			else if (itemstack.getItem() == ModItems.DRAGON_BREATH.get()) {
				for (int i = 0; i < 3; i++)
					if (inventory[i] != null && inventory[i].getItem() == Items.potionitem)
						if (ItemPotion.isSplash(inventory[i].getItemDamage()))
							return true;
				return false;
			} else {
				boolean flag = false;

				for (int i = 0; i < 3; i++)
					if (inventory[i] != null && inventory[i].getItem() instanceof ItemPotion) {
						int j = inventory[i].getItemDamage();
						int k = applyIngredient(j, itemstack);

						if (isModern(itemstack)) {
							if (j != k) {
								return true;
							}
							continue;
						}

						if (!ItemPotion.isSplash(j) && ItemPotion.isSplash(k)) {
							flag = true;
							break;
						}

						List<?> list = Items.potionitem.getEffects(j);
						List<?> list1 = Items.potionitem.getEffects(k);

						if ((j <= 0 || list != list1) && (list == null || !list.equals(list1) && list1 != null) && j != k) {
							flag = true;
							break;
						}
					}

				return flag;
			}
		}
		return false;
	}

	private void brewPotions() {
		ItemStack[] brewed = Arrays.copyOf(inventory, 4);
		if (ForgeEventFactory.onPotionAttemptBreaw(brewed)) {
			//Mods that cancel the event put their own results in the array
			System.arraycopy(brewed, 0, inventory, 0, brewed.length);
			return;
		}
		if (canBrew()) {
			for (int i = 0; i < 3; i++)
				if (inventory[i] != null && inventory[i].getItem() instanceof ItemPotion) {
					int j = inventory[i].getItemDamage();
					if (ItemPotion.isSplash(j) && inventory[3].getItem() == ModItems.DRAGON_BREATH.get())
						inventory[i] = ModItems.LINGERING_POTION.newItemStack(inventory[i].stackSize, inventory[i].getItemDamage());
					else {
						int k = applyIngredient(j, inventory[3]);
						if (isModern(inventory[3])) {
							inventory[i].setItemDamage(k);
							continue;
						}
						List<?> list = Items.potionitem.getEffects(j);
						List<?> list1 = Items.potionitem.getEffects(k);

						if ((j <= 0 || list != list1) && (list == null || !list.equals(list1) && list1 != null)) {
							if (j != k)
								inventory[i].setItemDamage(k);
						} else if (!ItemPotion.isSplash(j) && ItemPotion.isSplash(k))
							inventory[i].setItemDamage(k);
					}
				}

			boolean hasContainerItem = inventory[3].getItem().hasContainerItem(inventory[3]);
			if (--inventory[3].stackSize <= 0)
				inventory[3] = hasContainerItem ? inventory[3].getItem().getContainerItem(inventory[3]) : null;
			else if (hasContainerItem && !worldObj.isRemote) {
				float f = 0.7F;
				double x = worldObj.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				double y = worldObj.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				double z = worldObj.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				EntityItem entityitem = new EntityItem(worldObj, xCoord + x, yCoord + y, zCoord + z, inventory[3].getItem().getContainerItem(inventory[3]));
				entityitem.delayBeforeCanPickup = 10;
				worldObj.spawnEntityInWorld(entityitem);
			}

			ForgeEventFactory.onPotionBrewed(new ItemStack[]{inventory[0], inventory[1], inventory[2], inventory[3]});
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.brewing_stand.brew", 1.0F, 1.0F);
		}
	}

	/** Its results are always different potions, even if they do the same. */
	private static boolean isModern(ItemStack ingredient) {
		String effect = ingredient.getItem().getPotionEffect(ingredient);
		return ConfigEnchantsPotions.modernBrewing && effect != null && ModernBrewing.isKnown(effect);
	}

	private int applyIngredient(int meta, ItemStack stack) {
		return stack == null ? meta : stack.getItem().isPotionIngredient(stack) ? PotionHelper.applyIngredient(meta, stack.getItem().getPotionEffect(stack)) : meta;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		NBTTagList nbttaglist = nbt.getTagList("Items", 10);
		inventory = new ItemStack[getSizeInventory()];
		Utils.loadItemStacksFromNBT(nbttaglist, inventory);

		brewTime = nbt.getShort("BrewTime");

		if (nbt.hasKey("Fuel", Constants.NBT.TAG_SHORT)) {
			fuel = nbt.getShort("Fuel");
			if (fuel > 0)
				currentFuel = 30;
		} else {
			fuel = nbt.getInteger("Fuel");
			currentFuel = nbt.getInteger("CurrentFuel");
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setShort("BrewTime", (short) brewTime);

		nbt.setTag("Items", Utils.writeItemStacksToNBT(inventory));

		nbt.setInteger("Fuel", fuel);
		nbt.setInteger("CurrentFuel", currentFuel);
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return slot >= 0 && slot < inventory.length ? inventory[slot] : null;
	}

	@Override
	public ItemStack decrStackSize(int slot, int size) {
		if (slot >= 0 && slot < inventory.length) {
			ItemStack itemstack = inventory[slot];
			if (itemstack != null && itemstack.stackSize > size) {
				return itemstack.splitStack(size);
			}
			inventory[slot] = null;
			return itemstack;
		}
		return null;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		if (slot >= 0 && slot < inventory.length) {
			ItemStack itemstack = inventory[slot];
			inventory[slot] = null;
			return itemstack;
		}
		return null;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot >= 0 && slot < inventory.length)
			inventory[slot] = stack;
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (slot == 4)
			return BrewingFuelRegistry.isFuel(stack);
		else if (slot == 3)
			return stack.getItem().isPotionIngredient(stack);
		else
			return inventory[slot] == null && (stack.getItem() instanceof ItemPotion || stack.getItem() == Items.glass_bottle);
	}

	@Override
	public boolean canExtractItem(int slot, ItemStack stack, int side) {
		//The bottle of the breath of a dragon
		return slot != 3 || stack.getItem() == Items.glass_bottle;
	}

	/**
	 * MCP name: {@code setBrewTime}
	 */
	@Override
	public void func_145938_d(int _brewTime) {
		this.brewTime = _brewTime;
	}

	@Override
	public int getFilledSlots() {
		int i = 0;

		for (int j = 0; j < 3; j++)
			if (inventory[j] != null)
				i |= 1 << j;

		return i;
	}

	@Override
	public int[] getAccessibleSlotsFromSide(int side) {
		if (side == 1) {
			return TOP_SLOTS;
		}
		return side == 0 ? SLOTS_FOR_DOWN : OUTPUT_SLOTS;
	}

	public int getFuel() {
		return fuel;
	}

	public int getCurrentFuel() {
		return currentFuel;
	}

	public void setFuel(int fuel) {
		this.fuel = fuel;
	}

	public void setCurrentFuel(int currentFuel) {
		this.currentFuel = currentFuel;
	}
}