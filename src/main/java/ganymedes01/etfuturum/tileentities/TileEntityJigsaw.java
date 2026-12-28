package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.blocks.BlockJigsaw;
import ganymedes01.etfuturum.core.utils.helpers.EditorData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Only knows its settings, for mods that generate structures. This version of the game has no pools of structure parts.
 */
public class TileEntityJigsaw extends TileEntitySynced implements IEditableTile {

	private static final int MAX_LENGTH = 128;
	private static final int MAX_STATE_LENGTH = 256;
	private static final int MAX_PRIORITY = 9999;
	private static final String EMPTY = "minecraft:empty";

	private String name = EMPTY;
	private String target = EMPTY;
	private String pool = EMPTY;
	private String finalState = "minecraft:air";
	/** If the part that is attached can be turned, only for a vertical front. */
	private boolean rollable = true;
	private int selectionPriority;
	private int placementPriority;

	@Override
	public Editor getEditor() {
		return Editor.JIGSAW;
	}

	@Override
	public NBTTagCompound getEditorData() {
		NBTTagCompound data = new NBTTagCompound();
		writeSettings(data);
		data.setBoolean("vertical", BlockJigsaw.isVertical(getBlockMetadata()));
		return data;
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		readSettings(data);
		markForSync();
	}

	private void writeSettings(NBTTagCompound nbt) {
		nbt.setString("name", name);
		nbt.setString("target", target);
		nbt.setString("pool", pool);
		nbt.setString("final_state", finalState);
		nbt.setBoolean("rollable", rollable);
		nbt.setInteger("selection_priority", selectionPriority);
		nbt.setInteger("placement_priority", placementPriority);
	}

	private void readSettings(NBTTagCompound nbt) {
		name = EditorData.getString(nbt, "name", MAX_LENGTH);
		target = EditorData.getString(nbt, "target", MAX_LENGTH);
		pool = EditorData.getString(nbt, "pool", MAX_LENGTH);
		finalState = EditorData.getString(nbt, "final_state", MAX_STATE_LENGTH);
		rollable = nbt.getBoolean("rollable");
		selectionPriority = EditorData.getInteger(nbt, "selection_priority", selectionPriority, -MAX_PRIORITY, MAX_PRIORITY);
		placementPriority = EditorData.getInteger(nbt, "placement_priority", placementPriority, -MAX_PRIORITY, MAX_PRIORITY);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		readSettings(nbt);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeSettings(nbt);
	}
}
