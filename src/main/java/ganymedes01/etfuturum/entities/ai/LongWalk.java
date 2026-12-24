package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Vec3;

/**
 * Mobs only find a way to places within their follow range. To get farther, they have to go there step by step.
 */
public final class LongWalk {

	private static final int STEP = 16;
	private static final int STEP_HEIGHT = 7;

	private LongWalk() {
	}

	/**
	 * @return false if there is no way
	 */
	public static boolean walk(EntityCreature entity, ChunkCoordinates target, double speed) {
		if (entity.getNavigator().tryMoveToXYZ(target.posX + 0.5D, target.posY, target.posZ + 0.5D, speed)) {
			return true;
		}
		Vec3 step = RandomPositionGenerator.findRandomTargetBlockTowards(entity, STEP, STEP_HEIGHT, Vec3.createVectorHelper(target.posX + 0.5D, target.posY, target.posZ + 0.5D));
		return step != null && entity.getNavigator().tryMoveToXYZ(step.xCoord, step.yCoord, step.zCoord, speed);
	}
}
