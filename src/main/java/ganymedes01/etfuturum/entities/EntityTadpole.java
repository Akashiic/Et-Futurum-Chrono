package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.handlers.GoldenDandelionHandler;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAISwimAway;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.items.ItemMobBucket;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityTadpole extends EntityWaterMob implements IBucketable {

	private static final int GROWN_UP_AGE = 24000;
	private static final int TICKS_PER_SECOND = 20;
	private static final float FEED_FACTOR = 0.1F;
	private static final float SWIM_ACCELERATION = 0.01F;

	private final SwimmingMoveHelper swimming;
	private final SlowMotion slowMotion = new SlowMotion();
	private int age;

	public EntityTadpole(World world) {
		super(world);
		setSize(0.4F, 0.3F);
		moveHelper = swimming = new SwimmingMoveHelper(this, 85, 10, 0.02F, 0.1F);
		lookHelper = new LookAheadHelper();
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.SWIM);
		tasks.addTask(0, new EntityAISwim.Panic(this, 2));
		tasks.addTask(1, new EntityAITemptWith(this, 1.25D, EntityTadpole::isFood));
		tasks.addTask(2, new EntityAISwimAway(this, EntityPlayer.class, 8, 1.6D, 1.4D));
		tasks.addTask(3, new SwimTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
	}

	private static boolean isFood(ItemStack stack) {
		return stack.getItem() == Items.slime_ball;
	}

	/**
	 * @param age In ticks, a tadpole turns into a frog after one day
	 */
	public void setAge(int age) {
		this.age = age;
		if (age >= GROWN_UP_AGE && !worldObj.isRemote && isEntityAlive()) {
			growUp();
		}
	}

	private void growUp() {
		EntityFrog frog = new EntityFrog(worldObj);
		frog.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
		frog.rotationYawHead = frog.renderYawOffset = rotationYaw;
		frog.onSpawnWithEgg(null);
		frog.func_110163_bv/*enablePersistence*/();
		if (hasCustomNameTag()) {
			frog.setCustomNameTag(getCustomNameTag());
			frog.setAlwaysRenderNameTag(getAlwaysRenderNameTag());
		}
		setDead();
		worldObj.spawnEntityInWorld(frog);
		playSound(getSound("grow_up"), 0.15F, 1);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Age", age);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		age = nbt.getInteger("Age");
	}

	/**
	 * Tadpoles drop nothing and give no experience, like all babies.
	 */
	@Override
	public boolean isChild() {
		return true;
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public boolean handleWaterMovement() {
		inWater = AquaticMovement.isTouchingWater(this);
		if (inWater) {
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
	public void onLivingUpdate() {
		if (!worldObj.isRemote) {
			if (AquaticMovement.flop(this)) {
				playSound(getSound("flop"), getSoundVolume(), getSoundPitch());
			}
			if (!GoldenDandelionHandler.isLocked(this)) {
				setAge(age + 1);
			}
		}
		super.onLivingUpdate();
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (isInWater()) {
			AquaticMovement.swim(this, strafe, swimming.getVertical(), forward, SWIM_ACCELERATION);
			motionY -= 0.005D;
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		if (stack == null || !isEntityAlive()) {
			return super.interact(player);
		}
		if (isFood(stack) && !GoldenDandelionHandler.isLocked(this)) {
			if (!worldObj.isRemote) {
				if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
					player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
				}
				Utils.spawnHappyParticles(this, 1, 0.5D, 0);
				setAge(age + (int) ((GROWN_UP_AGE - age) / TICKS_PER_SECOND * FEED_FACTOR) * TICKS_PER_SECOND);
			}
			return true;
		}
		return ItemMobBucket.catchMob(player, this, ModItems.TADPOLE_BUCKET) || super.interact(player);
	}

	@Override
	public void writeToBucket(NBTTagCompound nbt) {
		nbt.setInteger("Age", age);
		nbt.setBoolean("AgeLocked", GoldenDandelionHandler.isLocked(this));
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
		age = nbt.getInteger("Age");
		GoldenDandelionHandler.setLocked(this, nbt.getBoolean("AgeLocked"));
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.tadpole." + name;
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
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	/**
	 * Keeps the pitch the tadpole swims with.
	 */
	/**
	 * Swims slowly all the time, and now and then faster to somewhere else, like fish do.
	 */
	private class SwimTask extends EntityAISwim {

		private static final int FAST_INTERVAL = 40;

		private boolean isFast;

		private SwimTask() {
			super(EntityTadpole.this, 0.5D);
			limit();
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			isFast = false;
		}

		@Override
		public void updateTask() {
			if (!isFast && rand.nextInt(FAST_INTERVAL) == 0) {
				Vec3 target = findTarget();
				isFast = target != null && getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
			}
		}
	}

	private class LookAheadHelper extends EntityLookHelper {

		private static final float PITCH_STEP = 5;

		private LookAheadHelper() {
			super(EntityTadpole.this);
		}

		@Override
		public void onUpdateLook() {
			rotationYawHead = renderYawOffset;
			if (getNavigator().noPath()) {
				rotationPitch -= MathHelper.clamp_float(rotationPitch, -PITCH_STEP, PITCH_STEP);
			}
		}
	}
}
