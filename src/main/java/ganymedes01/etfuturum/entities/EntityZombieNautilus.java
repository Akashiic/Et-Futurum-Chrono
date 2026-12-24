package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.blocks.BlockSeagrass;
import ganymedes01.etfuturum.items.ItemTrident;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Drowned with tridents ride on them, there are no others. Without its rider it can be tamed like the living ones, but not bred.
 */
public class EntityZombieNautilus extends EntityAbstractNautilus {

	private static final int VARIANT = 18;

	public EntityZombieNautilus(World world) {
		super(world);
		tasks.addTask(5, new FollowTargetOfRiderTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.1D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, (byte) 0);
	}

	public Variant getVariant() {
		return dataWatcher.getWatchableObjectByte(VARIANT) == 0 ? Variant.TEMPERATE : Variant.WARM;
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Variant", getVariant().ordinal());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setVariant(nbt.getInteger("Variant") == 0 ? Variant.TEMPERATE : Variant.WARM);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		boolean isWarm = BlockSeagrass.isWarmOcean(worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)));
		setVariant(isWarm ? Variant.WARM : Variant.TEMPERATE);
		return super.onSpawnWithEgg(data);
	}

	@Override
	protected String getSoundName() {
		return "zombie_nautilus";
	}

	@Override
	protected double getTemptSpeed() {
		return 0.9D;
	}

	@Override
	protected double getChargeSpeed() {
		return 0.5D;
	}

	@Override
	public EnumCreatureAttribute getCreatureAttribute() {
		return EnumCreatureAttribute.UNDEAD;
	}

	@Override
	public void onLivingUpdate() {
		if (!worldObj.isRemote && worldObj.isDaytime() && getArmor() == null) {
			burnInSun();
		}
		super.onLivingUpdate();
	}

	private void burnInSun() {
		float brightness = getBrightness(1);
		if (brightness > 0.5F && rand.nextFloat() * 30 < (brightness - 0.4F) * 2 && !isWet()
				&& worldObj.canBlockSeeTheSky(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ))) {
			setFire(8);
		}
	}

	/* There are no baby zombie nautiluses */

	@Override
	protected boolean canBreed() {
		return false;
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return null;
	}

	@Override
	public void setGrowingAge(int age) {
		super.setGrowingAge(Math.max(age, 0));
	}

	@Override
	public boolean allowLeashing() {
		return !(riddenByEntity instanceof EntityLiving) && super.allowLeashing();
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = hitByPlayer ? rand.nextInt(4) + rand.nextInt(looting + 1) : 0;
		if (count > 0) {
			dropItem(Items.rotten_flesh, count);
		}
	}

	public enum Variant {
		TEMPERATE,
		WARM
	}

	/**
	 * Riders can't move on their own, so it brings them near enough to who they want to attack.
	 */
	private class FollowTargetOfRiderTask extends EntityAIBase {

		private static final double STOP_DISTANCE = 8;
		private static final int PATH_INTERVAL = 5;

		private FollowTargetOfRiderTask() {
			setMutexBits(3);
		}

		private EntityLivingBase getTarget() {
			EntityLivingBase target = riddenByEntity instanceof EntityLiving rider ? rider.getAttackTarget() : null;
			return target != null && target.isEntityAlive() ? target : null;
		}

		@Override
		public boolean shouldExecute() {
			return getTarget() != null;
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getTarget();
			if (target == null) {
				return;
			}
			EntityLiving rider = (EntityLiving) riddenByEntity;
			getLookHelper().setLookPositionWithEntity(target, 30, getVerticalFaceSpeed());
			boolean canThrow = rider.getHeldItem() != null && rider.getHeldItem().getItem() instanceof ItemTrident;
			if (canThrow && rider.getDistanceSqToEntity(target) < STOP_DISTANCE * STOP_DISTANCE && rider.getEntitySenses().canSee(target)) {
				getNavigator().clearPathEntity();
				// Mobs that swim float up slowly while they rest
				motionY *= 0.5D;
			} else if (ticksExisted % PATH_INTERVAL == 0 || getNavigator().noPath()) {
				getNavigator().tryMoveToEntityLiving(target, 1);
			}
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}
	}
}
