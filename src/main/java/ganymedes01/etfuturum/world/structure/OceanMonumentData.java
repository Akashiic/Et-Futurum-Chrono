package ganymedes01.etfuturum.world.structure;

import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.lib.Reference;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

import java.util.Map;

/**
 * Where the ocean monuments of a world are. The ones that were built before this existed are searched when somebody is near them.
 */
public class OceanMonumentData extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_ocean_monuments";
	private static final String TAG = "Monuments";
	/** Without it empty cells are searched again. They could have been searched at the wrong place on Crucible. */
	private static final String SEARCHED_TAG = "Searched";

	/** By cell, null if there is no monument although there could be one. */
	private final Long2ObjectOpenHashMap<BlockPos> monuments = new Long2ObjectOpenHashMap<>();
	/** The only chunk of a cell that can have a monument, null if there can't be one. Not saved. */
	private final Long2ObjectOpenHashMap<ChunkCoordIntPair> chunks = new Long2ObjectOpenHashMap<>();

	/**
	 * The game creates it like this.
	 */
	public OceanMonumentData(String name) {
		super(name);
	}

	public static OceanMonumentData get(World world) {
		OceanMonumentData data = (OceanMonumentData) world.perWorldStorage.loadData(OceanMonumentData.class, NAME);
		if (data == null) {
			data = new OceanMonumentData(NAME);
			world.perWorldStorage.setData(NAME, data);
		}
		return data;
	}

	private static long getKey(int cellX, int cellZ) {
		return ChunkCoordIntPair.chunkXZ2Int(cellX, cellZ);
	}

	/**
	 * Remembers a monument that was just built.
	 */
	public void add(int chunkX, int chunkZ, BlockPos origin) {
		monuments.put(getKey(OceanMonument.getCell(chunkX), OceanMonument.getCell(chunkZ)), origin);
		markDirty();
	}

	/**
	 * @return The lowest corner of the monument in that cell, or null if there is none or its chunks are not loaded
	 */
	public BlockPos getOrigin(World world, int cellX, int cellZ) {
		long key = getKey(cellX, cellZ);
		if (monuments.containsKey(key)) {
			return monuments.get(key);
		}
		if (!chunks.containsKey(key)) {
			chunks.put(key, OceanMonument.getChunkInCell(world, cellX, cellZ));
		}
		ChunkCoordIntPair chunk = chunks.get(key);
		if (chunk == null || !OceanMonument.isLoaded(world, chunk)) {
			return null;
		}
		BlockPos origin = OceanMonument.findOrigin(world, chunk);
		monuments.put(key, origin);
		markDirty();
		return origin;
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		monuments.clear();
		NBTTagList list = nbt.getTagList(TAG, 11);
		for (int i = 0; i < list.tagCount(); i++) {
			int[] entry = list.func_150306_c/*getIntArrayAt*/(i);
			if (entry.length == 2 && nbt.getBoolean(SEARCHED_TAG) || entry.length == 5) {
				monuments.put(getKey(entry[0], entry[1]), entry.length == 2 ? null : new BlockPos(entry[2], entry[3], entry[4]));
			}
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		NBTTagList list = new NBTTagList();
		for (Map.Entry<Long, BlockPos> entry : monuments.entrySet()) {
			int cellX = (int) (long) entry.getKey();
			int cellZ = (int) (entry.getKey() >> 32);
			BlockPos origin = entry.getValue();
			list.appendTag(new NBTTagIntArray(origin == null ? new int[]{cellX, cellZ} : new int[]{cellX, cellZ, origin.getX(), origin.getY(), origin.getZ()}));
		}
		nbt.setTag(TAG, list);
		nbt.setBoolean(SEARCHED_TAG, true);
	}
}
