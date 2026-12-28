package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.sound.GuardianAttackSound;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAITargetAround;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

/**
 * Shoots with a beam that needs some time to do damage, and hurts who hits it while its spikes are out. It only lives in ocean monuments,
 * where MonumentGuardianSpawner spawns it.
 */
public class EntityGuardian extends EntityMob {

	private static final int MOVING = 16;
	private static final int BEAM_TARGET = 17;
	/** Not 0, that can be the id of an entity. */
	private static final int NO_TARGET = -1;

	private static final double MIN_BEAM_DISTANCE_SQ = 9;
	private static final int BEAM_DELAY = 10;
	private static final float THORNS_DAMAGE = 2;
	private static final float SWIM_ACCELERATION = 0.1F;
	private static final double WATER_DRAG = 0.9D;
	private static final double WATER_GRAVITY = 0.005D;
	private static final float RADIANS = (float) Math.PI / 180F;
	private static final int OPEN_WATER_CHANCE = 20;

	private final SlowMotion slowMotion = new SlowMotion();
	private final SwimTask swimTask;

	private EntityLivingBase clientBeamTarget;
	private int lastBeamTarget = NO_TARGET;
	private int beamTicks;
	private float tail = rand.nextFloat();
	private float prevTail = tail;
	private float tailSpeed;
	private float spikes;
	private float prevSpikes;

