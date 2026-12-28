package ganymedes01.etfuturum.shapes;

import cpw.mods.fml.common.registry.GameData;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockStrawBed;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWall;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * What can be attached to the sides of blocks in the newest version. There the shape of the block decides that, so torches hold on to glass, rails lie on
 * cauldrons and lanterns hang from fences. The list is made by comparing both games.
 */
public final class BlockSupport {

	private static final String FILE = "/assets/etfuturum/modern_block_support.txt";

	public static final int UNKNOWN = -1;
	/** The lower six bits are the sides that are full, in the order of {@link ForgeDirection} */
	private static final int CENTER_UP = 1 << 6;
	private static final int CENTER_DOWN = 1 << 7;
	private static final int RIGID = 1 << 8;
	private static final int SPAWNS = 1 << 9;

	private static final int DOWN = 1 | CENTER_DOWN;
	private static final int UP = 1 << 1 | CENTER_UP | RIGID | SPAWNS;
	private static final int SIDES = 0b111111;
	private static final int ALL = SIDES | DOWN | UP;

	/** The side that a door is at, for the lower two bits of its metadata */
	private static final int[] DOOR_SIDE = {4, 2, 5, 3};
	private static final int[] OPEN_DOOR_SIDE = {2, 5, 3, 4};
	private static final int[] TRAPDOOR_SIDE = {3, 2, 5, 4};

	private static final Set<Block> ALWAYS_FULL = new HashSet<>();

	private BlockSupport() {
	}

	/**
	 * Has to be called after all mods have added their blocks.
	 */
	public static void init() {
		for (Object object : GameData.getBlockRegistry()) {
			Block block = (Block) object;
			((ISupportingBlock) block).etfuturum$setSupport(getSupport(block));
		}
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(EtFuturum.class.getResourceAsStream(FILE), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (!line.isEmpty() && !line.startsWith("#")) {
					String[] parts = line.split(" ");
					Block block = GameData.getBlockRegistry().containsKey(parts[0]) ? GameData.getBlockRegistry().getObject(parts[0]) : null;
					if (block != null && block != Blocks.air) { // Not turned off in the config
						((ISupportingBlock) block).etfuturum$setSupport(parse(parts));
						if (parts.length == 2 && !parts[1].contains(":") && (Integer.parseInt(parts[1]) & SIDES) == SIDES) {
							ALWAYS_FULL.add(block);
						}
					}
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read " + FILE + ": " + e);
		}
	}

	private static IBlockSupport parse(String[] parts) {
		int[] flags = new int[16];
		Arrays.fill(flags, UNKNOWN);
		for (int i = 1; i < parts.length; i++) {
			int split = parts[i].indexOf(':');
			if (split < 0) {
				Arrays.fill(flags, Integer.parseInt(parts[i]));
			} else {
				flags[Integer.parseInt(parts[i].substring(0, split))] = Integer.parseInt(parts[i].substring(split + 1));
			}
		}
		return (world, x, y, z) -> flags[world.getBlockMetadata(x, y, z) & 15]; // EndlessIDs lets blocks have more than 16 states
	}

	/**
	 * @return If all sides of the block can hold vines, even if it is not a normal cube
	 */
	public static boolean isAlwaysFull(Block block) {
		return ALWAYS_FULL.contains(block);
	}

	private static IBlockSupport getSupport(Block block) {
		if (block instanceof BlockSlab) {
			return (world, x, y, z) -> block.isOpaqueCube() ? ALL : (world.getBlockMetadata(x, y, z) & 8) != 0 ? UP : DOWN;
		} else if (block instanceof BlockStairs) {
			return (world, x, y, z) -> {
				int meta = world.getBlockMetadata(x, y, z);
				return 1 << 5 - (meta & 3) | ((meta & 4) != 0 ? UP : DOWN);
			};
		} else if (block instanceof BlockDoor door) {
			return (world, x, y, z) -> getDoorSupport(door.func_150012_g(world, x, y, z));
		} else if (block instanceof BlockTrapDoor) {
			return (world, x, y, z) -> {
				int meta = world.getBlockMetadata(x, y, z);
				return (meta & 4) != 0 ? 1 << TRAPDOOR_SIDE[meta & 3] : (meta & 8) != 0 ? UP & ~SPAWNS : DOWN;
			};
		} else if (block instanceof BlockFence || block instanceof BlockWall || block instanceof BlockPane) {
			return (world, x, y, z) -> CENTER_UP | CENTER_DOWN;
		} else if (block instanceof BlockFenceGate) {
			return (world, x, y, z) -> BlockFenceGate.isFenceGateOpen(world.getBlockMetadata(x, y, z)) ? 0 : CENTER_UP;
		}
		return block instanceof BlockStrawBed ? (world, x, y, z) -> DOWN : null;
	}

	private static int getDoorSupport(int meta) {
		if ((meta & 4) == 0) {
			return 1 << DOOR_SIDE[meta & 3];
		}
		int side = OPEN_DOOR_SIDE[meta & 3];
		return 1 << ((meta & 16) == 0 ? side : side ^ 1);
	}

	/**
	 * @return The flags of the block at the position, or {@link #UNKNOWN}
	 */
	static int getFlags(IBlockAccess world, int x, int y, int z) {
		//Only if the mixin is on
		IBlockSupport support = world.getBlock(x, y, z) instanceof ISupportingBlock block ? block.etfuturum$getSupport() : null;
		return support == null ? UNKNOWN : support.get(world, x, y, z);
	}

	public static boolean isFull(int flags, ForgeDirection side) {
		return (flags & 1 << side.ordinal()) != 0;
	}

	public static boolean hasCenterOnTop(int flags) {
		return (flags & CENTER_UP) != 0;
	}

	public static boolean canSpawnOn(int flags) {
		return (flags & SPAWNS) != 0;
	}

	/**
	 * @return If lily pads can be placed on the block. Packed and blue ice don't hold them.
	 */
	public static boolean isThinIce(Block block) {
		return block == Blocks.ice || ModBlocks.FROSTED_ICE.isEnabled() && block == ModBlocks.FROSTED_ICE.get()
				|| ModBlocks.BRITTLE_ICE.isEnabled() && block == ModBlocks.BRITTLE_ICE.get();
	}

	/**
	 * @return If the middle of the top of the block can hold something, such as a torch
	 */
	public static boolean canHoldOnTop(World world, int x, int y, int z) {
		return world.getBlock(x, y, z).canPlaceTorchOnTop(world, x, y, z);
	}

	/**
	 * @return If something, such as a lantern, can hang from the middle of the block
	 */
	public static boolean canHangFrom(IBlockAccess world, int x, int y, int z) {
		int flags = getFlags(world, x, y, z);
		return flags == UNKNOWN ? world.getBlock(x, y, z).isSideSolid(world, x, y, z, ForgeDirection.DOWN) : (flags & CENTER_DOWN) != 0;
	}

	/**
	 * @return If the side of the block can hold vines, glow lichen and similar blocks, which also grow on leaves
	 */
	public static boolean canHoldVines(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
		Block block = world.getBlock(x, y, z);
		return block.isSideSolid(world, x, y, z, side) || ConfigFunctions.enableModernBlockPlacement && block.isLeaves(world, x, y, z);
	}

	/**
	 * @return If the edges of the top of the block can hold something, such as rails, even if the middle is open
	 */
	public static boolean hasRigidTop(IBlockAccess world, int x, int y, int z) {
		int flags = getFlags(world, x, y, z);
		return flags == UNKNOWN ? World.doesBlockHaveSolidTopSurface(world, x, y, z) : (flags & RIGID) != 0;
	}
}
