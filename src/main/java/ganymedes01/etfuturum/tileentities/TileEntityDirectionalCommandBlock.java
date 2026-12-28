package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockDirectionalCommandBlock;
import ganymedes01.etfuturum.core.utils.helpers.CommandBlocks;
import net.minecraft.block.Block;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.world.World;

/**
 * A command block that also knows if it needs a redstone signal and if the one behind it was successful.
 */
public class TileEntityDirectionalCommandBlock extends TileEntityCommandBlock implements ICommandBlockTile {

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

	@Override
	public boolean isAlwaysActive() {
		return alwaysActive;
	}

	@Override
	public void setAlwaysActive(boolean alwaysActive) {
		this.alwaysActive = alwaysActive;
	}

	/**
	 * @return If it doesn't have to wait for a redstone signal
	 */
	public boolean isActive() {
		return powered || alwaysActive;
	}

	@Override
	public boolean isConditional() {
		return BlockDirectionalCommandBlock.isConditional(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
	}

	@Override
	public void setConditional(boolean conditional) {
		BlockDirectionalCommandBlock.setConditional(worldObj, xCoord, yCoord, zCoord, conditional);
	}

	/**
	 * @return False if it is conditional and the command block behind it wasn't successful
	 */
	public boolean updateCondition() {
		return !isConditional() || CommandBlocks.wasSuccessful(worldObj, xCoord, yCoord, zCoord,
				BlockDirectionalCommandBlock.getFront(worldObj.getBlockMetadata(xCoord, yCoord, zCoord)).getOpposite());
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
		CommandBlocks.resetSuccessCount(getLogic());
		markDirty();
	}

	@Override
	public Editor getEditor() {
		return Editor.COMMAND_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		return CommandBlocks.getEditorData(this);
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		CommandBlocks.applyEditorData(this, player, data);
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
