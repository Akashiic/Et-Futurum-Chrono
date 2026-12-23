package ganymedes01.etfuturum.world.structure;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;

/**
 * Blocks and entities that can be placed in the world again. Blocks are saved with their names, so it also works in other worlds. The format is
 * not the same as in newer versions, because the blocks have a metadata here.
 */
public class StructureTemplate {

	private static final int UPDATE_CLIENTS = 2;
	private static final String[] ID_TAGS = {"UUIDMost", "UUIDLeast"};

	private int sizeX;
	private int sizeY;
	private int sizeZ;
	private final List<BlockEntry> blocks = new ArrayList<>();
	private final List<NBTTagCompound> entities = new ArrayList<>();

	public int getSizeX() {
		return sizeX;
	}

	public int getSizeY() {
		return sizeY;
	}

	public int getSizeZ() {
		return sizeZ;
	}

	/**
	 * Copies a part of the world.
	 *
	 * @param ignored Blocks that are left out, so nothing is changed there when it is placed
	 */
	public static StructureTemplate capture(World world, int x, int y, int z, int sizeX, int sizeY, int sizeZ, boolean withEntities, Predicate<Block> ignored) {
		StructureTemplate template = new StructureTemplate();
		template.sizeX = sizeX;
		template.sizeY = sizeY;
		template.sizeZ = sizeZ;
		for (int offsetY = 0; offsetY < sizeY; offsetY++) {
			for (int offsetZ = 0; offsetZ < sizeZ; offsetZ++) {
				for (int offsetX = 0; offsetX < sizeX; offsetX++) {
					Block block = world.getBlock(x + offsetX, y + offsetY, z + offsetZ);
					if (ignored.test(block)) {
						continue;
					}
					TileEntity tile = world.getTileEntity(x + offsetX, y + offsetY, z + offsetZ);
					NBTTagCompound nbt = null;
					if (tile != null) {
						nbt = new NBTTagCompound();
						tile.writeToNBT(nbt);
						nbt.removeTag("x");
						nbt.removeTag("y");
						nbt.removeTag("z");
					}
					template.blocks.add(new BlockEntry(offsetX, offsetY, offsetZ, block, world.getBlockMetadata(x + offsetX, y + offsetY, z + offsetZ), nbt));
				}
			}
		}
		if (withEntities) {
			template.captureEntities(world, x, y, z);
		}
		return template;
	}

	private void captureEntities(World world, int x, int y, int z) {
		for (Object object : world.getEntitiesWithinAABB(Entity.class, AxisAlignedBB.getBoundingBox(x, y, z, x + sizeX, y + sizeY, z + sizeZ))) {
			Entity entity = (Entity) object;
			NBTTagCompound nbt = new NBTTagCompound();
			if (entity instanceof EntityPlayer || !entity.writeToNBTOptional(nbt)) {
				continue;
			}
			nbt.setTag("Pos", createPosition(entity.posX - x, entity.posY - y, entity.posZ - z));
			if (entity instanceof EntityHanging hanging) {
				nbt.setInteger("TileX", hanging.field_146063_b - x);
				nbt.setInteger("TileY", hanging.field_146064_c - y);
				nbt.setInteger("TileZ", hanging.field_146062_d - z);
			}
			for (String tag : ID_TAGS) {
				nbt.removeTag(tag);
			}
			entities.add(nbt);
		}
	}

	private static NBTTagList createPosition(double x, double y, double z) {
		NBTTagList position = new NBTTagList();
		position.appendTag(new NBTTagDouble(x));
		position.appendTag(new NBTTagDouble(y));
		position.appendTag(new NBTTagDouble(z));
		return position;
	}

