package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ai.EntityAICustomNearestAttackableTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Comes and goes with a wandering trader and defends it, unless a player takes it.
 */
public class EntityTraderLlama extends EntityLlama {

	private static final int DESPAWN_DELAY = 47999;
	private static final int TARGET_CHANCE = 10;

	private int despawnDelay = DESPAWN_DELAY;

	public EntityTraderLlama(World world) {
		super(world);
		tasks.addTask(1, new EntityAIPanic(this, 2));
		targetTasks.addTask(1, new DefendTraderTask());
		targetTasks.addTask(2, new EntityAICustomNearestAttackableTarget(this, EntityZombie.class, TARGET_CHANCE, true, false, zombie -> !(zombie instanceof EntityPigZombie)));
		if (ConfigEntities.hasRaiders) {
			targetTasks.addTask(2, new EntityAICustomNearestAttackableTarget(this, EntityIllager.class, TARGET_CHANCE, true, false, illager -> true));
		}
	}

	@Override
	public boolean isTraderLlama() {
		return true;
	}

	@Override
	protected EntityLlama createKid() {
		EntityTraderLlama kid = new EntityTraderLlama(worldObj);
		kid.func_110163_bv/*enablePersistence*/();
		return kid;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("DespawnDelay", despawnDelay);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		despawnDelay = nbt.hasKey("DespawnDelay") ? nbt.getInteger("DespawnDelay") : DESPAWN_DELAY;
	}

	private EntityWanderingTrader getTrader() {
		return getLeashed() && getLeashedToEntity() instanceof EntityWanderingTrader trader ? trader : null;
	}

	@Override
	protected boolean canBeMountedBy(EntityPlayer player) {
		return getTrader() == null && super.canBeMountedBy(player);
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote || isTamed() || isNoDespawnRequired() || riddenByEntity instanceof EntityPlayer) {
			return;
		}
		EntityWanderingTrader trader = getTrader();
		if (trader == null ? getLeashed() : trader.getDespawnDelay() <= 0) {
			return;
		}
		despawnDelay = (trader != null ? trader.getDespawnDelay() : despawnDelay) - 1;
		if (despawnDelay <= 0) {
			clearLeashed(true, false);
			setDead();
		}
	}

	private class DefendTraderTask extends EntityAITarget {

		private EntityLivingBase attacker;
		private Entity defended;
		private int timestamp;

		private DefendTraderTask() {
			super(EntityTraderLlama.this, false);
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			EntityWanderingTrader trader = getTrader();
			if (trader == null) {
				return false;
			}
			attacker = trader.getAITarget();
			return (trader != defended || trader.func_142015_aE/*getRevengeTimer*/() != timestamp) && isSuitableTarget(attacker, false);
		}

		@Override
		public void startExecuting() {
			setAttackTarget(attacker);
			defended = getTrader();
			if (defended != null) {
				timestamp = ((EntityWanderingTrader) defended).func_142015_aE/*getRevengeTimer*/();
			}
			super.startExecuting();
		}
	}
}
