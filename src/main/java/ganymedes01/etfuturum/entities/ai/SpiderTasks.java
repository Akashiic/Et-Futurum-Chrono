package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityArmadillo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.player.EntityPlayer;

/**
 * What spiders and cave spiders do in newer versions. They had no tasks before.
 */
public final class SpiderTasks {

	private static final float BRIGHT = 0.5F;
	private static final double WANDER_SPEED = 0.8D;
	private static final float ARMADILLO_DISTANCE = 6;

	private SpiderTasks() {
	}

	public static void addTo(EntitySpider spider) {
		spider.tasks.addTask(1, new EntityAISwimming(spider));
		spider.tasks.addTask(1, new EntityAIRiddenByMob(spider, 1, WANDER_SPEED));
		if (ConfigEntities.enableArmadillos) {
			spider.tasks.addTask(2, new EntityAICustomAvoidEntity(spider, EntityArmadillo.class, ARMADILLO_DISTANCE, 1, 1.2D, armadillo -> !((EntityArmadillo) armadillo).isScared()));
		}
		spider.tasks.addTask(3, new EntityAILeapAtTarget(spider, 0.4F));
		spider.tasks.addTask(4, new Attack(spider));
		spider.tasks.addTask(5, new EntityAIWander(spider, WANDER_SPEED));
		spider.tasks.addTask(6, new EntityAIWatchClosest(spider, EntityPlayer.class, 8));
		spider.tasks.addTask(6, new EntityAILookIdle(spider));
		spider.targetTasks.addTask(1, new EntityAIHurtByTarget(spider, false));
		spider.targetTasks.addTask(2, new FindTarget(spider, EntityPlayer.class));
		spider.targetTasks.addTask(3, new FindTarget(spider, EntityIronGolem.class));
	}

	private static boolean isInLight(EntitySpider spider) {
		return spider.getBrightness(1) >= BRIGHT;
	}

	private static class Attack extends EntityAIAttackOnCollide {

		private static final int LOSE_INTEREST_CHANCE = 100;

		private final EntitySpider spider;

		private Attack(EntitySpider spider) {
			super(spider, 1, true);
			this.spider = spider;
		}

		@Override
		public boolean shouldExecute() {
			return spider.riddenByEntity == null && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			if (isInLight(spider) && spider.getRNG().nextInt(LOSE_INTEREST_CHANCE) == 0) {
				spider.setAttackTarget(null);
				return false;
			}
			return super.continueExecuting();
		}
	}

	private static class FindTarget extends EntityAINearestAttackableTarget {

		private static final int CHANCE = 3;

		private final EntitySpider spider;

		private FindTarget(EntitySpider spider, Class<? extends EntityLivingBase> type) {
			super(spider, type, CHANCE, true);
			this.spider = spider;
		}

		@Override
		public boolean shouldExecute() {
			return !isInLight(spider) && super.shouldExecute();
		}
	}
}
