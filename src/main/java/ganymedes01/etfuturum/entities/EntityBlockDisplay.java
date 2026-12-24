package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

/**
 * Shows a block. This version has no block states, so the format is the name of the block and its metadata, as in the command /setblock:
 * <pre>
 * /summon etfuturum.block_display ~ ~ ~ {block_state:{Name:"minecraft:wool",Metadata:14}}
 * /summon etfuturum.block_display ~ ~ ~ {block_state:"minecraft:stone"}
 * </pre>
 * Unknown blocks are air, metadata that is not from 0 to 15 is 0. {@link EntityDisplay} has the other options.
 */
public class EntityBlockDisplay extends EntityDisplay {

	private static final int MAX_METADATA = 15;

	private Block block = Blocks.air;
	private int metadata;

	public EntityBlockDisplay(World world) {
		super(world);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(WATCHER_CONTENT, new ChunkCoordinates());
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		String name = nbt.getString("block_state");
		int data = 0;
		if (nbt.hasKey("block_state", 10)) {
			NBTTagCompound state = nbt.getCompoundTag("block_state");
			name = state.getString("Name");
			data = NbtValues.getInt(state, "Metadata", 0);
		}
		setBlock(Block.getBlockFromName(name), data);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		NBTTagCompound state = new NBTTagCompound();
		state.setString("Name", Block.blockRegistry.getNameForObject(block));
		state.setInteger("Metadata", metadata);
		nbt.setTag("block_state", state);
	}

	public void setBlock(Block block, int metadata) {
		this.block = block == null ? Blocks.air : block;
		this.metadata = metadata < 0 || metadata > MAX_METADATA ? 0 : metadata;
		syncInts(WATCHER_CONTENT, Block.getIdFromBlock(this.block), this.metadata, 0);
	}

	@Override
	protected void receiveContent(Object content, Object options) {
		ChunkCoordinates state = (ChunkCoordinates) content;
		block = Block.getBlockById(state.posX);
		metadata = state.posY & MAX_METADATA;
	}

	public Block getBlock() {
		return block;
	}

	public int getMetadata() {
		return metadata;
	}
}
