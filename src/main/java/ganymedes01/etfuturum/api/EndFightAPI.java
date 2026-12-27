package ganymedes01.etfuturum.api;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import ganymedes01.etfuturum.world.end.fight.EndSpike;
import ganymedes01.etfuturum.world.end.gen.WorldGenEndGateway;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

/**
 * For mods that generate the terrain of the End. Can be used by reflection, nothing here will be renamed.
 */
public final class EndFightAPI {

	/**
	 * Goes up when something is added.
	 */
	public static final int VERSION = 1;

	private EndFightAPI() {
	}

	/**
	 * @return If this mod takes care of the dragon, the podium in the middle and the ring of gateways in this world. Then the generator should add none
	 * of them, only the pillars. Always false on clients.
	 */
	public static boolean isActive(World world) {
		return EndDragonFight.isActive(world);
	}

	/**
	 * The 10 obsidian pillars, which depend on the seed like in newer versions.
	 *
	 * @return For each of them x and z of the middle, the radius, the height of the bedrock at the top, and 1 if there are iron bars around the crystal
	 */
	public static int[][] getSpikes(World world) {
		List<EndSpike> spikes = EndSpike.getAll(world);
		int[][] result = new int[spikes.size()][];
		for (int i = 0; i < result.length; i++) {
			EndSpike spike = spikes.get(i);
			result[i] = new int[]{spike.x, spike.z, spike.radius, spike.height, spike.isGuarded ? 1 : 0};
		}
		return result;
	}

	/**
	 * Builds a pillar and its crystal. It changes blocks up to 5 blocks away from the middle, and doesn't update those next to them.
	 *
	 * @param index The one in {@link #getSpikes}
	 */
	public static void placeSpike(World world, int index, Random rand) {
		EndSpike.getAll(world).get(index).generate(world, rand);
	}

	/**
	 * Builds a gateway with the bedrock around it, a block away on the sides and two blocks up and down.
	 *
	 * @param isExact If it leads exactly to these coordinates, and not to the highest block around them
	 * @return false if gateways are disabled
	 */
	public static boolean placeGateway(World world, int x, int y, int z, int exitX, int exitY, int exitZ, boolean isExact) {
		if (!ModBlocks.END_GATEWAY.isEnabled()) {
			return false;
		}
		return new WorldGenEndGateway(new ChunkCoordinates(exitX, exitY, exitZ), isExact).generate(world, world.rand, x, y, z);
	}
}
