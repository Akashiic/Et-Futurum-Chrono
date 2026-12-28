package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.ModernBlockNames;
import ganymedes01.etfuturum.core.utils.helpers.NbtValues;
import ganymedes01.etfuturum.core.utils.structurenbt.EFRBlockStateConverter;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.Map;

/**
 * Shows a block, with the format of the newer version or with the name of the block and its metadata, as in the command /setblock:
 * <pre>
 * /summon etfuturum.block_display ~ ~ ~ {block_state:{id:"furnace",properties:{facing:"east"}}}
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
		NBTTagCompound state = nbt.getCompoundTag("block_state");
		if (state.hasKey("Name")) {
			name = state.getString("Name");
			Block named = Block.getBlockFromName(name);
			if (named != null && !state.hasKey("properties")) {
				setBlock(named, NbtValues.getInt(state, "Metadata", 0));
				return;
			}
		} else if (state.hasKey("id")) {
			name = state.getString("id");
		}
		setModernBlock(name, state.getCompoundTag("properties"));
	}

	private void setModernBlock(String name, NBTTagCompound properties) {
		Map<String, String> values = new HashMap<>();
		for (Object key : properties.func_150296_c()) {
			values.put((String) key, properties.getString((String) key));
		}
		String fullName = name.indexOf(':') < 0 ? "minecraft:" + name : name;
		if (!fullName.startsWith("minecraft:")) {
			setBlock(Block.getBlockFromName(name), 0);
			return;
		}
		Pair<Block, Integer> variant = ModernBlockNames.find(fullName.substring(fullName.indexOf(':') + 1));
		Block converted = EFRBlockStateConverter.INSTANCE.getBlockFromNamespace(fullName, values);
		if (variant != null && (values.isEmpty() || variant.getLeft() != converted)) {
			setBlock(variant.getLeft(), variant.getRight());
		} else {
			setBlock(converted, EFRBlockStateConverter.INSTANCE.getMetaFromStateWithSubtypeAdditions(fullName, values, ForgeDirection.NORTH));
		}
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
