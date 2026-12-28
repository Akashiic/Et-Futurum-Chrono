package ganymedes01.etfuturum.entities.villager.routine;

import ganymedes01.etfuturum.entities.villager.VillagerData;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

/**
 * Lets golems attack players that a villager close by has heard very bad things about.
 */
public class EntityAIDefendVillagers extends EntityAITarget {

	private static final int BAD_REPUTATION = -100;
	private static final double RANGE = 10;
	private static final double HEIGHT = 8;

	private EntityPlayer target;

	public EntityAIDefendVillagers(EntityCreature golem) {
		super(golem, false, true);
		setMutexBits(1);
	}

	@Override
	public boolean shouldExecute() {
		target = null;
		AxisAlignedBB box = taskOwner.boundingBox.expand(RANGE, HEIGHT, RANGE);
		List<?> players = taskOwner.worldObj.getEntitiesWithinAABB(EntityPlayer.class, box);
		if (players.isEmpty()) {
			return false;
		}
		for (Object entity : taskOwner.worldObj.getEntitiesWithinAABB(EntityVillager.class, box)) {
			VillagerData data = VillagerData.get((EntityVillager) entity);
			for (Object player : players) {
				if (data != null && data.getReputation((EntityPlayer) player) <= BAD_REPUTATION && isSuitableTarget((EntityPlayer) player, false)) {
					target = (EntityPlayer) player;
				}
			}
		}
		return target != null;
	}

	@Override
	public void startExecuting() {
		taskOwner.setAttackTarget(target);
		super.startExecuting();
	}
}
