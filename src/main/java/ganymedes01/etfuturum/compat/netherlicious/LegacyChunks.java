package ganymedes01.etfuturum.compat.netherlicious;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Rule;
import ganymedes01.etfuturum.compat.netherlicious.LegacyTable.Target;
import ganymedes01.etfuturum.core.utils.Logger;
import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.event.world.ChunkDataEvent;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Converts the blocks of each chunk once, right after it is read from the disk and before anything else sees it.
 */
public final class LegacyChunks {

	/** Is in the data of chunks that have nothing left to convert. */
	private static final String CONVERTED = "etfuturumNetherliciousConverted";
	/** The positions where the light still has to be calculated, because the chunks around were not loaded yet. */
	private static final String RELIGHT = "etfuturumNetherliciousRelight";

	private static final int SECTION_SIZE = 16;
	/** Light spreads 17 blocks at most in the vanilla check, which is up to two chunks away. */
	private static final int RELIGHT_CHUNKS = 2;
	private static final long RELIGHT_NANOS_PER_TICK = 3_000_000;

	private static final String POT = "PotPlants";
	private static final String ANCHOR = "RespawnAnchor";
	private static final int ANCHOR_CHARGES = 4;
	/** Which kind of roots is in each pot. */
	private static final int[] POT_ROOTS = {0, 1, 0, 0, 0, 1, 1};

	private final Map<World, Map<Chunk, Relight>> pending = new WeakHashMap<>();

	private static final class Relight {
		private final int[] positions;
		private int next;

		private Relight(int[] positions) {
			this.positions = positions;
		}

		private int[] getRemaining() {
			return Arrays.copyOfRange(positions, next, positions.length);
		}
	}

	static boolean isPot(LegacyBlock block) {
		return block.getLegacyName().equals(POT);
	}

	static TileEntityFlowerPot createPot(int legacyMeta) {
		return new TileEntityFlowerPot(Item.getItemFromBlock(ModBlocks.NETHER_ROOTS.get()), POT_ROOTS[Math.min(legacyMeta, POT_ROOTS.length - 1)]);
	}

	/**
	 * The anchors of Netherlicious had no charges and always worked in the Nether, so they get all charges there.
	 */
	static int getNewMeta(World world, LegacyBlock block, int legacyMeta) {
		if (block.getLegacyName().equals(ANCHOR)) {
			return world.provider.isHellWorld ? ANCHOR_CHARGES : 0;
		}
		return block.getRule().getMeta(block.getRule().getTarget(legacyMeta), legacyMeta);
	}

	@SubscribeEvent
	public void onChunkLoad(ChunkDataEvent.Load event) {
		Chunk chunk = event.getChunk();
		if (chunk.worldObj.isRemote || !NetherliciousMigration.isResolved()) {
			return;
		}
		int[] relight = event.getData().getIntArray(RELIGHT);
		if (!event.getData().getBoolean(CONVERTED)) {
			int[] converted = new Converter(chunk).convert();
			if (converted != null) {
				chunk.setChunkModified();
				relight = converted;
			}
		}
		if (relight.length > 0) {
			pending.computeIfAbsent(chunk.worldObj, k -> new LinkedHashMap<>()).put(chunk, new Relight(relight));
		}
	}

	@SubscribeEvent
	public void onChunkSave(ChunkDataEvent.Save event) {
		NBTTagCompound nbt = event.getData();
		if (event.world.isRemote || !NetherliciousMigration.isResolved()) {
			return;
		}
		nbt.setBoolean(CONVERTED, true);
		Map<Chunk, Relight> chunks = pending.get(event.world);
		Relight relight = chunks == null ? null : chunks.get(event.getChunk());
		if (relight != null) {
			nbt.setIntArray(RELIGHT, relight.getRemaining());
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
			return;
		}
		LegacyEntities.dropItems(event.world);
		Map<Chunk, Relight> chunks = pending.get(event.world);
		if (chunks == null || chunks.isEmpty()) {
			return;
		}
		long end = System.nanoTime() + RELIGHT_NANOS_PER_TICK;
		Iterator<Map.Entry<Chunk, Relight>> iterator = chunks.entrySet().iterator();
		while (iterator.hasNext() && System.nanoTime() < end) {
			Map.Entry<Chunk, Relight> entry = iterator.next();
			Chunk chunk = entry.getKey();
			if (!chunk.isChunkLoaded) {
				//It was saved with the positions that remain.
				iterator.remove();
			} else if (areChunksAroundLoaded(chunk)) {
				Relight relight = entry.getValue();
				while (relight.next < relight.positions.length && System.nanoTime() < end) {
					int position = relight.positions[relight.next++];
					event.world.func_147451_t/*updateAllLightTypes*/(chunk.xPosition << 4 | position & 15, position >> 8, chunk.zPosition << 4 | position >> 4 & 15);
				}
				chunk.setChunkModified();
				if (relight.next == relight.positions.length) {
					iterator.remove();
				}
			}
		}
	}

	private static boolean areChunksAroundLoaded(Chunk chunk) {
		for (int x = -RELIGHT_CHUNKS; x <= RELIGHT_CHUNKS; x++) {
			for (int z = -RELIGHT_CHUNKS; z <= RELIGHT_CHUNKS; z++) {
				if (!chunk.worldObj.getChunkProvider().chunkExists(chunk.xPosition + x, chunk.zPosition + z)) {
					return false;
				}
			}
		}
		return true;
	}

	private static final class Converter {

		private final Chunk chunk;
		private final int[] heights;
		/** The columns where the highest block that stopped light doesn't do that any more. */
		private final boolean[] uncovered = new boolean[SECTION_SIZE * SECTION_SIZE];
		private int[] relight = new int[64];
		private int relightCount;
		private int count;

