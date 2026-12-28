package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.monster.EntityZombie;

import java.util.ArrayList;
import java.util.List;

/**
 * What the zombies of vanilla need to turn into drowned and frostbites, see {@link MobConversion}.
 */
public final class ZombieDrowning {

	/** The game only uses it for zombies that turn into villagers, with the value 1. */
	private static final int CONVERTING = 14;
	private static final byte NOTHING = 0;
	private static final byte INTO_MONSTER = 2;

	private ZombieDrowning() {
	}

	/**
	 * Tells the client if the zombie shakes.
	 */
	public static void update(EntityZombie zombie) {
		if (!zombie.isConverting()) {
			zombie.getDataWatcher().updateObject(CONVERTING, MobConversion.DROWNING.isConverting(zombie) || MobConversion.FREEZING.isConverting(zombie) ? INTO_MONSTER : NOTHING);
		}
	}

	public static boolean isTurningIntoMonster(EntityZombie zombie) {
		return zombie.getDataWatcher().getWatchableObjectByte(CONVERTING) == INTO_MONSTER;
	}

	/**
	 * Zombies don't swim in newer versions, so they walk on the ground of the water. Only for those that change in there, not for zombies of other mods.
	 */
	public static void letSink(Entity entity) {
		if (entity.getClass() != EntityZombie.class && entity.getClass() != EntityHusk.class && entity.getClass() != EntityZombieVillager.class) {
			return;
		}
		EntityZombie zombie = (EntityZombie) entity;
		for (EntityAITasks.EntityAITaskEntry task : new ArrayList<>((List<EntityAITasks.EntityAITaskEntry>) zombie.tasks.taskEntries)) {
			if (task.action instanceof EntityAISwimming) {
				zombie.tasks.removeTask(task.action);
				zombie.getNavigator().setCanSwim(false);
			}
		}
	}
}
