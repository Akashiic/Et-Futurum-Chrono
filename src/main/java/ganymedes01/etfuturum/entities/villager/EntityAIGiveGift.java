package ganymedes01.etfuturum.entities.villager;

import ganymedes01.etfuturum.entities.villager.routine.VillagerMind;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Lets villagers throw something at who has won a raid, once in a while.
 */
public class EntityAIGiveGift extends EntityAIBase {

	private static final double SPEED = 0.5D;
	private static final int INTERVAL = 600;
	private static final int RANDOM_INTERVAL = 6000;
	private static final int CHECK_INTERVAL = 20;
	private static final int RANGE = 16;
	private static final double THROW_DISTANCE_SQ = 25;
	private static final int AIM_TIME = 20;
	private static final double THROW_SPEED = 0.3D;

	private final EntityVillager villager;
	private EntityPlayer hero;
	private int timeUntilGift = INTERVAL;
	private int nextCheck;
	private int time;

	public EntityAIGiveGift(EntityVillager villager) {
		this.villager = villager;
		nextCheck = villager.getRNG().nextInt(CHECK_INTERVAL);
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		if (villager.ticksExisted < nextCheck) {
			return false;
		}
		nextCheck = villager.ticksExisted + CHECK_INTERVAL;
		hero = villager.worldObj.getClosestPlayerToEntity(villager, RANGE);
		if (!isHeroVisible()) {
			return false;
		}
		timeUntilGift -= CHECK_INTERVAL;
		VillagerMind mind = VillagerMind.get(villager);
		return timeUntilGift <= 0 && !villager.isTrading() && (mind == null || mind.canGiveGift());
	}

	private boolean isHeroVisible() {
		return hero != null && hero.isEntityAlive() && hero.isPotionActive(ModPotions.heroOfTheVillage) && villager.getDistanceSqToEntity(hero) <= RANGE * RANGE
				&& villager.getEntitySenses().canSee(hero);
	}

	@Override
	public void startExecuting() {
		time = 0;
	}

	@Override
	public boolean continueExecuting() {
		return isHeroVisible();
	}

	@Override
	public void updateTask() {
		time++;
		villager.getLookHelper().setLookPositionWithEntity(hero, 30, 30);
		if (villager.getDistanceSqToEntity(hero) > THROW_DISTANCE_SQ) {
			villager.getNavigator().tryMoveToEntityLiving(hero, SPEED);
		} else if (time > AIM_TIME) {
			List<ItemStack> gifts = HeroGifts.get(villager);
			if (!gifts.isEmpty()) {
				throwGift(gifts.get(villager.getRNG().nextInt(gifts.size())).copy());
			}
			hero = null;
		}
	}

	private void throwGift(ItemStack gift) {
		double y = villager.posY + villager.getEyeHeight() - 0.3D;
		EntityItem item = new EntityItem(villager.worldObj, villager.posX, y, villager.posZ, gift);
		double x = hero.posX - villager.posX;
		double height = hero.boundingBox.minY - villager.posY;
		double z = hero.posZ - villager.posZ;
		double length = Math.max(Math.sqrt(x * x + height * height + z * z), 1.0E-4D);
		item.motionX = x / length * THROW_SPEED;
		item.motionY = height / length * THROW_SPEED;
		item.motionZ = z / length * THROW_SPEED;
		item.delayBeforeCanPickup = 10;
		villager.worldObj.spawnEntityInWorld(item);
	}

	@Override
	public void resetTask() {
		hero = null;
		timeUntilGift = INTERVAL + villager.getRNG().nextInt(RANDOM_INTERVAL + 1);
		villager.getNavigator().clearPathEntity();
	}
}