	public EntityGuardian(World world) {
		super(world);
		setSize(0.85F, 0.85F);
		experienceValue = 10;
		moveHelper = new GuardianMoveHelper();
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.SWIM);
		EntityAIBase goHome = new EntityAIMoveTowardsRestriction(this, 1);
		goHome.setMutexBits(3);
		swimTask = new SwimTask();
		tasks.addTask(4, new BeamTask());
		tasks.addTask(5, goHome);
		tasks.addTask(7, swimTask);
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityGuardian.class, 12, 0.01F));
		tasks.addTask(9, new EntityAILookIdle(this));
		targetTasks.addTask(1, new EntityAITargetAround(this, EntityLivingBase.class, 3, true, this::isPrey));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5D);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(MOVING, (byte) 0);
		dataWatcher.addObject(BEAM_TARGET, NO_TARGET);
	}

	private boolean isPrey(Entity entity) {
		return (entity instanceof EntityPlayer || entity instanceof EntitySquid || entity instanceof EntityGlowSquid || entity instanceof EntityAxolotl axolotl && !axolotl.isPlayingDead())
				&& entity.getDistanceSqToEntity(this) > MIN_BEAM_DISTANCE_SQ;
	}

	protected boolean isElder() {
		return false;
	}

	/**
	 * @return How long the beam is on somebody before it does damage
	 */
	public int getBeamDuration() {
		return 80;
	}

	/**
	 * @return How often it goes to another place, it is one in this many ticks
	 */
	protected int getSwimInterval() {
		return 80;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (hasHome()) {
			ChunkCoordinates home = getHomePosition();
			nbt.setIntArray("HomePos", new int[]{home.posX, home.posY, home.posZ, (int) func_110174_bM/*getMaximumHomeDistance*/()});
		}
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		int[] home = nbt.getIntArray("HomePos");
		if (home.length == 4) {
			setHomeArea(home[0], home[1], home[2], home[3]);
		}
	}

	/**
	 * @return If it swims, then its spikes are not out
	 */
	public boolean isMoving() {
		return dataWatcher.getWatchableObjectByte(MOVING) != 0;
	}

	private void setMoving(boolean isMoving) {
		dataWatcher.updateObject(MOVING, (byte) (isMoving ? 1 : 0));
	}

	public boolean hasBeam() {
		return dataWatcher.getWatchableObjectInt(BEAM_TARGET) != NO_TARGET;
	}

	/**
	 * @return Who the beam is on, or null
	 */
	public EntityLivingBase getBeamTarget() {
		if (!hasBeam()) {
			return null;
		}
		if (!worldObj.isRemote) {
			return getAttackTarget();
		}
		if (clientBeamTarget == null && worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(BEAM_TARGET)) instanceof EntityLivingBase target) {
			clientBeamTarget = target;
		}
		return clientBeamTarget;
	}

	/* Only for the client */

	public float getTail(float partialTicks) {
		return prevTail + (tail - prevTail) * partialTicks;
	}

	/**
	 * @return How far its spikes are out, from 0 to 1
	 */
	public float getSpikes(float partialTicks) {
		return prevSpikes + (spikes - prevSpikes) * partialTicks;
	}

	public float getBeamTicks(float partialTicks) {
		return beamTicks + partialTicks;
	}

	public float getBeamProgress(float partialTicks) {
		return getBeamTicks(partialTicks) / getBeamDuration();
	}

	/* Behavior */

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return height * 0.5F;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean handleWaterMovement() {
		boolean wasInWater = inWater;
		inWater = AquaticMovement.isTouchingWater(this);
		if (inWater) {
			if (!wasInWater && ticksExisted > 1) {
				AquaticMovement.splash(this, getSplashSound());
			}
			fallDistance = 0;
			extinguish();
		}
		return inWater;
	}

	@Override
	public boolean isPushedByWater() {
		return false;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	public int getVerticalFaceSpeed() {
		return 180;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.water ? 10.5F - worldObj.getLightBrightness(x, y, z) : super.getBlockPathWeight(x, y, z);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && (rand.nextInt(OPEN_WATER_CHANCE) == 0 || !isBelowOpenWater(x, y, z))
				&& worldObj.getBlock(x, y - 1, z).getMaterial() == Material.water && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty();
	}

	private boolean isBelowOpenWater(int x, int y, int z) {
		while (worldObj.getBlock(x, y, z).getMaterial() == Material.water) {
			y++;
		}
		return worldObj.canBlockSeeTheSky(x, y, z);
	}

	@Override
	public void onLivingUpdate() {
		if (isEntityAlive()) {
			if (worldObj.isRemote) {
				animate();
				updateBeam();
			} else if (!isInWater() && onGround) {
				flop();
			}
			if (hasBeam()) {
				rotationYaw = rotationYawHead;
			}
		}
		super.onLivingUpdate();
	}

	private void flop() {
		motionX += (rand.nextFloat() * 2 - 1) * 0.4F;
		motionY += 0.5D;
		motionZ += (rand.nextFloat() * 2 - 1) * 0.4F;
		rotationYaw = rand.nextFloat() * 360;
		onGround = false;
		isAirBorne = true;
		playSound(getSound("flop"), 1, 1);
	}

	private void animate() {
		prevTail = tail;
		prevSpikes = spikes;
		if (!isInWater()) {
			tailSpeed = 2;
			spikes = rand.nextFloat();
		} else if (isMoving()) {
			tailSpeed = tailSpeed < 0.5F ? 4 : tailSpeed + (0.5F - tailSpeed) * 0.1F;
			spikes -= spikes * 0.25F;
			Vec3 look = getLook(1);
			for (int i = 0; i < 2; i++) {
				worldObj.spawnParticle("bubble", posX + (rand.nextDouble() - 0.5D) * width - look.xCoord * 1.5D, posY + rand.nextDouble() * height - look.yCoord * 1.5D,
						posZ + (rand.nextDouble() - 0.5D) * width - look.zCoord * 1.5D, 0, 0, 0);
			}
		} else {
			tailSpeed += (0.125F - tailSpeed) * 0.2F;
			spikes += (1 - spikes) * 0.06F;
		}
		tail += tailSpeed;
	}

	private void updateBeam() {
		int id = dataWatcher.getWatchableObjectInt(BEAM_TARGET);
		if (id != lastBeamTarget) {
			lastBeamTarget = id;
			clientBeamTarget = null;
			beamTicks = 0;
			if (id != NO_TARGET) {
				playBeamSound();
			}
		}
		EntityLivingBase target = getBeamTarget();
		// The beam can be in sight when the guardian is not
		ignoreFrustumCheck = target != null;
		if (id != NO_TARGET && beamTicks < getBeamDuration()) {
			beamTicks++;
		}
		if (target == null) {
			return;
		}
		double x = target.posX - posX;
		double y = target.boundingBox.minY + target.height / 2 - posY - getEyeHeight();
		double z = target.posZ - posZ;
		getLookHelper().setLookPosition(target.posX, posY + getEyeHeight() + y, target.posZ, 90, 90);
		getLookHelper().onUpdateLook();
		double length = Math.sqrt(x * x + y * y + z * z);
		double progress = getBeamProgress(0);
		double distance = rand.nextDouble();
		while (distance < length) {
			distance += 1.8D - progress + rand.nextDouble() * (1.7D - progress);
			worldObj.spawnParticle("bubble", posX + x / length * distance, posY + getEyeHeight() + y / length * distance, posZ + z / length * distance, 0, 0, 0);
		}
	}

	@SideOnly(Side.CLIENT)
	private void playBeamSound() {
		Minecraft.getMinecraft().getSoundHandler().playSound(new GuardianAttackSound(this));
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			moveFlying(strafe, forward, SWIM_ACCELERATION);
			moveEntity(motionX, motionY, motionZ);
			motionX *= WATER_DRAG;
			motionY *= WATER_DRAG;
			motionZ *= WATER_DRAG;
			if (!isMoving() && (worldObj.isRemote ? !hasBeam() : getAttackTarget() == null)) {
				motionY -= WATER_GRAVITY;
			}
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float damage) {
		if (!worldObj.isRemote) {
			if (!isMoving() && !source.isMagicDamage() && !source.isExplosion() && source.getSourceOfDamage() instanceof EntityLivingBase attacker) {
				attacker.attackEntityFrom(DamageSource.causeThornsDamage(this), THORNS_DAMAGE);
			}
			swimTask.trigger();
		}
		return super.attackEntityFrom(source, damage);
	}

	/* Drops */

	protected int getFishWeight() {
		return 2;
	}

	private ItemStack getFish(int meta) {
		// There is only cooked cod and salmon
		return new ItemStack(isBurning() && meta < 2 ? Items.cooked_fished : Items.fish, 1, meta);
	}

	private void drop(Item item, int count) {
		if (item != null && count > 0) {
			dropItem(item, count);
		}
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (ModItems.PRISMARINE_SHARD.isEnabled()) {
			drop(ModItems.PRISMARINE_SHARD.get(), rand.nextInt(3) + rand.nextInt(looting + 1));
		}
		int count = 1 + rand.nextInt(looting + 1);
		int choice = rand.nextInt(getFishWeight() + 3);
		if (choice < getFishWeight()) {
			ItemStack fish = getFish(0);
			fish.stackSize = count;
			entityDropItem(fish, 0);
		} else if (choice < getFishWeight() + 2 && ModItems.PRISMARINE_CRYSTALS.isEnabled()) {
			drop(ModItems.PRISMARINE_CRYSTALS.get(), count);
		}
		if (hitByPlayer && rand.nextFloat() < 0.025F + looting * 0.01F) {
			entityDropItem(getFish(getRandomFish()), 0);
		}
	}

	/**
	 * The same chances as for fishing.
	 */
	private int getRandomFish() {
		int choice = rand.nextInt(100);
		return choice < 60 ? 0 : choice < 85 ? 1 : choice < 87 ? 2 : 3;
	}

	/**
	 * The drop in dropFewItems already has the chances of newer versions.
	 */
	@Override
	protected void dropRareDrop(int looting) {
	}

	/* Sounds */

	protected String getSoundName() {
		return "guardian";
	}

	protected final String getSound(String name) {
		return Reference.MCAssetVer + ":entity." + getSoundName() + "." + name;
	}

	private String getSoundForPlace(String name) {
		return getSound(isInWater() ? name : name + "_land");
	}

	@Override
	public int getTalkInterval() {
		return 160;
	}

	@Override
	protected String getLivingSound() {
		return getSoundForPlace("ambient");
	}

	@Override
	protected String getHurtSound() {
		return getSoundForPlace("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getSoundForPlace("death");
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	private class SwimTask extends EntityAISwim {

		private boolean triggered;

		private SwimTask() {
			super(EntityGuardian.this, 1);
			setMutexBits(3);
		}

		/**
		 * Makes it swim away as soon as it can.
		 */
		private void trigger() {
			triggered = true;
		}

		@Override
		public boolean shouldExecute() {
			// This is only asked in every third tick
			if (!triggered && rand.nextInt(Math.max(getSwimInterval() / 3, 1)) != 0) {
				return false;
			}
			if (super.shouldExecute()) {
				triggered = false;
				return true;
			}
			return false;
		}
	}

	private class BeamTask extends EntityAIBase {

		private int ticks;

		private BeamTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() != null && getAttackTarget().isEntityAlive();
		}

		@Override
		public boolean continueExecuting() {
			return shouldExecute() && (isElder() || getDistanceSqToEntity(getAttackTarget()) > MIN_BEAM_DISTANCE_SQ);
		}

		@Override
		public void startExecuting() {
			ticks = -BEAM_DELAY;
			getNavigator().clearPathEntity();
			getLookHelper().setLookPositionWithEntity(getAttackTarget(), 90, 90);
			isAirBorne = true;
		}

		@Override
		public void resetTask() {
			dataWatcher.updateObject(BEAM_TARGET, NO_TARGET);
			setAttackTarget(null);
			swimTask.trigger();
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			if (target == null) {
				return;
			}
			getNavigator().clearPathEntity();
			getLookHelper().setLookPositionWithEntity(target, 90, 90);
			if (!getEntitySenses().canSee(target)) {
				setAttackTarget(null);
				return;
			}
			ticks++;
			if (ticks == 0) {
				dataWatcher.updateObject(BEAM_TARGET, target.getEntityId());
			} else if (ticks >= getBeamDuration()) {
				hit(target);
				setAttackTarget(null);
			}
		}

		private void hit(EntityLivingBase target) {
			float damage = 1;
			if (worldObj.difficultySetting == EnumDifficulty.HARD) {
				damage += 2;
			}
			if (isElder()) {
				damage += 2;
			}
			target.attackEntityFrom(new EntityDamageSourceIndirect("indirectMagic", EntityGuardian.this, EntityGuardian.this).setDamageBypassesArmor().setMagicDamage(), damage);
			attackEntityAsMob(target);
		}
	}

	private class GuardianMoveHelper extends EntityMoveHelper {

		private Vec3 look;

		private GuardianMoveHelper() {
			super(EntityGuardian.this);
		}

		@Override
		public void onUpdateMoveHelper() {
			double x = posX - EntityGuardian.this.posX;
			double y = posY - boundingBox.minY;
			double z = posZ - EntityGuardian.this.posZ;
			double distance = Math.sqrt(x * x + y * y + z * z);
			if (getNavigator().noPath() || distance < 1.0E-5D) {
				setAIMoveSpeed(0);
				setMoving(false);
				look = null;
				return;
			}
			float yaw = (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
			rotationYaw += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYaw), -90, 90);
			renderYawOffset = rotationYaw;
			float targetSpeed = (float) (speed * getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
			float newSpeed = getAIMoveSpeed() + (targetSpeed - getAIMoveSpeed()) * 0.125F;
			setAIMoveSpeed(newSpeed);
			// It wobbles while it swims
			double push = Math.sin((ticksExisted + getEntityId()) * 0.5D) * 0.05D;
			double cos = Math.cos(rotationYaw * RADIANS);
			double sin = Math.sin(rotationYaw * RADIANS);
			double upPush = Math.sin((ticksExisted + getEntityId()) * 0.75D) * 0.05D;
			motionX += push * cos;
			motionY += upPush * (sin + cos) * 0.25D + newSpeed * y / distance * 0.1D;
			motionZ += push * sin;
			lookAhead(x / distance, y / distance / distance, z / distance);
			setMoving(true);
		}

		private void lookAhead(double x, double y, double z) {
			x = EntityGuardian.this.posX + x * 2;
			y += EntityGuardian.this.posY + getEyeHeight();
			z = EntityGuardian.this.posZ + z * 2;
			if (look == null) {
				look = Vec3.createVectorHelper(x, y, z);
			} else {
				look.xCoord += (x - look.xCoord) * 0.125D;
				look.yCoord += (y - look.yCoord) * 0.125D;
				look.zCoord += (z - look.zCoord) * 0.125D;
			}
			getLookHelper().setLookPosition(look.xCoord, look.yCoord, look.zCoord, 10, 40);
		}
	}
}
