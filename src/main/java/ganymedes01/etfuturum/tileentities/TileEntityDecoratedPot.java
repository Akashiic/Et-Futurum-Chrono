package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.items.ItemPotterySherd;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;

import java.util.Arrays;

public class TileEntityDecoratedPot extends TileEntityItemHolder {

	public static final int EVENT_WOBBLE = 1;
	public static final int SIDES = 4;
	private static final String SHERDS_TAG = "sherds";
	private static final int POSITIVE_DURATION = 7;
	private static final int NEGATIVE_DURATION = 10;

	/** The patterns of the back, left, right and front. */
	private String[] sherds = getPlainSherds();
	private boolean cracked;
	private boolean positiveWobble;
	private static final int DUST_PARTICLES = 7;
	private long wobbleStart = Long.MIN_VALUE;

	public TileEntityDecoratedPot() {
		super(1);
	}

	private static String[] getPlainSherds() {
		String[] sherds = new String[SIDES];
		Arrays.fill(sherds, ItemPotterySherd.BRICK);
		return sherds;
	}

	public static String[] readSherds(NBTTagCompound nbt) {
		String[] sherds = getPlainSherds();
		if (nbt != null) {
			NBTTagList list = nbt.getTagList(SHERDS_TAG, Constants.NBT.TAG_STRING);
			for (int i = 0; i < Math.min(SIDES, list.tagCount()); i++) {
				sherds[i] = list.getStringTagAt(i);
			}
		}
		return sherds;
	}

	private static void writeSherds(NBTTagCompound nbt, String[] sherds) {
		NBTTagList list = new NBTTagList();
		for (String sherd : sherds) {
			list.appendTag(new NBTTagString(sherd));
		}
		nbt.setTag(SHERDS_TAG, list);
	}

	/**
	 * Pots without patterns get no data, so that they stack with each other.
	 */
	public static ItemStack withSherds(ItemStack pot, String[] sherds) {
		if (!Arrays.equals(sherds, getPlainSherds())) {
			NBTTagCompound nbt = new NBTTagCompound();
			writeSherds(nbt, sherds);
			pot.setTagCompound(nbt);
		}
		return pot;
	}

	public String[] getSherds() {
		return sherds;
	}

	public void setSherds(String[] sherds) {
		this.sherds = sherds;
	}

	/**
	 * @return If it breaks into its parts instead of dropping as a whole
	 */
	public boolean isCracked() {
		return cracked;
	}

	public void crack() {
		cracked = true;
	}

	/**
	 * @return How much of the movement is over, from 0 to 1, or a negative number if it doesn't move
	 */
	public float getWobbleProgress(float partialTicks) {
		if (worldObj == null || wobbleStart == Long.MIN_VALUE) {
			return -1;
		}
		float progress = (worldObj.getTotalWorldTime() - wobbleStart + partialTicks) / (positiveWobble ? POSITIVE_DURATION : NEGATIVE_DURATION);
		return progress > 1 ? -1 : progress;
	}

	/**
	 * @return If the last movement was because of an item that was put in
	 */
	public boolean isPositiveWobble() {
		return positiveWobble;
	}

	@Override
	public boolean receiveClientEvent(int id, int value) {
		if (id != EVENT_WOBBLE) {
			return false;
		}
		positiveWobble = value == 1;
		wobbleStart = worldObj.getTotalWorldTime();
		if (positiveWobble && worldObj.isRemote) {
			for (int i = 0; i < DUST_PARTICLES; i++) {
				CustomParticles.spawnDustPlume(worldObj, xCoord + 0.5D, yCoord + 1.2D, zCoord + 0.5D);
			}
		}
		return true;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeSherds(nbt, sherds);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		sherds = readSherds(nbt);
	}
}
