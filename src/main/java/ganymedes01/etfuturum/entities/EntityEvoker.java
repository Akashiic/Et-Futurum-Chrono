package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAICustomAvoidEntity;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.List;

/**
 * Lets fangs come out of the ground, summons vexes, and turns blue sheep red.
 */
public class EntityEvoker extends EntitySpellcasterIllager {

	private EntitySheep wololoTarget;

	public EntityEvoker(World world) {
		super(world);
		experienceValue = 10;
		tasks.addTask(2, new EntityAICustomAvoidEntity(this, EntityPlayer.class, 8, 0.6D, 1, player -> !((EntityPlayer) player).capabilities.disableDamage));
		tasks.addTask(4, new SummonTask());
		tasks.addTask(5, new FangsTask());
		tasks.addTask(6, new WololoTask());
		addIdleTasks(3, 8);
		addTarget(2, EntityPlayer.class, LONG_MEMORY);
		addVillagerTargets(3, false);
		addTarget(3, EntityIronGolem.class, false);
	}

	@Override
	protected void avoidCreakings() {
		tasks.addTask(3, new EntityAIAvoidEntity(this, EntityCreaking.class, 8, 0.6D, 1));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(12);
	}

	/**
	 * Vexes are on the side of who has summoned them.
	 */
	@Override
	public boolean isOnSameTeam(EntityLivingBase other) {
		if (super.isOnSameTeam(other)) {
			return true;
		}
		EntityLivingBase summoner = other instanceof EntityVex vex ? vex.getSummoner() : null;
		return summoner != null && (summoner == this || super.isOnSameTeam(summoner));
	}

	@Override
	protected Entity getSpellTarget() {
		return getAttackTarget() == null ? wololoTarget : getAttackTarget();
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (ModItems.TOTEM_OF_UNDYING.isEnabled()) {
			dropItem(ModItems.TOTEM_OF_UNDYING.get(), 1);
		}
		if (hitByPlayer) {
			dropEmeralds(looting);
		}
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.evoker." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSound("death");
	}

	@Override
	protected String getCastingSound() {
		return getSound("cast_spell");
	}

	/* Spells */

	private class SummonTask extends SpellTask {

		private static final int VEXES = 3;
		private static final int MAX_VEXES = 8;
		private static final double RANGE = 16;
		private static final int MIN_LIFE_SECONDS = 30;
		private static final int MORE_LIFE_SECONDS = 90;

		private SummonTask() {
			super(Spell.SUMMON_VEX, getSound("prepare_summon"), 20, 100, 340);
		}

		@Override
		public boolean shouldExecute() {
			return super.shouldExecute() && rand.nextInt(MAX_VEXES) + 1 > worldObj.getEntitiesWithinAABB(EntityVex.class, boundingBox.expand(RANGE, RANGE, RANGE)).size();
		}

