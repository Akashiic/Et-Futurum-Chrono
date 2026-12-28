package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntityFox;
import ganymedes01.etfuturum.entities.EntityRabbit;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.PanicCauses;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityWolf;

/**
 * What wolves hunt and run from in newer versions.
 */
public final class WolfTasks {

	private static final int HUNT_CHANCE = 3;
	private static final double ALERT_RANGE = 16;

	private WolfTasks() {
	}

	public static boolean isPrey(Entity entity) {
		return entity instanceof EntitySheep || entity instanceof EntityRabbit || entity instanceof EntityFox;
	}

	public static void addTo(EntityWolf wolf, NeutralAnger anger) {
		for (Object entry : wolf.targetTasks.taskEntries.toArray()) {
			if (((EntityAITasks.EntityAITaskEntry) entry).action instanceof EntityAITargetNonTamed hunt) {
				wolf.targetTasks.removeTask(hunt);
			}
		}
		wolf.tasks.addTask(1, new RunFromFire(wolf));
		wolf.targetTasks.addTask(4, new NeutralTasks.AttackAngryAt(wolf, anger));
		wolf.targetTasks.addTask(5, new Hunt(wolf, EntityAnimal.class, WolfTasks::isPrey));
		wolf.targetTasks.addTask(6, new Hunt(wolf, EntityTurtle.class, turtle -> ((EntityTurtle) turtle).isChild() && !turtle.isInWater()));
		wolf.targetTasks.addTask(7, new EntityAINearestAttackableTarget(wolf, EntitySkeleton.class, HUNT_CHANCE, false));
		wolf.targetTasks.addTask(8, new NeutralTasks.BlameEveryone(wolf, anger, ALERT_RANGE));
	}

	/**
	 * Only wild ones hunt.
	 */
	private static class Hunt extends EntityAICustomNearestAttackableTarget {

		private final EntityWolf wolf;

		private Hunt(EntityWolf wolf, Class<? extends Entity> type, IEntitySelector prey) {
			super(wolf, type, HUNT_CHANCE, false, false, prey);
			this.wolf = wolf;
		}

		@Override
		public boolean shouldExecute() {
			return !wolf.isTamed() && super.shouldExecute();
		}
	}

	/**
	 * They fight back against everything else.
	 */
	private static class RunFromFire extends EntityAIPanic {

		private static final double SPEED = 1.5D;

		private final EntityWolf wolf;

		private RunFromFire(EntityWolf wolf) {
			super(wolf, SPEED);
			this.wolf = wolf;
		}

		@Override
		public boolean shouldExecute() {
			return PanicCauses.isInDangerousPlace(wolf) && super.shouldExecute();
		}
	}
}
