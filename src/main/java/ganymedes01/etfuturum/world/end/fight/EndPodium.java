package ganymedes01.etfuturum.world.end.fight;

import net.minecraft.block.Block;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEndPortal;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import java.util.ArrayList;
import java.util.List;

/**
 * The fountain in the middle of the End, which is the way home while it is active. Its position is the one of the lowest bedrock of the pillar.
 */
final class EndPodium {

	private static final int RADIUS = 4;
	private static final double RIM_SQ = 3.5D * 3.5D;
	private static final double INSIDE_SQ = 2.5D * 2.5D;
	private static final int PILLAR_HEIGHT = 4;
	private static final int TORCH_HEIGHT = 2;
	private static final int UPDATE_ALL = 3;

	private EndPodium() {
	}

	static void place(World world, ChunkCoordinates pos, boolean isActive) {
		boolean couldAddPortals = BlockEndPortal.field_149948_a;
		// Otherwise they vanish outside of the Overworld
		BlockEndPortal.field_149948_a = true;
		try {
			for (int i = -RADIUS; i <= RADIUS; i++) {
				for (int k = -RADIUS; k <= RADIUS; k++) {
					for (int j = -1; j <= RADIUS; j++) {
						double distance = i * i + j * j + k * k;
						if (distance >= RIM_SQ || isPillar(i, j, k)) {
							continue;
						}
						boolean isInside = distance < INSIDE_SQ;
						if (j < 0) {
							set(world, pos, i, j, k, isInside ? Blocks.bedrock : Blocks.end_stone, isActive && !isInside);
						} else if (j > 0) {
							set(world, pos, i, j, k, Blocks.air, isActive);
						} else if (isInside) {
							set(world, pos, i, j, k, isActive ? Blocks.end_portal : Blocks.air, isActive);
						} else {
							set(world, pos, i, j, k, Blocks.bedrock, false);
						}
					}
				}
			}
			for (int j = 0; j < PILLAR_HEIGHT; j++) {
				set(world, pos, 0, j, 0, Blocks.bedrock, isActive);
			}
			setTorch(world, pos, 1, 0, 1);
			setTorch(world, pos, -1, 0, 2);
			setTorch(world, pos, 0, 1, 3);
			setTorch(world, pos, 0, -1, 4);
		} finally {
			BlockEndPortal.field_149948_a = couldAddPortals;
		}
	}

	private static boolean isPillar(int i, int j, int k) {
		return j >= 0 && (i == 0 && k == 0 || j == TORCH_HEIGHT && Math.abs(i) + Math.abs(k) == 1);
	}

	private static void set(World world, ChunkCoordinates pos, int i, int j, int k, Block block, boolean dropsOld) {
		int x = pos.posX + i;
		int y = pos.posY + j;
		int z = pos.posZ + k;
		Block old = world.getBlock(x, y, z);
		if (old == block) {
			return;
		}
		if (dropsOld && old.getBlockHardness(world, x, y, z) >= 0) {
			world.func_147480_a/*destroyBlock*/(x, y, z, true);
		}
		world.setBlock(x, y, z, block, 0, UPDATE_ALL);
	}

	private static void setTorch(World world, ChunkCoordinates pos, int i, int k, int side) {
		world.setBlock(pos.posX + i, pos.posY + TORCH_HEIGHT, pos.posZ + k, Blocks.torch, side, UPDATE_ALL);
	}

	/**
	 * Turns all of its bedrock and portals into end stone.
	 */
	static void bury(World world, ChunkCoordinates pos) {
		for (int i = -3; i <= 3; i++) {
			for (int k = -3; k <= 3; k++) {
				for (int j = -1; j < PILLAR_HEIGHT; j++) {
					Block block = world.getBlock(pos.posX + i, pos.posY + j, pos.posZ + k);
					if (block == Blocks.bedrock || block == Blocks.end_portal) {
						world.setBlock(pos.posX + i, pos.posY + j, pos.posZ + k, Blocks.end_stone);
					}
				}
			}
		}
	}

	/* Finding it */

	/**
	 * @return The portal blocks in the chunks up to that far away from the middle, which have to be loaded
	 */
	static List<TileEntity> findPortalBlocks(World world, int chunkRadius) {
		List<TileEntity> found = new ArrayList<>();
		for (int chunkX = -chunkRadius; chunkX <= chunkRadius; chunkX++) {
			for (int chunkZ = -chunkRadius; chunkZ <= chunkRadius; chunkZ++) {
				if (!world.getChunkProvider().chunkExists(chunkX, chunkZ)) {
					continue;
				}
				Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
				for (Object tile : chunk.chunkTileEntityMap.values()) {
					if (tile instanceof TileEntityEndPortal portal && !portal.isInvalid()) {
						found.add(portal);
					}
				}
			}
		}
		return found;
	}

	/**
	 * @return Where one is, active or not, or null
	 */
	static ChunkCoordinates find(World world, int chunkRadius) {
		for (TileEntity portal : findPortalBlocks(world, chunkRadius)) {
			for (int i = -2; i <= 2; i++) {
				for (int k = -2; k <= 2; k++) {
					if (isAt(world, portal.xCoord + i, portal.yCoord, portal.zCoord + k)) {
						return new ChunkCoordinates(portal.xCoord + i, portal.yCoord, portal.zCoord + k);
					}
				}
			}
		}
		for (int y = world.getPrecipitationHeight(0, 0); y > 0; y--) {
			if (isAt(world, 0, y, 0)) {
				return new ChunkCoordinates(0, y, 0);
			}
		}
		return null;
	}

	private static boolean isAt(World world, int x, int y, int z) {
		for (int j = 0; j < PILLAR_HEIGHT; j++) {
			if (world.getBlock(x, y + j, z) != Blocks.bedrock) {
				return false;
			}
		}
		for (int i = -3; i <= 3; i++) {
			for (int k = -3; k <= 3; k++) {
				int distance = i * i + k * k;
				if (distance < INSIDE_SQ && world.getBlock(x + i, y - 1, z + k) != Blocks.bedrock
						|| distance >= INSIDE_SQ && distance < RIM_SQ && world.getBlock(x + i, y, z + k) != Blocks.bedrock) {
					return false;
				}
			}
		}
		return true;
	}
}
