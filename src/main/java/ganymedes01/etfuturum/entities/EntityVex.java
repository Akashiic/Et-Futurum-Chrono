package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Flies through blocks and charges at its target. The ones that evokers summon starve after a while.
 */
public class EntityVex extends EntityMob {

	private static final int CHARGING = 16;

	/** Tasks are only started every third tick. */
	private static final int MOVE_CHANCE = 3;
	private static final int TARGET_CHANCE = 4;
	private static final int STARVE_INTERVAL = 20;
	private static final double ACCELERATION = 0.05D;
	private static final double IDLE_SPEED = 0.25D;
	private static final double CHARGE_SPEED = 1;
	private static final double MIN_CHARGE_DISTANCE = 4;
	private static final double AIM_DISTANCE = 9;
	private static final float AIR_DRAG = 0.91F;
	private static final float VERTICAL_AIR_DRAG = 0.98F;
	private static final float WATER_DRAG = 0.8F;
	private static final float LAVA_DRAG = 0.5F;

	private final VexMoveHelper flight;
	private final OwnerReference owner = new OwnerReference();
	/** The middle of the area it flies around in, or null if it goes wherever it wants. */
	private BlockPos home;
	/** -1 if it lives forever. */
	private int lifeTicks = -1;

	public EntityVex(World world) {
		super(world);
		experienceValue = 3;
		isImmuneToFire = true;
		noClip = true;
		setSize(0.4F, 0.8F);
		moveHelper = flight = new VexMoveHelper();
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(4, new ChargeTask());
		tasks.addTask(8, new FlyAroundTask());
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 3, 1));
		tasks.addTask(10, new EntityAIWatchClosest(this, EntityLiving.class, 8));
		targetTasks.addTask(1, new RevengeTask());
		targetTasks.addTask(2, new OwnerTargetTask());
		targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityPlayer.class, TARGET_CHANCE, true));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(4);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(CHARGING, (byte) 0);
	}

	public boolean isCharging() {
		return dataWatcher.getWatchableObjectByte(CHARGING) != 0;
	}

	private void setCharging(boolean charging) {
		dataWatcher.updateObject(CHARGING, (byte) (charging ? 1 : 0));
	}

	@Nullable
	public EntityLivingBase getSummoner() {
		return owner.get(worldObj);
	}

	/**
	 * It then attacks what the summoner attacks.
	 */
	public void setSummoner(@Nullable EntityLivingBase summoner) {
		owner.set(summoner);
	}

	public void setHome(@Nullable BlockPos home) {
		this.home = home;
	}

	/**
	 * @param ticks After this time it loses half a heart every second
	 */
	public void setLifeTicks(int ticks) {
		lifeTicks = ticks;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (home != null) {
			nbt.setInteger("BoundX", home.getX());
			nbt.setInteger("BoundY", home.getY());
			nbt.setInteger("BoundZ", home.getZ());
		}
		if (lifeTicks >= 0) {
			nbt.setInteger("LifeTicks", lifeTicks);
		}
		owner.writeToNBT(nbt);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		home = nbt.hasKey("BoundX") ? new BlockPos(nbt.getInteger("BoundX"), nbt.getInteger("BoundY"), nbt.getInteger("BoundZ")) : null;
		lifeTicks = nbt.hasKey("LifeTicks") ? nbt.getInteger("LifeTicks") : -1;
		owner.readFromNBT(nbt);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
		setEquipmentDropChance(0, 0);
		enchantEquipment();
		return super.onSpawnWithEgg(data);
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!worldObj.isRemote && lifeTicks >= 0 && --lifeTicks <= 0) {
			lifeTicks = STARVE_INTERVAL;
			attackEntityFrom(DamageSource.starve, 1);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return source != DamageSource.inWall && super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean isEntityInsideOpaqueBlock() {
		return false;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	public float getBrightness(float partialTicks) {
		return 1;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks) {
		return super.getBrightnessForRender(partialTicks) & 0xF00000 | 0xF0;
	}

	/**
	 * It has no gravity. The client only shows where the server has moved it.
	 */
	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (worldObj.isRemote) {
			return;
		}
		boolean inWater = isInWater();
		boolean inLava = !inWater && handleLavaMovement();
		moveEntity(motionX, motionY, motionZ);
		func_145775_I/*doBlockCollisions*/();
		float drag = inWater ? WATER_DRAG : inLava ? LAVA_DRAG : AIR_DRAG;
		motionX *= drag;
		motionY *= inWater || inLava ? drag : VERTICAL_AIR_DRAG;
		motionZ *= drag;
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.vex." + name;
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

	/* Movement */

	/**
	 * Accelerates in a straight line, no matter what is in the way.
	 */
	private class VexMoveHelper extends EntityMoveHelper {

		private double x, y, z, speed;
		private boolean moving;

		private VexMoveHelper() {
			super(EntityVex.this);
		}

		@Override
		public boolean isUpdating() {
			return moving;
		}

		@Override
		public void setMoveTo(double x, double y, double z, double speed) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.speed = speed;
			moving = true;
		}

		private void moveToEyesOf(EntityLivingBase target) {
			setMoveTo(target.posX, target.posY + target.getEyeHeight(), target.posZ, CHARGE_SPEED);
		}

		@Override
		public void onUpdateMoveHelper() {
			if (!moving) {
				return;
			}
			double distanceX = x - EntityVex.this.posX;
			double distanceY = y - EntityVex.this.posY;
			double distanceZ = z - EntityVex.this.posZ;
			double distance = Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
			if (distance < boundingBox.getAverageEdgeLength()) {
				moving = false;
				motionX *= 0.5D;
				motionY *= 0.5D;
				motionZ *= 0.5D;
				return;
			}
			double acceleration = speed * ACCELERATION / distance;
			motionX += distanceX * acceleration;
			motionY += distanceY * acceleration;
			motionZ += distanceZ * acceleration;
			EntityLivingBase target = getAttackTarget();
			double lookX = target == null ? motionX : target.posX - EntityVex.this.posX;
			double lookZ = target == null ? motionZ : target.posZ - EntityVex.this.posZ;
			renderYawOffset = rotationYaw = (float) -Math.toDegrees(Math.atan2(lookX, lookZ));
		}
	}

	/* Tasks */

	private class ChargeTask extends EntityAIBase {

		private ChargeTask() {
			setMutexBits(1);
		}

		private boolean hasTarget() {
			return getAttackTarget() != null && getAttackTarget().isEntityAlive();
		}

		@Override
		public boolean shouldExecute() {
			return hasTarget() && !flight.isUpdating() && rand.nextInt(MOVE_CHANCE) == 0 && getDistanceSqToEntity(getAttackTarget()) > MIN_CHARGE_DISTANCE;
		}

		@Override
		public boolean continueExecuting() {
			return flight.isUpdating() && isCharging() && hasTarget();
		}

		@Override
		public void startExecuting() {
			flight.moveToEyesOf(getAttackTarget());
			setCharging(true);
			playSound(getSound("charge"), 1, 1);
		}

		@Override
		public void resetTask() {
			setCharging(false);
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			if (target == null || !isCharging()) {
				return;
			}
			if (boundingBox.intersectsWith(target.boundingBox)) {
				attackEntityAsMob(target);
				setCharging(false);
			} else if (getDistanceSqToEntity(target) < AIM_DISTANCE) {
				flight.moveToEyesOf(target);
			}
		}
	}

	private class FlyAroundTask extends EntityAIBase {

		private static final int ATTEMPTS = 3;

		private FlyAroundTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return !flight.isUpdating() && rand.nextInt(MOVE_CHANCE) == 0;
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			BlockPos middle = home == null ? new BlockPos(EntityVex.this) : home;
			for (int i = 0; i < ATTEMPTS; i++) {
				int x = middle.getX() + rand.nextInt(15) - 7;
				int y = middle.getY() + rand.nextInt(11) - 5;
				int z = middle.getZ() + rand.nextInt(15) - 7;
				if (worldObj.blockExists(x, y, z) && worldObj.isAirBlock(x, y, z)) {
					flight.setMoveTo(x + 0.5D, y + 0.5D, z + 0.5D, IDLE_SPEED);
					if (getAttackTarget() == null) {
						getLookHelper().setLookPosition(x + 0.5D, y + 0.5D, z + 0.5D, 180, 20);
					}
					return;
				}
			}
		}
	}

	/**
	 * Fights back together with other vexes, but not against raiders.
	 */
	private class RevengeTask extends EntityAIHurtByTarget {

		private RevengeTask() {
			super(EntityVex.this, true);
		}

		@Override
		public boolean shouldExecute() {
			return !(getAITarget() instanceof EntityWitch || getAITarget() instanceof EntityRaider) && super.shouldExecute();
		}
	}

	private class OwnerTargetTask extends EntityAITarget {

		private EntityLivingBase target;

		private OwnerTargetTask() {
			super(EntityVex.this, false);
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			target = getSummoner() instanceof EntityLiving summoner ? summoner.getAttackTarget() : null;
			return isSuitableTarget(target, false);
		}

		@Override
		public void startExecuting() {
			setAttackTarget(target);
			super.startExecuting();
		}
	}
}
