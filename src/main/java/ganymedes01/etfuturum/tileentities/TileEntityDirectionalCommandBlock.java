package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.core.utils.helpers.EditorData;
import net.minecraft.block.Block;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * A command block that also knows if it needs a redstone signal and if the one behind it was successful.
 */
public class TileEntityDirectionalCommandBlock extends TileEntityCommandBlock implements IEditableTile {

	private static final String SUCCESS_COUNT = "SuccessCount";
	private static final int MAX_COMMAND_LENGTH = 32500;

	private boolean powered;
	private boolean alwaysActive;
	private long lastExecution = -1;

	private CommandBlockLogic getLogic() {
		return func_145993_a();
	}

	public void setPowered(boolean powered) {
		if (powered != this.powered) {
			this.powered = powered;
			markDirty();
		}
	}

	public void setAlwaysActive(boolean alwaysActive) {
		this.alwaysActive = alwaysActive;
	}

	/**
	 * @return If it doesn't have to wait for a redstone signal
	 */
	public boolean isActive() {
		return powered || alwaysActive;
	}

	private boolean isConditional() {
		return BlockDirectionalCommandBlock.isConditional(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	/**
	 * @return False if it is conditional and the command block behind it wasn't successful
	 */
	public boolean updateCondition() {
		if (!isConditional()) {
			return true;
		}
		ForgeDirection back = BlockDirectionalCommandBlock.getFront(worldObj.getBlockMetadata(xCoord, yCoord, zCoord)).getOpposite();
		return worldObj.getTileEntity(xCoord + back.offsetX, yCoord + back.offsetY, zCoord + back.offsetZ) instanceof TileEntityCommandBlock tile
				&& tile.func_145993_a().func_145760_g/*getSuccessCount*/() > 0;
	}

	/**
	 * Runs the command, which only is possible once per tick.
	 *
	 * @return False if it already ran in this tick
	 */
	public boolean execute() {
		long time = worldObj.getTotalWorldTime();
		if (time == lastExecution) {
			return false;
		}
		lastExecution = time;
		if (getLogic().func_145753_i/*getCommand*/().trim().isEmpty()) {
			resetSuccessCount();
		} else {
			getLogic().func_145755_a/*execute*/(worldObj);
		}
		markDirty();
		return true;
	}

	public void resetSuccessCount() {
		if (getLogic().func_145760_g/*getSuccessCount*/() != 0) {
			NBTTagCompound nbt = new NBTTagCompound();
			getLogic().func_145758_a/*writeToNBT*/(nbt);
			nbt.setInteger(SUCCESS_COUNT, 0);
			getLogic().func_145759_b/*readFromNBT*/(nbt);
			markDirty();
		}
	}

	@Override
	public Editor getEditor() {
		return Editor.COMMAND_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		NBTTagCompound data = new NBTTagCompound();
		data.setString("command", getLogic().func_145753_i/*getCommand*/());
		data.setString("output", getLogic().func_145749_h/*getLastOutput*/() == null ? "" : getLogic().func_145749_h/*getLastOutput*/().getUnformattedText());
		data.setBoolean("conditional", isConditional());
		data.setBoolean("always_active", alwaysActive);
		return data;
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		String command = EditorData.getString(data, "command", MAX_COMMAND_LENGTH);
		getLogic().func_145752_a/*setCommand*/(command);
		alwaysActive = data.getBoolean("always_active");
		BlockDirectionalCommandBlock.setConditional(worldObj, xCoord, yCoord, zCoord, data.getBoolean("conditional"));
		markDirty();
		if (getBlockType() instanceof BlockDirectionalCommandBlock block) {
			block.startIfActive(worldObj, xCoord, yCoord, zCoord, this);
		}
		if (!MinecraftServer.getServer().isCommandBlockEnabled()) {
			player.addChatComponentMessage(new ChatComponentTranslation("advMode.notEnabled"));
		} else if (!command.isEmpty()) {
			player.addChatComponentMessage(new ChatComponentTranslation("advMode.setCommand.success", command));
		}
	}

	/**
	 * The client gets the command when the GUI is opened.
	 */
	@Override
	public Packet getDescriptionPacket() {
		return null;
	}

	@Override
	public boolean canUpdate() {
		return false;
	}

	@Override
	public boolean shouldRefresh(Block oldBlock, Block newBlock, int oldMeta, int newMeta, World world, int x, int y, int z) {
		return oldBlock != newBlock;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		powered = nbt.getBoolean("powered");
		alwaysActive = nbt.getBoolean("auto");
		lastExecution = nbt.hasKey("LastExecution") ? nbt.getLong("LastExecution") : -1;
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("powered", powered);
		nbt.setBoolean("auto", alwaysActive);
		nbt.setLong("LastExecution", lastExecution);
	}
}
