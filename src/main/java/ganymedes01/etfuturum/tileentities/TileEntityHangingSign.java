package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.core.utils.DyeUtils;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraftforge.common.util.Constants;

import java.util.Arrays;
import java.util.UUID;

/**
 * A sign with text on both sides.
 */
public class TileEntityHangingSign extends TileEntitySynced {

	public static final int FRONT = 0;
	public static final int BACK = 1;
	public static final int LINES = 4;
	public static final int MAX_LINE_LENGTH = 90;
	private static final String[] TAG_NAMES = {"front_text", "back_text"};
	private static final int BLACK = 15;
	private static final double MAX_DISTANCE = 8;

	private final String[][] text = {createLines(), createLines()};
	private final int[] colors = {BLACK, BLACK};
	private boolean waxed;
	/** The player who may change the text at the moment. */
	private UUID editor;

	private static String[] createLines() {
		String[] lines = new String[LINES];
		Arrays.fill(lines, "");
		return lines;
	}

	public String[] getText(int side) {
		return text[side];
	}

	/**
	 * @return The same number as for wool
	 */
	public int getColor(int side) {
		return colors[side];
	}

	/**
	 * Called when a player clicks on the sign.
	 */
	public boolean use(EntityPlayer player, int side) {
		ItemStack stack = player.getHeldItem();
		if (worldObj.isRemote) {
			return true;
		}
		if (waxed) {
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.hanging_sign.waxed_interact_fail", 1, 1);
			return true;
		}
		int color = DyeUtils.getWoolColor(stack);
		boolean wax = stack != null && IDegradable.isWaxableMaterial(stack);
		if (color >= 0 && hasText(side)) {
			if (colors[side] == color) {
				return true;
			}
			colors[side] = color;
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":item.dye.use", 1, 1);
		} else if (wax) {
			waxed = true;
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":item.honeycomb.wax_on", 1, 1);
		} else {
			startEditing(player, side);
			return true;
		}
		if (!player.capabilities.isCreativeMode) {
			stack.stackSize--;
		}
		markForSync();
		return true;
	}

	private boolean hasText(int side) {
		for (String line : text[side]) {
			if (!line.isEmpty()) {
				return true;
			}
		}
		return false;
	}

	private boolean isEditorBusy() {
		EntityPlayer player = editor == null ? null : worldObj.func_152378_a/*getPlayerByUUID*/(editor);
		return player != null && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= MAX_DISTANCE * MAX_DISTANCE;
	}

	public void startEditing(EntityPlayer player, int side) {
		if (player instanceof EntityPlayerMP && (player.getUniqueID().equals(editor) || !isEditorBusy())) {
			editor = player.getUniqueID();
			EtFuturum.networkWrapper.sendTo(new HangingSignOpenMessage(this, side), (EntityPlayerMP) player);
		}
	}

	/**
	 * Called when a player has finished editing.
	 */
	public void setText(EntityPlayer player, int side, String[] lines) {
		if (waxed || !player.getUniqueID().equals(editor)) {
			return;
		}
		editor = null;
		for (int i = 0; i < LINES; i++) {
			String line = ChatAllowedCharacters.filerAllowedCharacters(lines[i]);
			text[side][i] = line.length() > MAX_LINE_LENGTH ? line.substring(0, MAX_LINE_LENGTH) : line;
		}
		markForSync();
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		for (int side = FRONT; side <= BACK; side++) {
			NBTTagCompound tag = new NBTTagCompound();
			NBTTagList messages = new NBTTagList();
			for (String line : text[side]) {
				messages.appendTag(new NBTTagString(line));
			}
			tag.setTag("messages", messages);
			tag.setByte("color", (byte) colors[side]);
			nbt.setTag(TAG_NAMES[side], tag);
		}
		nbt.setBoolean("is_waxed", waxed);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		for (int side = FRONT; side <= BACK; side++) {
			NBTTagCompound tag = nbt.getCompoundTag(TAG_NAMES[side]);
			NBTTagList messages = tag.getTagList("messages", Constants.NBT.TAG_STRING);
			for (int i = 0; i < LINES; i++) {
				text[side][i] = messages.getStringTagAt(i);
			}
			colors[side] = tag.hasKey("color") ? tag.getByte("color") & 15 : BLACK;
		}
		waxed = nbt.getBoolean("is_waxed");
	}
}
