package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.PathEntity;

/**
 * Mobs that think with a brain in newer versions give up a walk after some time, wherever they are then, so slow ones seldom get to where they wanted.
 */
public class WalkLimit {

	private final int min;
	private final int max;
	private int ticks;
	private PathEntity path;

	public WalkLimit() {
		this(150, 250);
	}

	public WalkLimit(int min, int max) {
		this.min = min;
		this.max = max;
	}

	public void start(EntityLiving mob) {
		ticks = min + mob.getRNG().nextInt(max - min + 1);
		path = null;
	}

	/**
	 * Has to be asked once per tick.
	 */
	public boolean isWalking(EntityLiving mob) {
		path = mob.getNavigator().getPath();
		return --ticks > 0 && !mob.getNavigator().noPath();
	}

	/**
	 * Forgets the path, unless something else has already found another one.
	 */
	public void stop(EntityLiving mob) {
		if (path != null && mob.getNavigator().getPath() == path) {
			mob.getNavigator().clearPathEntity();
		}
		path = null;
	}
}
