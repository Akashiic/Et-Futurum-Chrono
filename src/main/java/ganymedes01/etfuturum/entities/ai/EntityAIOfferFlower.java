package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.EntityCopperGolem;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;

/**
 * Iron golems show their poppy to copper golems like they do to villagers, and then put it on their antenna.
 */
public class EntityAIOfferFlower extends EntityAIBase {

	private static final int CHANCE = 8000;
	private static final int OFFER_TICKS = 400;

	private final EntityIronGolem golem;
	private EntityCopperGolem friend;
	private int ticks;

	public EntityAIOfferFlower(EntityIronGolem golem) {
		this.golem = golem;
		setMutexBits(3);
	}

	private AxisAlignedBB getRange() {
		return golem.boundingBox.expand(6, 2, 6);
	}

	@Override
	public boolean shouldExecute() {
		if (!golem.worldObj.isDaytime() || golem.getRNG().nextInt(CHANCE) != 0) {
			return false;
		}
		friend = (EntityCopperGolem) golem.worldObj.findNearestEntityWithinAABB(EntityCopperGolem.class, getRange(), golem);
		return friend != null;
	}

	@Override
	public boolean continueExecuting() {
		return ticks > 0;
	}

	@Override
	public void startExecuting() {
		ticks = OFFER_TICKS;
		golem.setHoldingRose(true);
	}

	@Override
	public void updateTask() {
		golem.getLookHelper().setLookPositionWithEntity(friend, 30, 30);
		ticks--;
	}

	@Override
	public void resetTask() {
		golem.setHoldingRose(false);
		if (ticks <= 0 && friend.isEntityAlive() && friend.getEquipmentInSlot(EntityCopperGolem.ANTENNA_SLOT) == null && getRange().intersectsWith(friend.boundingBox)) {
			friend.setCurrentItemOrArmor(EntityCopperGolem.ANTENNA_SLOT, new ItemStack(Blocks.red_flower));
		}
		friend = null;
	}
}