	/**
	 * Places everything. Nothing is dropped by the blocks that were there before.
	 *
	 * @param x           The position of the first corner, before it is mirrored and rotated
	 * @param integrity   The part of the blocks that is placed, from 0 to 1
	 * @param keepsShapes If the blocks around it and in it don't react to the change
	 */
	public void place(World world, int x, int y, int z, StructureOrientation orientation, boolean withEntities, float integrity, Random random, boolean keepsShapes) {
		List<BlockEntry> placed = new ArrayList<>();
		List<BlockEntry> attached = new ArrayList<>();
		for (BlockEntry entry : blocks) {
			if (y + entry.y >= 0 && y + entry.y < world.getHeight() && (integrity >= 1 || random.nextFloat() <= integrity)) {
				(entry.block.renderAsNormalBlock() || entry.block == Blocks.air ? placed : attached).add(entry);
			}
		}
		placed.addAll(attached); //So that torches and similar blocks have something they can be attached to
		boolean wasRestoring = world.restoringBlockSnapshots;
		world.restoringBlockSnapshots = true; //Nothing is dropped
		try {
			for (BlockEntry entry : placed) {
				entry.place(world, x, y, z, orientation, true);
			}
			for (BlockEntry entry : placed) {
				entry.place(world, x, y, z, orientation, false);
			}
		} finally {
			world.restoringBlockSnapshots = wasRestoring;
		}
		if (!keepsShapes) {
			for (BlockEntry entry : placed) {
				world.notifyBlockChange(x + orientation.getX(entry.x, entry.z), y + entry.y, z + orientation.getZ(entry.x, entry.z), entry.block);
			}
		}
		if (withEntities) {
			placeEntities(world, x, y, z, orientation);
		}
	}

	private void placeEntities(World world, int x, int y, int z, StructureOrientation orientation) {
		for (NBTTagCompound saved : entities) {
			NBTTagCompound nbt = (NBTTagCompound) saved.copy();
			NBTTagList position = nbt.getTagList("Pos", Constants.NBT.TAG_DOUBLE);
			double relativeX = position.func_150309_d/*getDoubleAt*/(0);
			double relativeZ = position.func_150309_d/*getDoubleAt*/(2);
			double newX = x + orientation.getExactX(relativeX, relativeZ);
			double newY = y + position.func_150309_d/*getDoubleAt*/(1);
			double newZ = z + orientation.getExactZ(relativeX, relativeZ);
			nbt.setTag("Pos", createPosition(newX, newY, newZ));
			if (nbt.hasKey("TileX")) {
				int tileX = nbt.getInteger("TileX");
				int tileZ = nbt.getInteger("TileZ");
				nbt.setInteger("TileX", x + orientation.getX(tileX, tileZ));
				nbt.setInteger("TileY", y + nbt.getInteger("TileY"));
				nbt.setInteger("TileZ", z + orientation.getZ(tileX, tileZ));
				nbt.setByte("Direction", (byte) orientation.getHangingDirection(nbt.getByte("Direction")));
			}
			Entity entity = EntityList.createEntityFromNBT(nbt, world);
			if (entity != null) {
				if (!(entity instanceof EntityHanging)) {
					entity.setLocationAndAngles(newX, newY, newZ, orientation.getYaw(entity.rotationYaw), entity.rotationPitch);
				}
				world.spawnEntityInWorld(entity);
			}
		}
	}

	public void write(OutputStream stream) throws IOException {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setIntArray("size", new int[]{sizeX, sizeY, sizeZ});
		Map<String, Integer> numbers = new HashMap<>();
		NBTTagList palette = new NBTTagList();
		NBTTagList blockList = new NBTTagList();
		for (BlockEntry entry : blocks) {
			String name = Block.blockRegistry.getNameForObject(entry.block);
			Integer number = numbers.get(name + '/' + entry.meta);
			if (number == null) {
				number = numbers.size();
				numbers.put(name + '/' + entry.meta, number);
				NBTTagCompound state = new NBTTagCompound();
				state.setString("Name", name);
				state.setByte("Meta", (byte) entry.meta);
				palette.appendTag(state);
			}
			NBTTagCompound block = new NBTTagCompound();
			block.setTag("pos", new NBTTagIntArray(new int[]{entry.x, entry.y, entry.z}));
			block.setInteger("state", number);
			if (entry.nbt != null) {
				block.setTag("nbt", entry.nbt);
			}
			blockList.appendTag(block);
		}
		nbt.setTag("palette", palette);
		nbt.setTag("blocks", blockList);
		NBTTagList entityList = new NBTTagList();
		for (NBTTagCompound entity : entities) {
			entityList.appendTag(entity);
		}
		nbt.setTag("entities", entityList);
		CompressedStreamTools.writeCompressed(nbt, stream);
	}

