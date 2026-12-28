package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.EntityHusk;
import ganymedes01.etfuturum.entities.EntityTurtle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

/**
 * What zombies do in newer versions.
 */
public final class ZombieTasks {

	private static final int ZOMBIE_HORSE = 3;
	private static final int TARGET_CHANCE = 3;

	private ZombieTasks() {
	}

	/**
	 * Has to be called in the constructor, before other mods add their own.
	 */
	public static void set(EntityZombie zombie) {
		zombie.getNavigator().setBreakDoors(false);
		zombie.tasks.taskEntries.clear();
		zombie.tasks.addTask(0, new EntityAISwimming(zombie));
		zombie.tasks.addTask(3, new EntityAIAttackOnCollide(zombie, 1, false));
		if (ModBlocks.TURTLE_EGG.isEnabled()) {
			zombie.tasks.addTask(4, new EntityAIBreakTurtleEgg(zombie, 1));
		}
		zombie.tasks.addTask(5, new EntityAIMoveTowardsRestriction(zombie, 1));
		zombie.tasks.addTask(6, new EntityAIMoveThroughVillage(zombie, 1, true));
		zombie.tasks.addTask(7, new EntityAIWander(zombie, 1));
		zombie.tasks.addTask(8, new EntityAIWatchClosest(zombie, EntityPlayer.class, 8));
		zombie.tasks.addTask(8, new EntityAILookIdle(zombie));

		zombie.targetTasks.taskEntries.clear();
		zombie.targetTasks.addTask(1, new EntityAIHurtByTarget(zombie, true));
		zombie.targetTasks.addTask(2, new EntityAINearestAttackableTarget(zombie, EntityPlayer.class, TARGET_CHANCE, true));
		zombie.targetTasks.addTask(3, new EntityAINearestAttackableTarget(zombie, EntityVillager.class, TARGET_CHANCE, false));
		zombie.targetTasks.addTask(3, new EntityAINearestAttackableTarget(zombie, EntityIronGolem.class, TARGET_CHANCE, true));
		zombie.targetTasks.addTask(5, new EntityAITargetAround(zombie, EntityTurtle.class, TARGET_CHANCE, true, target -> ((EntityTurtle) target).isChild() && !target.isInWater()));
	}

	/**
	 * @return A new one of the same kind
	 */
	public static EntityZombie createReinforcement(EntityZombie zombie) {
		Entity entity = EntityList.createEntityByName(EntityList.getEntityString(zombie), zombie.worldObj);
		return entity instanceof EntityZombie reinforcement ? reinforcement : new EntityZombie(zombie.worldObj);
	}

	/**
	 * @return If a new zombie that already has its position could also spawn there by itself
	 */
	public static boolean canAppear(EntityZombie zombie) {
		if (zombie instanceof EntityHusk && !zombie.worldObj.canBlockSeeTheSky(MathHelper.floor_double(zombie.posX), MathHelper.floor_double(zombie.boundingBox.minY), MathHelper.floor_double(zombie.posZ))) {
			return false;
		}
		return zombie.getCanSpawnHere();
	}

	public static boolean canHaveSpear() {
		return ModItems.IRON_SPEAR.isEnabled();
	}

	public static boolean isOnZombieHorse(Entity zombie) {
		return zombie.ridingEntity instanceof EntityHorse horse && horse.getHorseType() == ZOMBIE_HORSE;
	}
}
