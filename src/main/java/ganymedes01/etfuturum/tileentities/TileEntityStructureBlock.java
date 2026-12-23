package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockStructureBlock;
import ganymedes01.etfuturum.core.utils.helpers.EditorData;
import ganymedes01.etfuturum.world.structure.StructureOrientation;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import ganymedes01.etfuturum.world.structure.StructureTemplate;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;

import java.util.Random;

/**
 * Saves a part of the world as a file and loads it again.
 */
public class TileEntityStructureBlock extends TileEntityStructureArea {

	public static final String SAVE = "save";
	public static final String LOAD = "load";
	public static final String DETECT = "detect";

	private static final int MAX_SIZE = 48;
	private static final int CORNER_DISTANCE = 80;
	private static final int MAX_METADATA_LENGTH = 128;
	private static final int OUTLINE_COLOR = 0xE5E5E5;

	private String name = "";
	private String metadata = "";
	private int[] offset = {0, 1, 0};
	private int[] size = {0, 0, 0};
	private int rotation;
	private int mirror;
	private boolean ignoresEntities = true;
	private boolean strict;
	private boolean powered;
	private boolean showsInvisibleBlocks;
	private boolean showsBoundingBox = true;
	private float integrity = 1;
	private long seed;

	private Mode getMode() {
		return BlockStructureBlock.getMode(getBlockMetadata());
	}

	/**
	 * A redstone signal does the same as the button.
	 */
	public void setPowered(boolean powered) {
		if (powered == this.powered) {
			return;
		}
		this.powered = powered;
		markDirty();
		if (powered) {
			switch (getMode()) {
				case SAVE -> save();
				case LOAD -> load(true);
				default -> {
				}
			}
		}
	}

	private boolean save() {
		if (size[0] < 1 || size[1] < 1 || size[2] < 1) {
			return false;
		}
		return StructureStorage.save(name, StructureTemplate.capture(worldObj, xCoord + offset[0], yCoord + offset[1], zCoord + offset[2], size[0], size[1], size[2], !ignoresEntities,
				block -> block == ModBlocks.STRUCTURE_VOID.get()));
	}

	/**
	 * @param always False to only take over the size of the structure if it is a different one
	 */
	private LoadResult load(boolean always) {
		StructureTemplate template = StructureStorage.load(name);
		if (template == null) {
			return LoadResult.NOT_FOUND;
		}
		boolean sameSize = size[0] == template.getSizeX() && size[1] == template.getSizeY() && size[2] == template.getSizeZ();
		if (!sameSize) {
			size = new int[]{template.getSizeX(), template.getSizeY(), template.getSizeZ()};
			markForSync();
			if (!always) {
				return LoadResult.PREPARED;
			}
		}
		template.place(worldObj, xCoord + offset[0], yCoord + offset[1], zCoord + offset[2], getOrientation(), !ignoresEntities, integrity, seed == 0 ? worldObj.rand : new Random(seed), strict);
		return LoadResult.LOADED;
	}

	/**
	 * Finds the size with structure blocks at the corners that have the same name. With only one the other corner is this block.
	 */
	private boolean detectSize() {
		int[] min = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
		int[] max = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		int corners = 0;
		for (TileEntityStructureBlock corner : findTiles(TileEntityStructureBlock.class, xCoord - CORNER_DISTANCE, zCoord - CORNER_DISTANCE, xCoord + CORNER_DISTANCE, zCoord + CORNER_DISTANCE)) {
			if (corner.name.equals(name) && corner.getMode() == Mode.CORNER) {
				include(min, max, corner);
				corners++;
			}
		}
		if (corners == 0) {
			return false;
		}
		if (corners == 1) {
			include(min, max, this);
		}
		if (max[0] - min[0] < 2 || max[1] - min[1] < 2 || max[2] - min[2] < 2) {
			return false;
		}
		offset = new int[]{min[0] - xCoord + 1, min[1] - yCoord + 1, min[2] - zCoord + 1};
		for (int i = 0; i < size.length; i++) {
			size[i] = Math.min(max[i] - min[i] - 1, MAX_SIZE);
		}
		return true;
	}

	private static void include(int[] min, int[] max, TileEntityStructureBlock tile) {
		int[] position = {tile.xCoord, tile.yCoord, tile.zCoord};
		for (int i = 0; i < position.length; i++) {
			min[i] = Math.min(min[i], position[i]);
			max[i] = Math.max(max[i], position[i]);
		}
	}

