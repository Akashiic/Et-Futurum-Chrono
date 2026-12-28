package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.helpers.EditorData;
import ganymedes01.etfuturum.world.structure.StructureOrientation;
import ganymedes01.etfuturum.world.structure.StructureStorage;
import ganymedes01.etfuturum.world.structure.StructureTemplate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import java.util.ArrayList;
import java.util.List;

/**
 * The test is a structure that was saved with a structure block. There is no list of tests in this version, so the ID of the test is the name of the
 * structure and the time limit is saved here.
 */
public class TileEntityTestInstance extends TileEntityStructureArea {

	public static final String RESET = "reset";
	public static final String RUN = "run";
	public static final String SAVE = "save";

	private static final int[] OFFSET = {0, 1, 1};
	private static final int MAX_SIZE = 48;
	private static final int MAX_TIMEOUT = 1000000;
	/** How long the redstone in the structure can settle before the test starts. */
	private static final int SETUP_TICKS = 5;
	private static final double MESSAGE_DISTANCE = 64;

	private String test = "";
	private int[] size = {0, 0, 0};
	private int rotation;
	private boolean ignoresEntities;
	private int timeout = 100;
	private Status status = Status.CLEARED;
	private String error = "";
	private int ticks;

	private List<TileEntityTestBlock> findTestBlocks(TileEntityTestBlock.Mode mode) {
		List<TileEntityTestBlock> result = new ArrayList<>();
		int[] area = getArea();
		if (area == null) {
			return result;
		}
		for (TileEntityTestBlock tile : findTiles(TileEntityTestBlock.class, xCoord + area[0], zCoord + area[2], xCoord + area[3], zCoord + area[5])) {
			if (tile.yCoord >= yCoord + area[1] && tile.yCoord <= yCoord + area[4] && tile.getMode() == mode) {
				result.add(tile);
			}
		}
		return result;
	}

	/**
	 * Places the structure again, as it was saved.
	 */
	private boolean reset() {
		StructureTemplate template = StructureStorage.load(test);
		if (template == null) {
			return false;
		}
		size = new int[]{template.getSizeX(), template.getSizeY(), template.getSizeZ()};
		int[] area = getArea();
		if (area != null) {
			AxisAlignedBB box = AxisAlignedBB.getBoundingBox(xCoord + area[0], yCoord + area[1], zCoord + area[2], xCoord + area[3] + 1, yCoord + area[4] + 1, zCoord + area[5] + 1);
			for (Object object : worldObj.getEntitiesWithinAABB(Entity.class, box)) {
				if (!(object instanceof EntityPlayer)) {
					((Entity) object).setDead();
				}
			}
		}
		template.place(worldObj, xCoord + OFFSET[0], yCoord + OFFSET[1], zCoord + OFFSET[2], getOrientation(), !ignoresEntities, 1, worldObj.rand, false);
		status = Status.CLEARED;
		error = "";
		return true;
	}

	private boolean save() {
		if (rotation != 0 || size[0] < 1 || size[1] < 1 || size[2] < 1) {
			return false; //It would be saved in a different direction than it was built in
		}
		return StructureStorage.save(test, StructureTemplate.capture(worldObj, xCoord + OFFSET[0], yCoord + OFFSET[1], zCoord + OFFSET[2], size[0], size[1], size[2], !ignoresEntities,
				block -> block == ModBlocks.STRUCTURE_VOID.get()));
	}

	private void start() {
		int starts = findTestBlocks(TileEntityTestBlock.Mode.START).size();
		if (starts != 1) {
			fail(new ChatComponentTranslation(starts == 0 ? "test_block.error.missing" : "test_block.error.too_many", new ChatComponentTranslation("test_block.mode.start")));
		} else if (findTestBlocks(TileEntityTestBlock.Mode.ACCEPT).isEmpty()) {
			fail(new ChatComponentTranslation("test_block.error.missing", new ChatComponentTranslation("test_block.mode.accept")));
		} else {
			ticks = -SETUP_TICKS;
			status = Status.RUNNING;
			markForSync();
		}
	}

	private void fail(IChatComponent reason) {
		status = Status.FAILED;
		error = reason.getUnformattedText();
		IChatComponent message = new ChatComponentTranslation("test_instance.description.failed", reason);
		message.getChatStyle().setColor(EnumChatFormatting.RED);
		finish(message);
	}

	private void finish(IChatComponent message) {
		markForSync();
		for (Object object : worldObj.playerEntities) {
			EntityPlayer player = (EntityPlayer) object;
			if (player.getDistanceSq(xCoord, yCoord, zCoord) <= MESSAGE_DISTANCE * MESSAGE_DISTANCE) {
				player.addChatComponentMessage(message);
			}
		}
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (worldObj.isRemote || status != Status.RUNNING) {
			return;
		}
		ticks++;
		markDirty();
		if (ticks == 0) {
			for (TileEntityTestBlock.Mode mode : TileEntityTestBlock.Mode.VALUES) {
				findTestBlocks(mode).forEach(TileEntityTestBlock::reset);
			}
			findTestBlocks(TileEntityTestBlock.Mode.START).forEach(TileEntityTestBlock::trigger);
		} else if (ticks > 0) {
			for (TileEntityTestBlock tile : findTestBlocks(TileEntityTestBlock.Mode.FAIL)) {
				if (tile.isTriggered()) {
					fail(new ChatComponentText(tile.getMessage()));
					return;
				}
			}
			if (findTestBlocks(TileEntityTestBlock.Mode.ACCEPT).stream().anyMatch(TileEntityTestBlock::isTriggered)) {
				status = Status.PASSED;
				IChatComponent message = new ChatComponentTranslation("test_instance_block.passed", test);
				message.getChatStyle().setColor(EnumChatFormatting.GREEN);
				finish(message);
			} else if (ticks >= timeout) {
				fail(new ChatComponentTranslation("test_instance_block.timeout", timeout));
			}
		}
	}

