package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.EntityAbstractPiglin;
import ganymedes01.etfuturum.entities.EntityTippedArrowSkeleton;
import ganymedes01.etfuturum.entities.EntityTurtle;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAITargetAround;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.init.Items;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * What skeletons and wither skeletons attack, flee from and drop. Those of other mods stay as they are.
 */
public final class NetherMobHandler {

	public static final NetherMobHandler INSTANCE = new NetherMobHandler();

	private static final int WITHER = 1;
	private static final double SKELETON_DAMAGE = 2;
	private static final double WITHER_DAMAGE = 4;
	private static final int TARGET_CHANCE = 3;
	private static final int SKULL_META = 1;
	private static final float SKULL_CHANCE = 0.025F;
	private static final float SKULL_CHANCE_PER_LEVEL = 0.01F;
	private static final float OLD_SKULL_CHANCE_PER_LEVEL = 0.005F;

	private NetherMobHandler() {
	}

	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		if (event.world.isRemote || !(event.entity instanceof EntitySkeleton skeleton)) {
			return;
		}
		boolean isNormal = ModernMobs.getType(skeleton) == EntitySkeleton.class;
		if (ConfigEntities.enableModernSkeletonAI && (isNormal || skeleton instanceof EntityTippedArrowSkeleton)) {
			skeleton.tasks.addTask(3, new EntityAIAvoidEntity(skeleton, EntityWolf.class, 6, 1, 1.2D));
			skeleton.targetTasks.addTask(3, new EntityAITargetAround(skeleton, EntityIronGolem.class, TARGET_CHANCE, true, entity -> true));
			skeleton.targetTasks.addTask(3, new EntityAITargetAround(skeleton, EntityTurtle.class, TARGET_CHANCE, true, turtle -> ((EntityTurtle) turtle).isChild() && !turtle.isInWater()));
			letSink(skeleton);
			skeleton.tasks.addTask(4, new AttackMobs(skeleton));
		}
		if (ConfigEntities.enableModernWitherSkeletons && ModernMobs.isStandIn(skeleton)) {
			//EnderIO only copies the equipment, so they would be as small and weak as normal skeletons, and could burn
			skeleton.setSkeletonType(WITHER);
			ModernMobs.updateSavedAttribute(skeleton, SharedMonsterAttributes.attackDamage, SKELETON_DAMAGE, WITHER_DAMAGE);
		}
		if (ConfigEntities.enableModernWitherSkeletons && ConfigEntities.enablePiglins && isNormal) {
			skeleton.targetTasks.addTask(3, new TargetPiglins(skeleton));
			if (!ConfigEntities.enableModernSkeletonAI) {
				skeleton.tasks.addTask(4, new AttackMobs(skeleton));
			}
		}
	}

	/**
	 * They walk on the ground of the water.
	 */
	@SuppressWarnings("unchecked")
	private static void letSink(EntitySkeleton skeleton) {
		for (EntityAITasks.EntityAITaskEntry task : new ArrayList<>((List<EntityAITasks.EntityAITaskEntry>) skeleton.tasks.taskEntries)) {
			if (task.action instanceof EntityAISwimming) {
				skeleton.tasks.removeTask(task.action);
				skeleton.getNavigator().setCanSwim(false);
			}
		}
	}

	/**
	 * Looting makes skulls more likely than it did. The normal drops already had their chance, so this only adds what is missing.
	 */
	@SubscribeEvent
	public void onDrops(LivingDropsEvent event) {
		if (!ConfigEntities.enableModernWitherSkeletons || !event.recentlyHit || event.lootingLevel <= 0 || !isWitherSkeleton(event.entityLiving)) {
			return;
		}
		for (EntityItem item : event.drops) {
			if (item.getEntityItem().getItem() == Items.skull) {
				return;
			}
		}
		float old = Math.min(1, SKULL_CHANCE + OLD_SKULL_CHANCE_PER_LEVEL * event.lootingLevel);
		float now = Math.min(1, SKULL_CHANCE + SKULL_CHANCE_PER_LEVEL * event.lootingLevel);
		EntityLivingBase skeleton = event.entityLiving;
		if (old < 1 && skeleton.getRNG().nextFloat() < (now - old) / (1 - old)) {
			event.drops.add(new EntityItem(skeleton.worldObj, skeleton.posX, skeleton.posY, skeleton.posZ, new ItemStack(Items.skull, 1, SKULL_META)));
		}
	}

	private static boolean isWitherSkeleton(EntityLivingBase entity) {
		return ModernMobs.getType(entity) == EntitySkeleton.class && ((EntitySkeleton) entity).getSkeletonType() == WITHER;
	}

	/**
	 * A skeleton can become a wither skeleton after it has joined the world.
	 */
	private static class TargetPiglins extends EntityAITargetAround {

		private final EntitySkeleton skeleton;

		private TargetPiglins(EntitySkeleton skeleton) {
			super(skeleton, EntityAbstractPiglin.class, TARGET_CHANCE, true, entity -> true);
			this.skeleton = skeleton;
		}

		@Override
		public boolean shouldExecute() {
			return isWitherSkeleton(skeleton) && super.shouldExecute();
		}
	}

	/**
	 * The normal task of skeletons without a bow only attacks players.
	 */
	private static class AttackMobs extends EntityAIAttackOnCollide {

		private static final double SPEED = 1.2D;

		private final EntitySkeleton skeleton;

		private AttackMobs(EntitySkeleton skeleton) {
			super(skeleton, SPEED, false);
			this.skeleton = skeleton;
		}

		private boolean canAttack() {
			ItemStack held = skeleton.getHeldItem();
			return (ConfigEntities.enableModernSkeletonAI || isWitherSkeleton(skeleton)) && !(skeleton.getAttackTarget() instanceof EntityPlayer) && (held == null || !(held.getItem() instanceof ItemBow));
		}

		@Override
		public boolean shouldExecute() {
			return canAttack() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return canAttack() && super.continueExecuting();
		}
	}
}
