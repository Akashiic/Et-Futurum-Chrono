package ganymedes01.etfuturum.entities.villager.routine;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.util.ChunkCoordinates;

/**
 * Where to go, how fast, and how many blocks before it to stop.
 */
@Desugar
record WalkTarget(Target target, double speed, int closeEnough) {

	WalkTarget(ChunkCoordinates block, double speed, int closeEnough) {
		this(new Target(block), speed, closeEnough);
	}

	static int getManhattanDistance(ChunkCoordinates a, ChunkCoordinates b) {
		return Math.abs(a.posX - b.posX) + Math.abs(a.posY - b.posY) + Math.abs(a.posZ - b.posZ);
	}

	boolean isReached(VillagerMind mind) {
		return getManhattanDistance(target.getBlock(), mind.getBlock()) <= closeEnough;
	}
}
