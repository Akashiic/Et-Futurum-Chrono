package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.handlers.GoldenDandelionHandler;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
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

public class EntityTadpole extends EntityWaterMob {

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
		tasks.addTask(0, new SwimTask(2, true));
		tasks.addTask(1, new EntityAITemptWith(this, 1.25D, EntityTadpole::isFood));
		tasks.addTask(2, new SwimTask(0.5D, false));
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
			if (!isInWater() && onGround && isCollidedVertically) {
				motionX += (rand.nextFloat() * 2 - 1) * 0.05F;
				motionY += 0.4D;
				motionZ += (rand.nextFloat() * 2 - 1) * 0.05F;
				onGround = false;
				isAirBorne = true;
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
				useItem(player, null);
				((WorldServer) worldObj).func_147487_a/*spawnParticle*/("happyVillager", posX, posY + height, posZ, 1, width, 0.2D, width, 0);
				setAge(age + (int) ((GROWN_UP_AGE - age) / TICKS_PER_SECOND * FEED_FACTOR) * TICKS_PER_SECOND);
			}
			return true;
		}
		if (stack.getItem() == Items.water_bucket && ModItems.TADPOLE_BUCKET.isEnabled()) {
			if (!worldObj.isRemote) {
				useItem(player, getBucket());
				playSound(Reference.MCAssetVer + ":item.bucket.fill_tadpole", 1, 1);
				setDead();
			}
			return true;
		}
		return super.interact(player);
	}

	private static void useItem(EntityPlayer player, ItemStack result) {
		ItemStack held = player.getHeldItem();
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, result);
		} else if (result != null && !player.inventory.addItemStackToInventory(result)) {
			player.dropPlayerItemWithRandomChoice(result, false);
		}
	}

	private ItemStack getBucket() {
		ItemStack bucket = ModItems.TADPOLE_BUCKET.newItemStack();
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setInteger("Age", age);
		nbt.setBoolean("AgeLocked", GoldenDandelionHandler.isLocked(this));
		nbt.setFloat("Health", getHealth());
		bucket.setTagCompound(nbt);
		if (hasCustomNameTag()) {
			bucket.setStackDisplayName(getCustomNameTag());
		}
		return bucket;
	}

	/**
	 * Lets the tadpole out of a bucket.
	 */
	public static void release(World world, double x, double y, double z, ItemStack bucket) {
		EntityTadpole tadpole = new EntityTadpole(world);
		tadpole.setLocationAndAngles(x, y, z, world.rand.nextFloat() * 360, 0);
		tadpole.rotationYawHead = tadpole.renderYawOffset = tadpole.rotationYaw;
		tadpole.func_110163_bv/*enablePersistence*/();
		if (bucket.hasTagCompound()) {
			NBTTagCompound nbt = bucket.getTagCompound();
			tadpole.age = nbt.getInteger("Age");
			GoldenDandelionHandler.setLocked(tadpole, nbt.getBoolean("AgeLocked"));
			if (nbt.hasKey("Health")) {
				tadpole.setHealth(nbt.getFloat("Health"));
			}
		}
		if (bucket.hasDisplayName()) {
			tadpole.setCustomNameTag(bucket.getDisplayName());
		}
		world.spawnEntityInWorld(tadpole);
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

	private class SwimTask extends EntityAIBase {

		private final double speed;
		private final boolean panic;
		private Vec3 target;

		private SwimTask(double speed, boolean panic) {
			this.speed = speed;
			this.panic = panic;
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (!isInWater() || panic && getAITarget() == null) {
				return false;
			}
			target = AquaticMovement.findTarget(EntityTadpole.this, panic ? 5 : 10, panic ? 4 : 7, null, 0, position -> AquaticMovement.isWater(worldObj, position));
			return target != null;
		}

		@Override
		public void startExecuting() {
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, speed);
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}
	}
}
