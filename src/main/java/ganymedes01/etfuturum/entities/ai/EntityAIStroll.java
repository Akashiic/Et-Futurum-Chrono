package ganymedes01.etfuturum.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;

/**
 * Mobs that don't mind water, or go for a walk more often than others.
 */
public class EntityAIStroll extends EntityAIWander {

	private final boolean isOnLand;
	private final int interval;

	/**
	 * Goes anywhere, about every six seconds.
	 */
	public EntityAIStroll(EntityCreature mob, double speed) {
		this(mob, speed, false, 120);
	}

	/**
	 * @param interval How many ticks it usually takes until it goes
	 */
	public EntityAIStroll(EntityCreature mob, double speed, boolean isOnLand, int interval) {
		super(mob, speed);
		this.isOnLand = isOnLand;
		this.interval = interval;
	}

	public boolean isOnLand() {
		return isOnLand;
	}

	public int getInterval() {
		return interval;
	}
}
