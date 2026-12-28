package ganymedes01.etfuturum.client.renderer.block;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * In the newest version some blocks have several models, and the position of the block picks one of them. This breaks up the pattern of large
 * areas of grass, sand or stone.
 * <p>
 * How a face is drawn takes three bits: the rotation of the icon in {@link net.minecraft.client.renderer.RenderBlocks}, and if it is mirrored. A
 * variant has these for all the sides of the block, with side 0 in the lowest bits.
 */
public final class BlockVariants {

	/** The rotations around the y-axis */
	private static final int[] TURNED = {0x7, 0xD, 0x1C, 0x16};
	/** The model, the mirrored one, and both upside down */
	private static final int[] MIRRORED = {0x7, 0x24923, 0x1C, 0x24938};
	/** The same for pillars along the x-axis and the z-axis */
	private static final int[] MIRRORED_X = {0x1838E, 0x3CAAA, 0x1838E, 0x3CAAA};
	private static final int[] MIRRORED_Z = {0x2A0C4, 0xE9E0, 0x3161F, 0x15F3B};
	/** The rotations around the x-axis, for each of the ones around the y-axis */
	private static final int[] TUMBLED = {
			0x7, 0x2A0C4, 0x1B6C7, 0x310DF,
			0xD, 0x1838E, 0x1B6CD, 0x18555,
			0x1C, 0x3161F, 0x1B6DC, 0x2A604,
			0x16, 0x3555, 0x1B6D6, 0x338E
	};

	private static final long MULTIPLIER = 25214903917L;
	private static final long MASK = (1L << 48) - 1;

	private static volatile Map<Block, int[][]> variants;
	private static volatile Set<Block> modernBlocks;

	private BlockVariants() {
	}

	/**
	 * @return The variants of a block, or null if it only has one model
	 */
	public static int[] get(Block block, int meta) {
		Map<Block, int[][]> map = variants;
		if (map == null) {
			variants = map = createVariants();
		}
		int[][] entry = map.get(block);
		return entry != null ? entry[meta & 15] : null;
	}

	/**
	 * @return If this is a block of the newest version, and not one of another mod that was made for the way this version puts on textures
	 */
	public static boolean isModern(Block block) {
		Set<Block> blocks = modernBlocks;
		if (blocks == null) {
			blocks = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Object other : Block.blockRegistry) {
				String name = Block.blockRegistry.getNameForObject(other);
				if (name != null && (name.startsWith("minecraft:") || name.startsWith(Reference.MOD_ID + ":"))) {
					blocks.add((Block) other);
				}
			}
			modernBlocks = blocks;
		}
		return blocks.contains(block);
	}

	public static int getRotation(int faces, int side) {
		return faces >> side * 3 & 3;
	}

	public static boolean isMirrored(int faces, int side) {
		return (faces >> side * 3 & 4) != 0;
	}

	/**
	 * @return A number from 0 to count - 1, the same one that the newest version gets for a block at this position
	 */
	public static int pick(int x, int y, int z, int count) {
		return nextInt(getState(getSeed(x, y, z)), count);
	}

	/**
	 * The same as {@link #pick} for the parts of a model that is made of several ones. All the parts get the same random numbers.
	 */
	public static int pickPart(int x, int y, int z, int count) {
		long state = next(getState(getSeed(x, y, z)));
		int high = (int) (state >> 16);
		int low = (int) (next(state) >> 16);
		return nextInt(getState(((long) high << 32) + low), count);
	}

	private static long getSeed(int x, int y, int z) {
		//The first product has to overflow like an int
		long seed = (long) (x * 3129871) ^ z * 116129781L ^ y;
		return seed * seed * 42317861L + seed * 11L >> 16;
	}

	private static long getState(long seed) {
		return (seed ^ MULTIPLIER) & MASK;
	}

	private static long next(long state) {
		return state * MULTIPLIER + 11L & MASK;
	}

	/**
	 * The same as in {@link java.util.Random}, that would have to be created for each block
	 */
	private static int nextInt(long state, int count) {
		int bits;
		int value;
		do {
			state = next(state);
			bits = (int) (state >> 17);
			if ((count & -count) == count) {
				return (int) (count * (long) bits >> 31);
			}
			value = bits % count;
		} while (bits - value + (count - 1) < 0);
		return value;
	}

	private static Map<Block, int[][]> createVariants() {
		Map<Block, int[][]> map = new IdentityHashMap<>();
		add(map, Blocks.grass, TURNED);
		add(map, Blocks.dirt, TURNED, 0, 2);
		add(map, Blocks.mycelium, TURNED);
		add(map, Blocks.sand, TURNED);
		add(map, Blocks.stone, MIRRORED, 0);
		add(map, Blocks.monster_egg, MIRRORED, 0);
		add(map, Blocks.bedrock, MIRRORED);
		add(map, Blocks.netherrack, TUMBLED);
		add(map, ModBlocks.GRASS_PATH, TURNED);
		add(map, ModBlocks.ROOTED_DIRT, TURNED);
		add(map, ModBlocks.CONCRETE_POWDER, TURNED);
		add(map, ModBlocks.SCULK, MIRRORED);
		addPillar(map, ModBlocks.DEEPSLATE);
		addPillar(map, ModBlocks.INFESTED_DEEPSLATE);
		return map;
	}

	private static void add(Map<Block, int[][]> map, ModBlocks block, int[] faces) {
		if (block.isEnabled()) {
			add(map, block.get(), faces);
		}
	}

	/**
	 * @param metas All of them if there are none
	 */
	private static void add(Map<Block, int[][]> map, Block block, int[] faces, int... metas) {
		int[][] entry = new int[16][];
		if (metas.length == 0) {
			Arrays.fill(entry, faces);
		}
		for (int meta : metas) {
			entry[meta] = faces;
		}
		map.put(block, entry);
	}

	private static void addPillar(Map<Block, int[][]> map, ModBlocks block) {
		if (block.isEnabled()) {
			int[][] entry = new int[16][];
			for (int meta = 0; meta < 16; meta++) {
				entry[meta] = switch (meta & 12) {
					case 4 -> MIRRORED_X;
					case 8 -> MIRRORED_Z;
					default -> MIRRORED;
				};
			}
			map.put(block.get(), entry);
		}
	}
}
