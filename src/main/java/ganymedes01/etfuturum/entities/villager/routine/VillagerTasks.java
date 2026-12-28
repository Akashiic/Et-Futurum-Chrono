package ganymedes01.etfuturum.entities.villager.routine;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIDefendVillage;
import net.minecraft.entity.ai.EntityAIFollowGolem;
import net.minecraft.entity.ai.EntityAILookAtTradePlayer;
import net.minecraft.entity.ai.EntityAIMoveIndoors;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIPlay;
import net.minecraft.entity.ai.EntityAIRestrictOpenDoor;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry;
import net.minecraft.entity.ai.EntityAITradePlayer;
import net.minecraft.entity.ai.EntityAIVillagerMate;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityAIWatchClosest2;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntityVillager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Takes out what villagers and golems of this version do, and puts in what they do in newer versions. What other mods have added stays.
 */
public final class VillagerTasks {

	private static final int ROUTINE_PRIORITY = 5;
	private static final int STAY_PRIORITY = 4;
	private static final int DEFEND_PRIORITY = 1;

	private static final Set<Class<?>> VILLAGER_TASKS = new HashSet<>(Arrays.asList(EntityAIAvoidEntity.class, EntityAITradePlayer.class, EntityAILookAtTradePlayer.class, EntityAIMoveIndoors.class,
			EntityAIRestrictOpenDoor.class, EntityAIMoveTowardsRestriction.class, EntityAIVillagerMate.class, EntityAIFollowGolem.class, EntityAIPlay.class, EntityAIWatchClosest.class,
			EntityAIWatchClosest2.class, EntityAIWander.class));
	private static final Set<Class<?>> GOLEM_TASKS = new HashSet<>(Arrays.asList(EntityAIMoveThroughVillage.class, EntityAIMoveTowardsRestriction.class, EntityAIWander.class, EntityAIDefendVillage.class));

	private VillagerTasks() {
	}

	/**
	 * Only these exact classes, so that tasks which other mods made from them are not lost.
	 */
	private static void remove(EntityAITasks tasks, Set<Class<?>> classes) {
		for (Object task : new ArrayList<Object>(tasks.taskEntries)) {
			EntityAIBase action = ((EntityAITaskEntry) task).action;
			if (classes.contains(action.getClass())) {
				tasks.removeTask(action);
			}
		}
	}

	private static boolean has(EntityLiving entity, Class<?> task) {
		for (Object entry : entity.tasks.taskEntries) {
			if (((EntityAITaskEntry) entry).action.getClass() == task) {
				return true;
			}
		}
		return false;
	}

	public static void replace(EntityVillager villager) {
		VillagerMind mind = VillagerMind.get(villager);
		if (mind != null && !has(villager, EntityAIFollowRoutine.class)) {
			remove(villager.tasks, VILLAGER_TASKS);
			villager.tasks.addTask(ROUTINE_PRIORITY, new EntityAIFollowRoutine(mind));
		}
	}

	/**
	 * It still gives flowers to children.
	 */
	public static void replace(EntityIronGolem golem) {
		if (!has(golem, EntityAIStayInVillage.class)) {
			remove(golem.tasks, GOLEM_TASKS);
			remove(golem.targetTasks, GOLEM_TASKS);
			golem.tasks.addTask(STAY_PRIORITY, new EntityAIStayInVillage(golem));
			golem.targetTasks.addTask(DEFEND_PRIORITY, new EntityAIDefendVillagers(golem));
		}
	}
}
