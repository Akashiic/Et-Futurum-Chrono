package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockTestBlock;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.helpers.EditorData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Remembers if it got a redstone signal, until the test instance block that runs the test asks for it.
 */
public class TileEntityTestBlock extends TileEntitySynced implements IEditableTile {

	private static final int MAX_MESSAGE_LENGTH = 128;

	private String message = "";
	private boolean powered;
	private boolean triggered;

	public Mode getMode() {
		return BlockTestBlock.getMode(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	public String getMessage() {
		return message;
	}

	public boolean isTriggered() {
		return triggered;
	}

	public void reset() {
		triggered = false;
		markDirty();
	}

	public void setPowered(boolean powered) {
		if (powered != this.powered) {
			this.powered = powered;
			markDirty();
			if (powered) {
				trigger();
			}
		}
	}

	public void trigger() {
		triggered = true;
		markDirty();
		Mode mode = getMode();
		if (mode == Mode.START && getBlockType() instanceof BlockTestBlock block) {
			block.sendSignal(worldObj, xCoord, yCoord, zCoord);
		} else if (mode == Mode.LOG && !message.isEmpty()) {
			Logger.info("Test block at " + xCoord + ", " + yCoord + ", " + zCoord + ": " + message);
		}
	}

	@Override
	public Editor getEditor() {
		return Editor.TEST_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		NBTTagCompound data = new NBTTagCompound();
		data.setByte("mode", (byte) getMode().ordinal());
		data.setString("message", message);
		return data;
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		message = EditorData.getString(data, "message", MAX_MESSAGE_LENGTH);
		triggered = false;
		int mode = EditorData.getInteger(data, "mode", getMode().ordinal(), 0, Mode.VALUES.length - 1);
		worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, mode, 3);
		markForSync();
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		message = nbt.getString("message");
		powered = nbt.getBoolean("powered");
		triggered = nbt.getBoolean("triggered");
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setString("message", message);
		nbt.setBoolean("powered", powered);
		nbt.setBoolean("triggered", triggered);
	}

	public enum Mode {
		START,
		LOG,
		FAIL,
		ACCEPT;

		public static final Mode[] VALUES = values();
	}
}
