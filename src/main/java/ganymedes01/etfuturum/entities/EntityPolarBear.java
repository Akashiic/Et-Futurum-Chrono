package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.EntityAICustomNearestAttackableTarget;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.List;
import java.util.UUID;

public class EntityPolarBear extends EntityAnimal {

	private static final int STANDING = 16;
	private static final float SIZE = 1.4F;
	private static final int STAND_TICKS = 6;
	private static final int WARNING_INTERVAL = 40;
	private static final int MIN_ANGER_TICKS = 400;
	private static final int MAX_ANGER_TICKS = 780;
	private static final float SWIM_ACCELERATION = 0.02F;
	private static final double WATER_DRAG = 0.98D;
	private static final float SALMON_CHANCE = 0.25F;

	private final SlowMotion slowMotion = new SlowMotion();
	private int warningTicks;
	private EntityLivingBase angerTarget;
	private UUID angryAt;
	private int angerTicks;
	private float standing;
	private float prevStanding;

	public EntityPolarBear(World world) {
		super(world);
		setSize(SIZE, SIZE);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new AttackTask());
		tasks.addTask(1, new PanicTask());
		tasks.addTask(4, new EntityAIFollowParent(this, 1.25D));
		tasks.addTask(5, new EntityAIWander(this, 1));
		tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(7, new EntityAILookIdle(this));
		targetTasks.addTask(1, new HurtByTargetTask());
		targetTasks.addTask(2, new ProtectCubsTask());
		targetTasks.addTask(3, new EntityAICustomNearestAttackableTarget(this, EntityPlayer.class, 10, true, false, this::isAngryAt));
		targetTasks.addTask(4, new EntityAICustomNearestAttackableTarget(this, EntityFox.class, 10, true, true, fox -> !isChild()));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(STANDING, (byte) 0);
	}

	public boolean isStanding() {
		return dataWatcher.getWatchableObjectByte(STANDING) != 0;
	}

	public void setStanding(boolean standing) {
		dataWatcher.updateObject(STANDING, (byte) (standing ? 1 : 0));
	}

	/**
	 * @return How far the bear has stood up, from 0 to 1
	 */
	public float getStandingAmount(float partialTicks) {
		return (prevStanding + (standing - prevStanding) * partialTicks) / STAND_TICKS;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (angryAt != null) {
			nbt.setInteger("AngerTime", angerTicks);
			nbt.setString("AngryAt", angryAt.toString());
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		calmDown();
		String uuid = nbt.getString("AngryAt");
		if (!uuid.isEmpty()) {
			try {
				angryAt = UUID.fromString(uuid);
				angerTicks = nbt.getInteger("AngerTime");
			} catch (IllegalArgumentException e) {
				calmDown();
			}
		}
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		return AgeableGroupData.join(this, super.onSpawnWithEgg(data), 1);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		Block ground = worldObj.getBlock(x, y - 1, z);
		return (ground == Blocks.grass || ground == Blocks.snow || ground == Blocks.ice || ground == Blocks.packed_ice) && worldObj.getFullBlockLightValue(x, y, z) > 8
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return worldObj.getBlock(x, y - 1, z) == Blocks.grass ? 10 : worldObj.getLightBrightness(x, y, z) - 0.5F;
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public boolean canAttackClass(Class<? extends Entity> entityClass) {
		return super.canAttackClass(entityClass) && (worldObj.difficultySetting != EnumDifficulty.PEACEFUL || !EntityPlayer.class.isAssignableFrom(entityClass));
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			prevStanding = standing;
			standing = MathHelper.clamp_float(standing + (isStanding() ? 1 : -1), 0, STAND_TICKS);
			if (standing != prevStanding) {
				setSize(SIZE, SIZE * (1 + standing / STAND_TICKS));
				setScaleForAge(isChild());
			}
		} else if (warningTicks > 0) {
			warningTicks--;
		}
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		slowMotion.restore(this);
		updateAnger();
	}

	/* Anger */

	private boolean isAngryAt(Entity entity) {
		return angerTicks > 0 && entity.getUniqueID().equals(angryAt);
	}

	private void calmDown() {
		angerTarget = null;
		angryAt = null;
		angerTicks = 0;
	}

	/**
	 * Bears stay angry for some time after they have lost sight of who hurt them.
	 */
	private void updateAnger() {
		if (angerTarget != null && (!angerTarget.isEntityAlive() || angerTarget instanceof EntityPlayer player && player.capabilities.disableDamage)) {
			calmDown();
		}
		EntityLivingBase target = getAttackTarget();
		if (target != null && target.isEntityAlive()) {
			angerTarget = target;
			angryAt = target.getUniqueID();
			angerTicks = MathHelper.getRandomIntegerInRange(rand, MIN_ANGER_TICKS, MAX_ANGER_TICKS);
		} else if (angerTicks > 0 && --angerTicks == 0) {
			calmDown();
		}
	}

	private void warn() {
		if (warningTicks <= 0) {
			playSound(getSound("warning"), getSoundVolume(), getSoundPitch());
			warningTicks = WARNING_INTERVAL;
		}
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		return EntityAIMeleeAttack.hit(this, target);
	}

	/* Movement */

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			double lastY = posY;
			moveFlying(strafe, forward, SWIM_ACCELERATION);
			moveEntity(motionX, motionY, motionZ);
			motionX *= WATER_DRAG;
			motionY = motionY * 0.8D - 0.02D;
			motionZ *= WATER_DRAG;
			if (isCollidedHorizontally && isOffsetPositionInLiquid(motionX, motionY + 0.6D - posY + lastY, motionZ)) {
				motionY = 0.3D;
			}
			AquaticMovement.updateLimbs(this, 4);
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	/* Breeding */

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntityPolarBear(worldObj);
	}

	/* Drops and sounds */

	@Override
	protected Item getDropItem() {
		return Items.fish;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int count = rand.nextInt(3) + rand.nextInt(looting + 1);
		if (count > 0) {
			entityDropItem(new ItemStack(isBurning() ? Items.cooked_fished : Items.fish, count, rand.nextFloat() < SALMON_CHANCE ? 1 : 0), 0);
		}
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.polar_bear." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound(isChild() ? "ambient_baby" : "ambient");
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
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	/**
	 * Stands up to warn the target shortly before it attacks.
	 */
	private class AttackTask extends EntityAIMeleeAttack {

		private static final int STAND_DELAY = 10;
		private static final float WARNING_DISTANCE = 3;

		private AttackTask() {
			super(EntityPolarBear.this, 1.25D);
		}

		@Override
		protected void attackIfPossible(EntityLivingBase target) {
			double distance = WARNING_DISTANCE + target.width;
			if (canAttack(target)) {
				super.attackIfPossible(target);
				setStanding(false);
			} else if (getDistanceSqToEntity(target) < distance * distance) {
				if (getAttackDelay() == 0) {
					setStanding(false);
					resetAttackDelay();
				}
				if (getAttackDelay() <= STAND_DELAY) {
					setStanding(true);
					warn();
				}
			} else {
				resetAttackDelay();
				setStanding(false);
			}
		}

		@Override
		public void resetTask() {
			setStanding(false);
			super.resetTask();
		}
	}

	/**
	 * Adults defend themselves, so only cubs run from an attacker.
	 */
	private class PanicTask extends EntityAIPanic {

		private PanicTask() {
			super(EntityPolarBear.this, 2);
		}

		@Override
		public boolean shouldExecute() {
			return (isChild() || isBurning()) && super.shouldExecute();
		}
	}

	/**
	 * Cubs don't attack themselves, but call the adults.
	 */
	private class HurtByTargetTask extends EntityAIHurtByTarget {

		private HurtByTargetTask() {
			super(EntityPolarBear.this, false);
		}

		@Override
		@SuppressWarnings("unchecked")
		public void startExecuting() {
			EntityLivingBase attacker = getAITarget();
			super.startExecuting();
			if (!isChild()) {
				return;
			}
			double range = getTargetDistance();
			for (EntityPolarBear bear : (List<EntityPolarBear>) worldObj.getEntitiesWithinAABB(EntityPolarBear.class, boundingBox.expand(range, 10, range))) {
				if (!bear.isChild() && bear.getAttackTarget() == null && attacker != bear) {
					bear.setAttackTarget(attacker);
				}
			}
			resetTask();
		}
	}

	private class ProtectCubsTask extends EntityAINearestAttackableTarget {

		private ProtectCubsTask() {
			super(EntityPolarBear.this, EntityPlayer.class, 20, true, true);
		}

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (isChild() || !super.shouldExecute()) {
				return false;
			}
			for (EntityPolarBear bear : (List<EntityPolarBear>) worldObj.getEntitiesWithinAABB(EntityPolarBear.class, boundingBox.expand(8, 4, 8))) {
				if (bear.isChild()) {
					return true;
				}
			}
			return false;
		}

		@Override
		protected double getTargetDistance() {
			return super.getTargetDistance() * 0.5D;
		}
	}
}
