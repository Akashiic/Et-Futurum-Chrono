package ganymedes01.etfuturum.world.portal;

import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.RegionFileCache;
import net.minecraftforge.common.util.Constants;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Where the portal blocks of a world are. Chunks from before the index are looked through once, when they are loaded or a search needs them.
 */
public final class PortalIndex extends WorldSavedData {

	private static final String NAME = Reference.MOD_ID + "_portals";
	private static final String BLOCKS = "Blocks";
	private static final int REGION_CHUNKS = 32;
	private static final int VALUES = 4;

	private static final Map<World, PortalIndex> LOADED = new WeakHashMap<>();

	private final Map<Long, List<Portal>> portals = new HashMap<>();
	/** One bit for every chunk of a region. */
	private final Map<Long, int[]> scanned = new HashMap<>();

	/**
	 * The game creates it like this.
	 */
	public PortalIndex(String name) {
		super(name);
	}

	public static PortalIndex get(World world) {
		PortalIndex index = LOADED.get(world);
		if (index == null) {
			index = load(world);
			if (index == null) {
				index = new PortalIndex(NAME);
				world.perWorldStorage.setData(NAME, index);
			}
			LOADED.put(world, index);
		}
		return index;
	}

	private static PortalIndex load(World world) {
		return (PortalIndex) world.perWorldStorage.loadData(PortalIndex.class, NAME);
	}

	/**
	 * For worlds that are used without the index, as it would miss the portals from that time.
	 */
	static void forget(World world) {
		PortalIndex index = load(world);
		if (index != null) {
			index.portals.clear();
			index.scanned.clear();
			index.markDirty();
		}
	}

	/* Portals */

	/**
	 * @param isOld If it was there before the index. A portal that is known already stays what it is.
	 */
	void add(int x, int y, int z, boolean isOld) {
		List<Portal> inChunk = portals.computeIfAbsent(ChunkCoordIntPair.chunkXZ2Int(x >> 4, z >> 4), key -> new ArrayList<>());
		for (Portal portal : inChunk) {
			if (portal.isAt(x, y, z)) {
				return;
			}
		}
		inChunk.add(new Portal(x, y, z, isOld));
		markDirty();
	}

	private void remove(Portal portal) {
		long key = ChunkCoordIntPair.chunkXZ2Int(portal.x >> 4, portal.z >> 4);
		List<Portal> inChunk = portals.get(key);
		if (inChunk != null && inChunk.remove(portal)) {
			if (inChunk.isEmpty()) {
				portals.remove(key);
			}
			markDirty();
		}
	}

	boolean isOld(int x, int y, int z) {
		List<Portal> inChunk = portals.get(ChunkCoordIntPair.chunkXZ2Int(x >> 4, z >> 4));
		if (inChunk != null) {
			for (Portal portal : inChunk) {
				if (portal.isAt(x, y, z)) {
					return portal.isOld;
				}
			}
		}
		return false;
	}