		private Converter(Chunk chunk) {
			this.chunk = chunk;
			heights = chunk.heightMap.clone();
		}

		/**
		 * @return the positions where the light may be wrong now, or null if there was nothing to convert
		 */
		private int[] convert() {
			for (int section = CompatBelowCore.getMinY(chunk.worldObj) >> 4; section < 0; section++) {
				convert(CompatBelowCore.getDeepSection(chunk, section), section << 4);
			}
			ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
			for (int section = 0; section < sections.length; section++) {
				convert(sections[section], section << 4);
			}
			if (count == 0) {
				return null;
			}
			updateHeights();
			Logger.debug("Converted " + count + " blocks of Netherlicious in chunk " + chunk.xPosition + ", " + chunk.zPosition);
			return Arrays.copyOf(relight, relightCount);
		}

		private void convert(ExtendedBlockStorage section, int minY) {
			if (section == null) {
				return;
			}
			for (int y = 0; y < SECTION_SIZE; y++) {
				for (int z = 0; z < SECTION_SIZE; z++) {
					for (int x = 0; x < SECTION_SIZE; x++) {
						if (section.getBlockByExtId(x, y, z) instanceof LegacyBlock block) {
							convert(section, minY, x, y, z, block);
						}
					}
				}
			}
		}

		private void convert(ExtendedBlockStorage section, int minY, int x, int y, int z, LegacyBlock legacy) {
			int legacyMeta = Rule.limitMeta(section.getExtBlockMetadata(x, y, z));
			Target target = legacy.getRule().getTarget(legacyMeta);
			Block block = NetherliciousMigration.getBlock(target);
			int meta = getNewMeta(chunk.worldObj, legacy, legacyMeta);
			section.func_150818_a/*setExtBlockID*/(x, y, z, block);
			section.setExtBlockMetadata(x, y, z, meta);
			updateTile(x, minY + y, z, block, meta, legacy, legacyMeta);
			if (isLightWrong(section, minY, x, y, z, block)) {
				addRelight(x, minY + y, z);
			}
			int column = z << 4 | x;
			if (block.getLightOpacity() > 0) {
				heights[column] = Math.max(heights[column], minY + y + 1);
			} else if (minY + y == chunk.heightMap[column] - 1) {
				uncovered[column] = true;
			}
			count++;
		}

		private void addRelight(int x, int y, int z) {
			if (relightCount == relight.length) {
				relight = Arrays.copyOf(relight, relightCount * 2);
			}
			relight[relightCount++] = y << 8 | z << 4 | x;
		}

		@SuppressWarnings("unchecked")
		private void updateTile(int x, int y, int z, Block block, int meta, LegacyBlock legacy, int legacyMeta) {
			ChunkPosition position = new ChunkPosition(x, y, z);
			if (isPot(legacy) && block instanceof BlockFlowerPot) {
				TileEntityFlowerPot pot = createPot(legacyMeta);
				pot.setWorldObj(chunk.worldObj);
				pot.xCoord = chunk.xPosition << 4 | x;
				pot.yCoord = y;
				pot.zCoord = chunk.zPosition << 4 | z;
				pot.validate();
				chunk.chunkTileEntityMap.put(position, pot);
			} else if (block.hasTileEntity(meta)) {
				TileEntity tile = (TileEntity) chunk.chunkTileEntityMap.get(position);
				if (tile != null) {
					tile.updateContainingBlockInfo();
				}
			} else {
				chunk.chunkTileEntityMap.remove(position);
			}
		}

		private boolean isLightWrong(ExtendedBlockStorage section, int minY, int x, int y, int z, Block block) {
			if (isLightWrong(section.getBlocklightArray(), x, y, z, block, block.getLightValue())) {
				return true;
			}
			//Blocks above the height map see the sky. The columns where it changes are done in any case.
			return section.getSkylightArray() != null && minY + y < chunk.heightMap[z << 4 | x] && isLightWrong(section.getSkylightArray(), x, y, z, block, 0);
		}

		/**
		 * Only compares with the blocks around that are in the same section. If the light could come from another one, it has to be calculated.
		 */
		private boolean isLightWrong(NibbleArray lights, int x, int y, int z, Block block, int emitted) {
			//The game lets light through all blocks that have some.
			int opacity = block.getLightValue() > 0 ? 1 : Math.max(1, block.getLightOpacity());
			int around = 0;
			for (EnumFacing side : Utils.ENUM_FACING_VALUES) {
				int sideX = x + side.getFrontOffsetX();
				int sideY = y + side.getFrontOffsetY();
				int sideZ = z + side.getFrontOffsetZ();
				if (((sideX | sideY | sideZ) & -SECTION_SIZE) == 0) {
					around = Math.max(around, lights.get(sideX, sideY, sideZ));
				}
			}
			return lights.get(x, y, z) != Math.max(emitted, around - opacity);
		}

		/**
		 * The world can't be asked about any block yet, because the chunk is not in it. Doing it would load the chunk again.
		 */
		private void updateHeights() {
			for (int column = 0; column < heights.length; column++) {
				int x = column & 15;
				int z = column >> 4;
				int oldHeight = chunk.heightMap[column];
				int height = heights[column];
				if (uncovered[column] && height == oldHeight) {
					while (height > 0 && chunk.getBlock(x, height - 1, z).getLightOpacity() == 0) {
						height--;
					}
				}
				if (height == oldHeight) {
					continue;
				}
				chunk.heightMap[column] = height;
				chunk.heightMapMinimum = Math.min(chunk.heightMapMinimum, height);
				chunk.precipitationHeightMap[column] = -999;
				for (int y = Math.max(height, oldHeight) - 1; y >= Math.min(height, oldHeight); y--) {
					addRelight(x, y, z);
				}
			}
		}
	}
}
