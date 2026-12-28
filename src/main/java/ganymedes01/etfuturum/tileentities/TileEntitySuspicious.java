package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.LootCategory;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;
import java.util.Random;

/**
 * Holds the item that is in a suspicious block, or the name of the loot it is taken from. The metadata of the block is how much of it can be seen.
 */
public class TileEntitySuspicious extends TileEntitySynced {

	private static final int STROKES = 10;
	private static final int STROKE_COOLDOWN = 10;
	private static final int RESET_DELAY = 40;
	private static final int RESET_INTERVAL = 4;
	private static final int RESET_STROKES = 2;
	private static final int UPDATE_DELAY = 2;
	private static final int NO_SIDE = -1;

	private ItemStack item;
	private String lootTable = "";
	private long lootTableSeed;
	private int hitSide = NO_SIDE;
	private int strokes;
	private long resetTime;
	private long cooldownEnd;

	public ItemStack getItem() {
		return item;
	}

	public void setItem(ItemStack item) {
		this.item = item;
		markForSync();
	}

	/**
	 * @param lootTable The name of a category of {@link net.minecraftforge.common.ChestGenHooks}
	 * @param seed      The seed for the item, or 0 for a random one
	 */
	public void setLootTable(String lootTable, long seed) {
		this.lootTable = lootTable;
		lootTableSeed = seed;
		markDirty();
	}

	/**
	 * @return The side the item comes out of, or null if nobody is brushing the block
	 */
	public ForgeDirection getHitSide() {
		return hitSide == NO_SIDE ? null : ForgeDirection.getOrientation(hitSide);
	}

	private int getDusted() {
		if (strokes == 0) {
			return 0;
		}
		return strokes < 3 ? 1 : strokes < 6 ? 2 : 3;
	}

	private void updateDusted() {
		if (getBlockMetadata() != getDusted()) {
			worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, getDusted(), 2);
		}
	}

	private void unpackLoot() {
		if (lootTable.isEmpty()) {
			return;
		}
		List<ItemStack> items = LootCategory.roll(lootTable, lootTableSeed == 0 ? worldObj.rand : new Random(lootTableSeed));
		item = items.isEmpty() ? null : items.get(0);
		lootTable = "";
		lootTableSeed = 0;
	}

	/**
	 * One stroke of the brush.
	 *
	 * @param finished The block that is left when the item is out
	 * @return If the item came out
	 */
	public boolean brush(int side, Block finished, String sound) {
		long time = worldObj.getTotalWorldTime();
		boolean started = hitSide == NO_SIDE;
		if (started) {
			hitSide = side;
		}
		resetTime = time + RESET_DELAY;
		if (time < cooldownEnd) {
			return false;
		}
		cooldownEnd = time + STROKE_COOLDOWN;
		unpackLoot();
		strokes++;
		if (strokes >= STROKES) {
			dropContent();
			worldObj.playAuxSFX(2001, xCoord, yCoord, zCoord, Block.getIdFromBlock(getBlockType()) + (getDusted() << 12));
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":" + sound + ".complete", 1, 1);
			worldObj.setBlock(xCoord, yCoord, zCoord, finished);
			return true;
		}
		worldObj.scheduleBlockUpdate(xCoord, yCoord, zCoord, getBlockType(), UPDATE_DELAY);
		updateDusted();
		if (started) {
			markForSync();
		} else {
			markDirty();
		}
		return false;
	}

	/**
	 * Before the first stroke it isn't known yet.
	 */
	public boolean hasSherd() {
		return item != null && ModItems.POTTERY_SHERD.isEnabled() && item.getItem() == ModItems.POTTERY_SHERD.get();
	}

	private void dropContent() {
		if (item != null) {
			ForgeDirection side = ForgeDirection.getOrientation(hitSide);
			dropItem(worldObj, xCoord + 0.5D + side.offsetX * 0.65D, yCoord + 0.4D + side.offsetY * 0.75D, zCoord + 0.5D + side.offsetZ * 0.65D, item);
			item = null;
		}
	}

	/**
	 * The item goes back into the block if nobody brushes it anymore.
	 */
	public void checkReset() {
		if (strokes == 0) {
			return;
		}
		long time = worldObj.getTotalWorldTime();
		if (time >= resetTime) {
			strokes = Math.max(0, strokes - RESET_STROKES);
			updateDusted();
			resetTime = time + RESET_INTERVAL;
		}
		if (strokes == 0) {
			hitSide = NO_SIDE;
			resetTime = 0;
			cooldownEnd = 0;
			markForSync();
		} else {
			worldObj.scheduleBlockUpdate(xCoord, yCoord, zCoord, getBlockType(), UPDATE_DELAY);
		}
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		item = nbt.hasKey("item", Constants.NBT.TAG_COMPOUND) ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("item")) : null;
		lootTable = nbt.getString("LootTable");
		lootTableSeed = nbt.getLong("LootTableSeed");
		hitSide = nbt.hasKey("hit_direction") ? nbt.getInteger("hit_direction") : NO_SIDE;
		strokes = nbt.getInteger("brush_count");
		resetTime = nbt.getLong("brush_reset");
		cooldownEnd = nbt.getLong("brush_cooldown");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		if (item != null) {
			nbt.setTag("item", item.writeToNBT(new NBTTagCompound()));
		}
		if (!lootTable.isEmpty()) {
			nbt.setString("LootTable", lootTable);
			nbt.setLong("LootTableSeed", lootTableSeed);
		}
		if (hitSide != NO_SIDE) {
			nbt.setInteger("hit_direction", hitSide);
		}
		nbt.setInteger("brush_count", strokes);
		nbt.setLong("brush_reset", resetTime);
		nbt.setLong("brush_cooldown", cooldownEnd);
	}
}
