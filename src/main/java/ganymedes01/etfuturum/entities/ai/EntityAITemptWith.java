package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.offhand.OtherHand;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.function.Predicate;

/**
 * Like the vanilla tempt task, but for any item that fulfills a condition, and it works while swimming.
 */
public class EntityAITemptWith extends EntityAIBase {

	/** About 100 ticks, because tasks that don't run are asked in every third tick. */
	private static final int COOLDOWN = 34;
	private static final double RANGE = 10;
	private static final double STOP_DISTANCE = 2.5D;

	protected final EntityCreature entity;
	private final double speed;
	private final Predicate<ItemStack> food;
	protected EntityPlayer player;
	private int cooldown;

	public EntityAITemptWith(EntityCreature entity, double speed, Predicate<ItemStack> food) {
		this.entity = entity;
		this.speed = speed;
		this.food = food;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		if (cooldown > 0) {
			cooldown--;
			return false;
		}
		player = findPlayer();
		return player != null;
	}

	@Override
	public boolean continueExecuting() {
		player = findPlayer();
		return player != null;
	}

	/**
	 * @return The nearest one with food, others can be closer
	 */
	@SuppressWarnings("unchecked")
	private EntityPlayer findPlayer() {
		EntityPlayer nearest = null;
		double nearestDistance = RANGE * RANGE;
		for (EntityPlayer candidate : (List<EntityPlayer>) entity.worldObj.playerEntities) {
			double distance = entity.getDistanceSqToEntity(candidate);
			if (distance < nearestDistance && candidate.isEntityAlive() && !SpectatorMode.isSpectator(candidate) && (isFood(candidate.getHeldItem()) || isFood(OtherHand.get(candidate)))) {
				nearest = candidate;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	/**
	 * @return How close it gets to the player
	 */
	protected double getStopDistance() {
		return STOP_DISTANCE;
	}

	private boolean isFood(ItemStack stack) {
		return stack != null && food.test(stack);
	}

	@Override
	public void updateTask() {
		entity.getLookHelper().setLookPositionWithEntity(player, 30, entity.getVerticalFaceSpeed());
		if (entity.getDistanceSqToEntity(player) < getStopDistance() * getStopDistance()) {
			entity.getNavigator().clearPathEntity();
		} else if (entity.ticksExisted % 5 == 0 || entity.getNavigator().noPath()) {
			entity.getNavigator().tryMoveToEntityLiving(player, speed);
		}
	}

	@Override
	public void resetTask() {
		player = null;
		entity.getNavigator().clearPathEntity();
		cooldown = COOLDOWN;
	}
}
