package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.StatList;

import java.util.List;
import java.util.function.Consumer;

/**
 * Like the vanilla breeding task, for animals that get something else than a baby right away.
 */
public class EntityAIBreed extends EntityAIBase {

	private static final int BREED_TICKS = 60;
	private static final int BREED_COOLDOWN = 6000;
	private static final double SEARCH_RANGE = 8;
	private static final double BREED_DISTANCE = 3;

	private final EntityAnimal animal;
	private final double speed;
	private final Consumer<EntityAnimal> onBreed;
	private EntityAnimal mate;
	private int ticks;

	/**
	 * @param onBreed Called with the other parent
	 */
	public EntityAIBreed(EntityAnimal animal, double speed, Consumer<EntityAnimal> onBreed) {
		this.animal = animal;
		this.speed = speed;
		this.onBreed = onBreed;
		setMutexBits(3);
	}

	@Override
	@SuppressWarnings("unchecked")
	public boolean shouldExecute() {
		if (!animal.isInLove()) {
			return false;
		}
		mate = null;
		double closest = Double.MAX_VALUE;
		for (EntityAnimal other : (List<EntityAnimal>) animal.worldObj.getEntitiesWithinAABB(animal.getClass(), animal.boundingBox.expand(SEARCH_RANGE, SEARCH_RANGE, SEARCH_RANGE))) {
			double distance = animal.getDistanceSqToEntity(other);
			if (distance < closest && animal.canMateWith(other)) {
				mate = other;
				closest = distance;
			}
		}
		return mate != null;
	}

	@Override
	public boolean continueExecuting() {
		return mate.isEntityAlive() && mate.isInLove() && animal.isInLove() && ticks < BREED_TICKS;
	}

	@Override
	public void resetTask() {
		mate = null;
		ticks = 0;
	}

	@Override
	public void updateTask() {
		animal.getLookHelper().setLookPositionWithEntity(mate, 10, animal.getVerticalFaceSpeed());
		if (ticks % 5 == 0) {
			animal.getNavigator().tryMoveToEntityLiving(mate, speed);
		}
		ticks++;
		if (ticks >= BREED_TICKS && animal.getDistanceSqToEntity(mate) < BREED_DISTANCE * BREED_DISTANCE + animal.width * animal.width) {
			breed();
		}
	}

	private void breed() {
		EntityPlayer player = animal.func_146083_cb() != null ? animal.func_146083_cb() : mate.func_146083_cb();
		if (player != null) {
			OverworldAdvancementHandler.onBred(player, animal, null);
			player.triggerAchievement(StatList.field_151186_x/*animalsBredStat*/);
		}
		animal.setGrowingAge(BREED_COOLDOWN);
		mate.setGrowingAge(BREED_COOLDOWN);
		animal.resetInLove();
		mate.resetInLove();
		onBreed.accept(mate);
		animal.worldObj.setEntityState(animal, (byte) 18);
		if (animal.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			animal.worldObj.spawnEntityInWorld(new EntityXPOrb(animal.worldObj, animal.posX, animal.posY, animal.posZ, animal.getRNG().nextInt(7) + 1));
		}
	}
}