	/**
	 * Blocks that don't exist are left out.
	 */
	public static StructureTemplate read(InputStream stream) throws IOException {
		NBTTagCompound nbt = CompressedStreamTools.readCompressed(stream);
		StructureTemplate template = new StructureTemplate();
		int[] size = nbt.getIntArray("size");
		if (size.length != 3) {
			throw new IOException("Not a structure of this version");
		}
		template.sizeX = size[0];
		template.sizeY = size[1];
		template.sizeZ = size[2];
		NBTTagList palette = nbt.getTagList("palette", Constants.NBT.TAG_COMPOUND);
		NBTTagList blockList = nbt.getTagList("blocks", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < blockList.tagCount(); i++) {
			NBTTagCompound block = blockList.getCompoundTagAt(i);
			NBTTagCompound state = palette.getCompoundTagAt(block.getInteger("state"));
			int[] position = block.getIntArray("pos");
			if (position.length == 3 && Block.blockRegistry.containsKey(state.getString("Name"))) {
				template.blocks.add(new BlockEntry(position[0], position[1], position[2], (Block) Block.blockRegistry.getObject(state.getString("Name")), state.getByte("Meta") & 15,
						block.hasKey("nbt") ? block.getCompoundTag("nbt") : null));
			}
		}
		NBTTagList entityList = nbt.getTagList("entities", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < entityList.tagCount(); i++) {
			template.entities.add(entityList.getCompoundTagAt(i));
		}
		return template;
	}

	private static final class BlockEntry {

		private final int x;
		private final int y;
		private final int z;
		private final Block block;
		private final int meta;
		private final NBTTagCompound nbt;

		private BlockEntry(int x, int y, int z, Block block, int meta, NBTTagCompound nbt) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.block = block;
			this.meta = meta;
			this.nbt = nbt;
		}

		/**
		 * @param always False to only repair what other blocks have changed since the first time
		 */
		private void place(World world, int originX, int originY, int originZ, StructureOrientation orientation, boolean always) {
			int worldX = originX + orientation.getX(x, z);
			int worldY = originY + y;
			int worldZ = originZ + orientation.getZ(x, z);
			int newMeta = orientation.getMetadata(block, meta);
			if (!always && world.getBlock(worldX, worldY, worldZ) == block && world.getBlockMetadata(worldX, worldY, worldZ) == newMeta) {
				return;
			}
			world.removeTileEntity(worldX, worldY, worldZ); //So that containers don't drop their items
			world.setBlock(worldX, worldY, worldZ, block, newMeta, UPDATE_CLIENTS);
			if (world.getBlockMetadata(worldX, worldY, worldZ) != newMeta) {
				world.setBlockMetadataWithNotify(worldX, worldY, worldZ, newMeta, UPDATE_CLIENTS);
			}
			if (nbt == null) {
				return;
			}
			TileEntity tile = world.getTileEntity(worldX, worldY, worldZ);
			if (tile != null) {
				NBTTagCompound data = (NBTTagCompound) nbt.copy();
				data.setInteger("x", worldX);
				data.setInteger("y", worldY);
				data.setInteger("z", worldZ);
				if (tile instanceof TileEntitySkull) {
					data.setByte("Rot", (byte) MathHelper.clamp_int(orientation.getSignRotation(data.getByte("Rot")), 0, 15));
				}
				tile.readFromNBT(data);
				tile.markDirty();
				world.markBlockForUpdate(worldX, worldY, worldZ);
			}
		}
	}
}
