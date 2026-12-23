package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockCampfire;
import ganymedes01.etfuturum.core.utils.HorizontalFacing;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.Arrays;

/**
 * Cooks up to four items at the same time. Hoppers can't use it.
 */
public class TileEntityCampfire extends TileEntitySynced {

	public static final int SIZE = 4;
	public static final float ITEM_OFFSET = 0.3125F;
	private static final int COOKING_TIME = 600;
	private static final int COOLING_SPEED = 2;

	private final ItemStack[] items = new ItemStack[SIZE];
	private final int[] progress = new int[SIZE];

	/**
	 * @return What the item is after it was cooked, or null if it isn't food that can be cooked
	 */
	public static ItemStack getResult(ItemStack stack) {
		ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(stack);
		return result != null && result.getItem() instanceof ItemFood ? result : null;
	}

	public ItemStack getItem(int slot) {
		return items[slot];
	}

	/**
	 * Puts a copy of the item on the fire.
	 *
	 * @return If there was space
	 */
	public boolean addFood(ItemStack stack) {
		for (int i = 0; i < SIZE; i++) {
			if (items[i] == null) {
				items[i] = stack.copy();
				items[i].stackSize = 1;
				progress[i] = 0;
				markForSync();
				return true;
			}
		}
		return false;
	}

	public void dropItems() {
		for (int i = 0; i < SIZE; i++) {
			dropItem(items[i]);
			items[i] = null;
		}
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		boolean lit = BlockCampfire.isLit(getBlockMetadata());
		if (worldObj.isRemote) {
			if (lit) {
				spawnSmoke();
			}
			return;
		}
		for (int i = 0; i < SIZE; i++) {
			if (items[i] == null) {
				continue;
			}
			if (!lit) {
				progress[i] = Math.max(0, progress[i] - COOLING_SPEED);
			} else if (++progress[i] >= COOKING_TIME) {
				ItemStack result = getResult(items[i]);
				dropItem(result == null ? items[i] : result.copy());
				items[i] = null;
				progress[i] = 0;
				markForSync();
			}
		}
	}

	private void spawnSmoke() {
		if (worldObj.rand.nextFloat() < 0.11F) {
			boolean signal = BlockCampfire.isSignalFire(worldObj, xCoord, yCoord, zCoord);
			for (int i = worldObj.rand.nextInt(2) + 2; i > 0; i--) {
				BlockCampfire.spawnSmoke(worldObj, xCoord, yCoord, zCoord, signal);
			}
		}
		for (int i = 0; i < SIZE; i++) {
			if (items[i] != null && worldObj.rand.nextFloat() < 0.2F) {
				ForgeDirection direction = HorizontalFacing.getDirection(getBlockMetadata() + i);
				ForgeDirection side = HorizontalFacing.getDirection(getBlockMetadata() + i + 1);
				double x = xCoord + 0.5D + (side.offsetX - direction.offsetX) * ITEM_OFFSET;
				double z = zCoord + 0.5D + (side.offsetZ - direction.offsetZ) * ITEM_OFFSET;
				for (int j = 0; j < 4; j++) {
					worldObj.spawnParticle("smoke", x, yCoord + 0.5D, z, 0, 5.0E-4D, 0);
				}
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		NBTTagList list = new NBTTagList();
		for (int i = 0; i < SIZE; i++) {
			if (items[i] != null) {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("Slot", (byte) i);
				items[i].writeToNBT(tag);
				list.appendTag(tag);
			}
		}
		nbt.setTag("Items", list);
		nbt.setIntArray("CookingTimes", progress);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		Arrays.fill(items, null);
		NBTTagList list = nbt.getTagList("Items", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			items[tag.getByte("Slot") & 3] = ItemStack.loadItemStackFromNBT(tag);
		}
		int[] times = nbt.getIntArray("CookingTimes");
		System.arraycopy(times, 0, progress, 0, Math.min(times.length, SIZE));
	}
}