	@Override
	public Editor getEditor() {
		return Editor.STRUCTURE_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		NBTTagCompound data = new NBTTagCompound();
		writeSettings(data);
		data.setByte("mode", (byte) getMode().ordinal());
		return data;
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		name = EditorData.getString(data, "name", StructureStorage.MAX_NAME_LENGTH);
		metadata = EditorData.getString(data, "metadata", MAX_METADATA_LENGTH);
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			offset[i] = EditorData.getInteger(data, "pos" + axes[i], offset[i], -MAX_SIZE, MAX_SIZE);
			size[i] = EditorData.getInteger(data, "size" + axes[i], size[i], 0, MAX_SIZE);
		}
		rotation = EditorData.getInteger(data, "rotation", rotation, 0, StructureOrientation.ROTATIONS - 1);
		mirror = EditorData.getInteger(data, "mirror", mirror, 0, StructureOrientation.MIRRORS - 1);
		ignoresEntities = data.getBoolean("ignoreEntities");
		strict = data.getBoolean("strict");
		showsInvisibleBlocks = data.getBoolean("showair");
		showsBoundingBox = data.getBoolean("showboundingbox");
		integrity = EditorData.getFloat(data, "integrity", integrity, 0, 1);
		seed = EditorData.getLong(data, "seed", seed);
		BlockStructureBlock.setMode(worldObj, xCoord, yCoord, zCoord, Mode.VALUES[EditorData.getInteger(data, "mode", getMode().ordinal(), 0, Mode.VALUES.length - 1)]);
		if (!action.equals(DONE)) {
			String result = StructureStorage.isValidName(name) ? doAction(action) : "invalid_structure_name";
			if (result != null) {
				player.addChatComponentMessage(new ChatComponentTranslation("structure_block." + result, name));
			}
		}
		markForSync();
	}

	/**
	 * @return The end of the key for the message
	 */
	private String doAction(String action) {
		return switch (action) {
			case SAVE -> save() ? "save_success" : "save_failure";
			case LOAD -> switch (load(false)) {
				case LOADED -> "load_success";
				case PREPARED -> "load_prepare";
				case NOT_FOUND -> "load_not_found";
			};
			case DETECT -> detectSize() ? "size_success" : "size_failure";
			default -> null;
		};
	}

	@Override
	public int getOutlineColor() {
		Mode mode = getMode();
		return mode == Mode.SAVE || mode == Mode.LOAD && showsBoundingBox ? OUTLINE_COLOR : -1;
	}

	@Override
	public boolean showsInvisibleBlocks() {
		return showsInvisibleBlocks && getMode() == Mode.SAVE;
	}

	@Override
	protected int[] getOffset() {
		return offset;
	}

	@Override
	protected int[] getSize() {
		return size;
	}

	@Override
	protected StructureOrientation getOrientation() {
		return getMode() == Mode.LOAD ? new StructureOrientation(rotation, mirror) : StructureOrientation.NONE;
	}

	private void writeSettings(NBTTagCompound nbt) {
		nbt.setString("name", name);
		nbt.setString("metadata", metadata);
		nbt.setInteger("posX", offset[0]);
		nbt.setInteger("posY", offset[1]);
		nbt.setInteger("posZ", offset[2]);
		nbt.setInteger("sizeX", size[0]);
		nbt.setInteger("sizeY", size[1]);
		nbt.setInteger("sizeZ", size[2]);
		nbt.setByte("rotation", (byte) rotation);
		nbt.setByte("mirror", (byte) mirror);
		nbt.setBoolean("ignoreEntities", ignoresEntities);
		nbt.setBoolean("strict", strict);
		nbt.setBoolean("showair", showsInvisibleBlocks);
		nbt.setBoolean("showboundingbox", showsBoundingBox);
		nbt.setFloat("integrity", integrity);
		nbt.setString("seed", Long.toString(seed));
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeSettings(nbt);
		nbt.setBoolean("powered", powered);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		name = nbt.getString("name");
		metadata = nbt.getString("metadata");
		offset = new int[]{EditorData.getInteger(nbt, "posX", 0, -MAX_SIZE, MAX_SIZE), EditorData.getInteger(nbt, "posY", 1, -MAX_SIZE, MAX_SIZE), EditorData.getInteger(nbt, "posZ", 0, -MAX_SIZE, MAX_SIZE)};
		size = new int[]{EditorData.getInteger(nbt, "sizeX", 0, 0, MAX_SIZE), EditorData.getInteger(nbt, "sizeY", 0, 0, MAX_SIZE), EditorData.getInteger(nbt, "sizeZ", 0, 0, MAX_SIZE)};
		rotation = nbt.getByte("rotation") & StructureOrientation.ROTATIONS - 1;
		mirror = EditorData.getInteger(nbt, "mirror", 0, 0, StructureOrientation.MIRRORS - 1);
		ignoresEntities = !nbt.hasKey("ignoreEntities") || nbt.getBoolean("ignoreEntities");
		strict = nbt.getBoolean("strict");
		powered = nbt.getBoolean("powered");
		showsInvisibleBlocks = nbt.getBoolean("showair");
		showsBoundingBox = !nbt.hasKey("showboundingbox") || nbt.getBoolean("showboundingbox");
		integrity = EditorData.getFloat(nbt, "integrity", 1, 0, 1);
		seed = EditorData.getLong(nbt, "seed", 0);
	}

	private enum LoadResult {
		LOADED,
		PREPARED,
		NOT_FOUND
	}

	public enum Mode {
		SAVE,
		LOAD,
		CORNER,
		DATA;

		public static final Mode[] VALUES = values();
	}
}