	/**
	 * Only loads the chunks of portals, {@link #scan} has to be done before.
	 *
	 * @param radius How far away it can be on each axis, at any height
	 * @return The closest portal block, the lowest one if there are several, or null
	 */
	ChunkCoordinates findClosest(WorldServer world, int x, int y, int z, int radius, boolean onlyOld) {
		List<Portal> found = new ArrayList<>();
		for (int chunkX = x - radius >> 4; chunkX <= x + radius >> 4; chunkX++) {
			for (int chunkZ = z - radius >> 4; chunkZ <= z + radius >> 4; chunkZ++) {
				for (Portal portal : portals.getOrDefault(ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ), new ArrayList<>())) {
					if (Math.abs(portal.x - x) <= radius && Math.abs(portal.z - z) <= radius && (portal.isOld || !onlyOld)) {
						found.add(portal);
					}
				}
			}
		}
		found.sort(Comparator.<Portal>comparingLong(portal -> portal.getDistanceSq(x, y, z)).thenComparingInt(portal -> portal.y));
		for (Portal portal : found) {
			world.theChunkProviderServer.loadChunk(portal.x >> 4, portal.z >> 4);
			if (PortalRect.isPortal(world, portal.x, portal.y, portal.z)) {
				return new ChunkCoordinates(portal.x, portal.y, portal.z);
			}
			remove(portal);
		}
		return null;
	}

	/* Chunks from before the index */

	/**
	 * Looks through the chunks that exist already, it never generates one.
	 *
	 * @param deadline The {@link System#nanoTime()} to stop at
	 * @return If it is done
	 */
	boolean scan(WorldServer world, int x, int z, int radius, long deadline) {
		for (int chunkX = x - radius >> 4; chunkX <= x + radius >> 4; chunkX++) {
			for (int chunkZ = z - radius >> 4; chunkZ <= z + radius >> 4; chunkZ++) {
				if (isScanned(chunkX, chunkZ)) {
					continue;
				}
				if (System.nanoTime() - deadline > 0) {
					return false;
				}
				if (world.theChunkProviderServer.chunkExists(chunkX, chunkZ)) {
					scan(world.getChunkFromChunkCoords(chunkX, chunkZ));
				} else if (isSaved(world, chunkX, chunkZ)) {
					if (mayHavePortals(world, chunkX, chunkZ)) {
						// Crucible sometimes returns null although it has loaded the chunk
						world.theChunkProviderServer.loadChunk(chunkX, chunkZ);
						scan(world.getChunkFromChunkCoords(chunkX, chunkZ));
					} else {
						setScanned(chunkX, chunkZ);
					}
				}
			}
		}
		return true;
	}

	/**
	 * For every chunk that is loaded.
	 */
	void onLoad(Chunk chunk) {
		// Portals can be in chunks at the edge of the world too, only new ones have no save time
		if (chunk.isTerrainPopulated || chunk.lastSaveTime > 0) {
			scan(chunk);
		} else {
			// It has just been generated
			setScanned(chunk.xPosition, chunk.zPosition);
		}
	}

	private void scan(Chunk chunk) {
		if (isScanned(chunk.xPosition, chunk.zPosition)) {
			return;
		}
		setScanned(chunk.xPosition, chunk.zPosition);
		for (ExtendedBlockStorage section : chunk.getBlockStorageArray()) {
			// Portals tick randomly
			if (section == null || !section.getNeedsRandomTick()) {
				continue;
			}
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					for (int x = 0; x < 16; x++) {
						addOld(chunk, section.getBlockByExtId(x, y, z), x, section.getYLocation() + y, z);
					}
				}
			}
		}
		for (int y = CompatBelowCore.getMinY(chunk.worldObj); y < 0; y++) {
			for (int z = 0; z < 16; z++) {
				for (int x = 0; x < 16; x++) {
					addOld(chunk, chunk.getBlock(x, y, z), x, y, z);
				}
			}
		}
	}

	private void addOld(Chunk chunk, Block block, int x, int y, int z) {
		if (block == Blocks.portal) {
			add(chunk.xPosition * 16 + x, y, chunk.zPosition * 16 + z, true);
		}
	}

	private static boolean isSaved(WorldServer world, int chunkX, int chunkZ) {
		if (!(world.theChunkProviderServer.currentChunkLoader instanceof AnvilChunkLoader loader)) {
			return false;
		}
		// The game would create the file
		File file = new File(loader.chunkSaveLocation, "region/r." + (chunkX >> 5) + "." + (chunkZ >> 5) + ".mca");
		return file.isFile() && loader.chunkExists(world, chunkX, chunkZ);
	}

	/**
	 * Reads the saved chunk without loading it, that is many times faster.
	 */
	private static boolean mayHavePortals(WorldServer world, int chunkX, int chunkZ) {
		try (DataInputStream stream = RegionFileCache.getChunkInputStream(((AnvilChunkLoader) world.theChunkProviderServer.currentChunkLoader).chunkSaveLocation, chunkX, chunkZ)) {
			return stream == null || mayHavePortals(CompressedStreamTools.read(stream));
		} catch (IOException | RuntimeException e) {
			Logger.warn("Could not read the chunk " + chunkX + ", " + chunkZ + " to look for portals, it will be loaded instead: " + e);
			return true;
		}
	}

	private static boolean mayHavePortals(NBTTagCompound chunk) {
		NBTTagList sections = chunk.getCompoundTag("Level").getTagList("Sections", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < sections.tagCount(); i++) {
			if (!sections.getCompoundTagAt(i).hasKey(BLOCKS, Constants.NBT.TAG_BYTE_ARRAY)) {
				return true;
			}
		}
		return hasPortalId(chunk);
	}

	/**
	 * Below Core saves its sections in the same way, but somewhere else.
	 * Mods for more block IDs keep the lowest 8 bits where they were, so there only can be too many matches.
	 */
	private static boolean hasPortalId(NBTTagCompound nbt) {
		for (String key : (Set<String>) nbt.func_150296_c()) {
			NBTBase tag = nbt.getTag(key);
			if (tag instanceof NBTTagCompound compound) {
				if (hasPortalId(compound)) {
					return true;
				}
			} else if (tag instanceof NBTTagList list && !key.endsWith("Entities")) {
				for (int i = 0; i < list.tagCount() && list.func_150303_d() == Constants.NBT.TAG_COMPOUND; i++) {
					if (hasPortalId(list.getCompoundTagAt(i))) {
						return true;
					}
				}
			} else if (key.equals(BLOCKS) && tag instanceof NBTTagByteArray blocks) {
				byte id = (byte) Block.getIdFromBlock(Blocks.portal);
				for (byte block : blocks.func_150292_c()) {
					if (block == id) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private static long getRegion(int chunkX, int chunkZ) {
		return ChunkCoordIntPair.chunkXZ2Int(chunkX >> 5, chunkZ >> 5);
	}

	private boolean isScanned(int chunkX, int chunkZ) {
		int[] region = scanned.get(getRegion(chunkX, chunkZ));
		return region != null && (region[chunkZ & 31] >>> (chunkX & 31) & 1) != 0;
	}

	private void setScanned(int chunkX, int chunkZ) {
		if (!isScanned(chunkX, chunkZ)) {
			scanned.computeIfAbsent(getRegion(chunkX, chunkZ), key -> new int[REGION_CHUNKS])[chunkZ & 31] |= 1 << (chunkX & 31);
			markDirty();
		}
	}

	/* Saving */

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		portals.clear();
		scanned.clear();
		int[] values = nbt.getIntArray("Portals");
		for (int i = 0; i + VALUES <= values.length; i += VALUES) {
			add(values[i], values[i + 1], values[i + 2], values[i + 3] != 0);
		}
		NBTTagList regions = nbt.getTagList("Scanned", Constants.NBT.TAG_INT_ARRAY);
		for (int i = 0; i < regions.tagCount(); i++) {
			int[] region = regions.func_150306_c(i);
			if (region.length == REGION_CHUNKS + 2) {
				int[] chunks = new int[REGION_CHUNKS];
				System.arraycopy(region, 2, chunks, 0, REGION_CHUNKS);
				scanned.put(ChunkCoordIntPair.chunkXZ2Int(region[0], region[1]), chunks);
			}
		}
		setDirty(false);
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		int[] values = new int[portals.values().stream().mapToInt(List::size).sum() * VALUES];
		int i = 0;
		for (List<Portal> inChunk : portals.values()) {
			for (Portal portal : inChunk) {
				values[i++] = portal.x;
				values[i++] = portal.y;
				values[i++] = portal.z;
				values[i++] = portal.isOld ? 1 : 0;
			}
		}
		nbt.setIntArray("Portals", values);
		NBTTagList regions = new NBTTagList();
		for (Map.Entry<Long, int[]> entry : scanned.entrySet()) {
			int[] region = new int[REGION_CHUNKS + 2];
			region[0] = (int) (long) entry.getKey();
			region[1] = (int) (entry.getKey() >> 32);
			System.arraycopy(entry.getValue(), 0, region, 2, REGION_CHUNKS);
			regions.appendTag(new NBTTagIntArray(region));
		}
		nbt.setTag("Scanned", regions);
	}

	private static final class Portal {

		private final int x;
		private final int y;
		private final int z;
		private final boolean isOld;

		private Portal(int x, int y, int z, boolean isOld) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.isOld = isOld;
		}

		private boolean isAt(int x, int y, int z) {
			return this.x == x && this.y == y && this.z == z;
		}

		private long getDistanceSq(int x, int y, int z) {
			long distanceX = this.x - x;
			long distanceY = this.y - y;
			long distanceZ = this.z - z;
			return distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ;
		}
	}
}