		@Override
		protected void cast() {
			Team team = getTeam();
			for (int i = 0; i < VEXES; i++) {
				BlockPos pos = new BlockPos(EntityEvoker.this).add(rand.nextInt(5) - 2, 1, rand.nextInt(5) - 2);
				EntityVex vex = new EntityVex(worldObj);
				vex.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0, 0);
				vex.onSpawnWithEgg(null);
				vex.setSummoner(EntityEvoker.this);
				vex.setHome(pos);
				vex.setLifeTicks(20 * (MIN_LIFE_SECONDS + rand.nextInt(MORE_LIFE_SECONDS)));
				if (team != null) {
					worldObj.getScoreboard().func_151392_a/*addPlayerToTeam*/(vex.getUniqueID().toString(), team.getRegisteredName());
				}
				worldObj.spawnEntityInWorld(vex);
				VibrationManager.emit(worldObj, VibrationEvent.ENTITY_PLACE, pos.getX(), pos.getY(), pos.getZ(), EntityEvoker.this, null);
			}
		}
	}

	private class FangsTask extends SpellTask {

		private static final double CLOSE_DISTANCE = 9;
		private static final float TURN = (float) Math.PI * 2;

		private FangsTask() {
			super(Spell.FANGS, getSound("prepare_attack"), 20, 40, 100);
		}

		/**
		 * Makes two circles around itself if the target is close, or else a line towards it.
		 */
		@Override
		protected void cast() {
			EntityLivingBase target = getAttackTarget();
			double minY = Math.min(target.posY, posY);
			double maxY = Math.max(target.posY, posY) + 1;
			float direction = (float) Math.atan2(target.posZ - posZ, target.posX - posX);
			if (getDistanceSqToEntity(target) < CLOSE_DISTANCE) {
				for (int i = 0; i < 5; i++) {
					spawnFangs(direction + i * TURN / 5, 1.5D, minY, maxY, 0);
				}
				for (int i = 0; i < 8; i++) {
					spawnFangs(direction + i * TURN / 8 + TURN / 5, 2.5D, minY, maxY, 3);
				}
			} else {
				for (int i = 0; i < 16; i++) {
					spawnFangs(direction, 1.25D * (i + 1), minY, maxY, i);
				}
			}
		}

		/**
		 * They stand on the highest block with a solid top that is not above or below both of them.
		 */
		private void spawnFangs(float angle, double distance, double minY, double maxY, int delay) {
			double x = posX + MathHelper.cos(angle) * distance;
			double z = posZ + MathHelper.sin(angle) * distance;
			int blockX = MathHelper.floor_double(x);
			int blockZ = MathHelper.floor_double(z);
			int lowest = MathHelper.floor_double(minY) - 1;
			for (int y = MathHelper.floor_double(maxY); y >= lowest; y--) {
				if (World.doesBlockHaveSolidTopSurface(worldObj, blockX, y - 1, blockZ)) {
					AxisAlignedBB box = worldObj.getBlock(blockX, y, blockZ).getCollisionBoundingBoxFromPool(worldObj, blockX, y, blockZ);
					worldObj.spawnEntityInWorld(new EntityEvokerFangs(worldObj, x, box == null ? y : box.maxY, z, (float) Math.toDegrees(angle), delay, EntityEvoker.this));
					VibrationManager.emit(worldObj, VibrationEvent.ENTITY_PLACE, x, y, z, EntityEvoker.this, null);
					return;
				}
			}
		}
	}

	private class WololoTask extends SpellTask {

		private static final int BLUE = 11;
		private static final int RED = 14;
		private static final double RANGE = 16;
		private static final double HEIGHT = 4;
		private static final int SEARCH_INTERVAL = 20;

		private int nextSearch;

		private WololoTask() {
			super(Spell.WOLOLO, getSound("prepare_wololo"), 40, 60, 140);
		}

		@Override
		protected boolean hasTarget() {
			return wololoTarget != null && wololoTarget.isEntityAlive();
		}

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (getAttackTarget() != null || !isReady() || ticksExisted < nextSearch) {
				return false;
			}
			nextSearch = ticksExisted + SEARCH_INTERVAL;
			if (!worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
				return false;
			}
			List<EntitySheep> sheep = worldObj.selectEntitiesWithinAABB(EntitySheep.class, boundingBox.expand(RANGE, HEIGHT, RANGE), entity -> {
				EntitySheep other = (EntitySheep) entity;
				return other.getFleeceColor() == BLUE && other.isEntityAlive() && getDistanceSqToEntity(other) < RANGE * RANGE && getEntitySenses().canSee(other);
			});
			if (sheep.isEmpty()) {
				return false;
			}
			wololoTarget = sheep.get(rand.nextInt(sheep.size()));
			return true;
		}

		@Override
		public void resetTask() {
			wololoTarget = null;
		}

		@Override
		protected void cast() {
			wololoTarget.setFleeceColor(RED);
		}
	}
}