	@Override
	public Editor getEditor() {
		return Editor.TEST_INSTANCE_BLOCK;
	}

	@Override
	public NBTTagCompound getEditorData() {
		NBTTagCompound data = new NBTTagCompound();
		writeSettings(data);
		data.setByte("status", (byte) status.ordinal());
		data.setString("error_message", error);
		return data;
	}

	@Override
	public void applyEditorData(EntityPlayer player, String action, NBTTagCompound data) {
		test = EditorData.getString(data, "test", StructureStorage.MAX_NAME_LENGTH);
		String[] axes = {"X", "Y", "Z"};
		for (int i = 0; i < axes.length; i++) {
			size[i] = EditorData.getInteger(data, "size" + axes[i], size[i], 0, MAX_SIZE);
		}
		rotation = EditorData.getInteger(data, "rotation", rotation, 0, StructureOrientation.ROTATIONS - 1);
		ignoresEntities = data.getBoolean("ignore_entities");
		timeout = EditorData.getInteger(data, "timeout", timeout, 1, MAX_TIMEOUT);
		switch (action) {
			case RESET -> {
				if (reset()) {
					player.addChatComponentMessage(new ChatComponentTranslation("test_instance_block.reset_success", test));
				} else {
					sendError(player, "no_test_structure");
				}
			}
			case RUN -> {
				if (reset()) {
					player.addChatComponentMessage(new ChatComponentTranslation("test_instance_block.starting", test));
					start();
				} else {
					sendError(player, "no_test_structure");
				}
			}
			case SAVE -> {
				if (save()) {
					player.addChatComponentMessage(new ChatComponentTranslation("structure_block.save_success", test));
				} else {
					sendError(player, "unable_to_save");
				}
			}
			default -> {
			}
		}
		markForSync();
	}

	private void sendError(EntityPlayer player, String key) {
		IChatComponent message = new ChatComponentTranslation("test_instance_block.error." + key, xCoord, yCoord, zCoord);
		message.getChatStyle().setColor(EnumChatFormatting.RED);
		player.addChatComponentMessage(message);
	}

	@Override
	public int getOutlineColor() {
		return OUTLINE_COLOR;
	}

	/**
	 * @return The color of the beam above the block, or null if it has none
	 */
	public float[] getBeamColor() {
		return status.beamColor;
	}

	@Override
	public boolean showsInvisibleBlocks() {
		return false;
	}

	@Override
	protected int[] getOffset() {
		return OFFSET;
	}

	@Override
	protected int[] getSize() {
		return size;
	}

	@Override
	protected StructureOrientation getOrientation() {
		return new StructureOrientation(rotation, StructureOrientation.NO_MIRROR);
	}

	private void writeSettings(NBTTagCompound nbt) {
		nbt.setString("test", test);
		nbt.setInteger("sizeX", size[0]);
		nbt.setInteger("sizeY", size[1]);
		nbt.setInteger("sizeZ", size[2]);
		nbt.setByte("rotation", (byte) rotation);
		nbt.setBoolean("ignore_entities", ignoresEntities);
		nbt.setInteger("timeout", timeout);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		writeSettings(nbt);
		nbt.setByte("status", (byte) status.ordinal());
		nbt.setString("error_message", error);
		nbt.setInteger("ticks", ticks);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		test = nbt.getString("test");
		size = new int[]{EditorData.getInteger(nbt, "sizeX", 0, 0, MAX_SIZE), EditorData.getInteger(nbt, "sizeY", 0, 0, MAX_SIZE), EditorData.getInteger(nbt, "sizeZ", 0, 0, MAX_SIZE)};
		rotation = nbt.getByte("rotation") & StructureOrientation.ROTATIONS - 1;
		ignoresEntities = nbt.getBoolean("ignore_entities");
		timeout = EditorData.getInteger(nbt, "timeout", timeout, 1, MAX_TIMEOUT);
		status = Status.VALUES[EditorData.getInteger(nbt, "status", 0, 0, Status.VALUES.length - 1)];
		error = nbt.getString("error_message");
		ticks = nbt.getInteger("ticks");
	}

	public enum Status {
		CLEARED(null),
		RUNNING(new float[]{128 / 255F, 128 / 255F, 128 / 255F}),
		PASSED(new float[]{0, 1, 0}),
		FAILED(new float[]{1, 0, 0});

		public static final Status[] VALUES = values();

		private final float[] beamColor;

		Status(float[] beamColor) {
			this.beamColor = beamColor;
		}
	}
}
