package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.offhand.OtherHand;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.function.Predicate;

/**
 * Like the vanilla tempt task, but for any item that fulfills a condition, and it works while swimming.
 */
public class EntityAITemptWith extends EntityAIBase {

	private static final int COOLDOWN = 100;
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
		player = entity.worldObj.getClosestPlayerToEntity(entity, RANGE);
		return isTempting();
	}

	@Override
	public boolean continueExecuting() {
		return isTempting() && player.isEntityAlive() && entity.getDistanceSqToEntity(player) < RANGE * RANGE;
	}

	/**
	 * @return How close it gets to the player
	 */
	protected double getStopDistance() {
		return STOP_DISTANCE;
	}

	private boolean isTempting() {
		return player != null && (isFood(player.getHeldItem()) || isFood(OtherHand.get(player)));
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
