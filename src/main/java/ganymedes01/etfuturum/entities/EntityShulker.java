package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.configuration.configs.ConfigTweaks;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIRetaliate;
import ganymedes01.etfuturum.entities.ai.EntityAITargetPlayer;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.commons.lang3.ArrayUtils;

import java.util.List;

/**
 * Sits on the side of a block, always in the middle of its own one.
 */
public class EntityShulker extends EntityGolem implements IMob {

	private static final int ATTACHED_FACE = 12;
	private static final int PEEK = 13;
	private static final int COLOR = 14;

	private static final byte NO_COLOR = 16;
	private static final int TELEPORT_STEPS = 6;
	private static final int TELEPORT_DISTANCE = 8;
	private static final int TELEPORT_ATTEMPTS = 5;
	private static final int TRAIL_POINTS = 32;
	private static final int OTHERS_RANGE = 8;
	private static final float OTHERS_LIMIT = 5;
	private static final float PEEK_PER_TICK = 0.05F;
	private static final int OPEN = 100;
	private static final int PEEKING = 30;
	private static final int COVERED_ARMOR = 20;
	private static final double FOLLOW_RANGE = 16;
	private static final double ATTACK_RANGE = 20;
	/** The renderer turns the model by 180 degrees. */
	private static final float BODY_YAW = 180;

	private float prevPeekAmount;
	private float peekAmount;
	/** The block it teleports away from. Only on the client. */
	private BlockPos oldPosition;
	private int teleportSteps;

	public EntityShulker(World world) {
		super(world);
		lookHelper = new ShulkerLookHelper();
		tasks.addTask(1, new WatchPlayer());
		tasks.addTask(4, new Attack());
		tasks.addTask(7, new Peek());
		tasks.addTask(8, new EntityAILookIdle(this));
		targetTasks.addTask(1, new EntityAIRetaliate(this, FOLLOW_RANGE, true) {
			@Override
			public boolean shouldExecute() {
				return !(getAITarget() instanceof EntityShulker) && super.shouldExecute();
			}
		});
		targetTasks.addTask(2, new EntityAITargetPlayer(this, FOLLOW_RANGE) {
			@Override
			public boolean shouldExecute() {
				return worldObj.difficultySetting != EnumDifficulty.PEACEFUL && super.shouldExecute();
			}
		});
		targetTasks.addTask(3, new DefendTeam());
		setSize(1, 1);
		experienceValue = 5;
		isImmuneToFire = true;
		persistenceRequired = true;
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(ATTACHED_FACE, (byte) ForgeDirection.DOWN.ordinal());
		dataWatcher.addObject(PEEK, (byte) 0);
		dataWatcher.addObject(COLOR, NO_COLOR);
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(30);
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		rotationYawHead = prevRotationYawHead = 0;
		keepBodyStill();
		return super.onSpawnWithEgg(data);
	}

	/* Data */

	public void setColor(byte color) {
		dataWatcher.updateObject(COLOR, (byte) MathHelper.clamp_int(color, 0, NO_COLOR));
	}

	/**
	 * @return 0 to 15 in the order of wool, or 16 if it is not dyed
	 */
	public byte getColor() {
		return dataWatcher.getWatchableObjectByte(COLOR);
	}

	/**
	 * @return Where the block is that it sits on
	 */
	public ForgeDirection getAttachedSide() {
		return ForgeDirection.getOrientation(dataWatcher.getWatchableObjectByte(ATTACHED_FACE));
	}

	private void setAttachedSide(ForgeDirection side) {
		dataWatcher.updateObject(ATTACHED_FACE, (byte) side.ordinal());
	}

	private int getPeek() {
		return dataWatcher.getWatchableObjectByte(PEEK);
	}

	private void setPeek(int peek) {
		if (!worldObj.isRemote) {
			playSound(Reference.MCAssetVer + (peek == 0 ? ":entity.shulker.close" : ":entity.shulker.open"), 1, 1);
			VibrationManager.emit(peek == 0 ? VibrationEvent.CONTAINER_CLOSE : VibrationEvent.CONTAINER_OPEN, this);
		}
		dataWatcher.updateObject(PEEK, (byte) peek);
	}

	public boolean isClosed() {
		return getPeek() == 0;
	}

	@Override
	public int getTotalArmorValue() {
		return super.getTotalArmorValue() + (isClosed() ? COVERED_ARMOR : 0);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setByte("AttachFace", dataWatcher.getWatchableObjectByte(ATTACHED_FACE));
		nbt.setByte("Peek", dataWatcher.getWatchableObjectByte(PEEK));
		nbt.setByte("Color", getColor());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setAttachedSide(ForgeDirection.getOrientation(MathHelper.clamp_int(nbt.getByte("AttachFace"), 0, 5)));
		dataWatcher.updateObject(PEEK, nbt.getByte("Peek"));
		setColor(nbt.hasKey("Color") ? nbt.getByte("Color") : NO_COLOR);
	}

	@Override
	public void func_145781_i/*onDataWatcherUpdate*/(int id) {
		if (id == ATTACHED_FACE) {
			updateBox();
		}
		super.func_145781_i/*onDataWatcherUpdate*/(id);
	}

	/* Sounds and drops */

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.shulker.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + (isClosed() ? ":entity.shulker.hurt_closed" : ":entity.shulker.hurt");
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.shulker.death";
	}

	@Override
	public void playLivingSound() {
		if (!isClosed()) {
			super.playLivingSound();
		}
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	@Override
	protected Item getDropItem() {
		return ModItems.SHULKER_SHELL.isEnabled() ? ModItems.SHULKER_SHELL.get() : null;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		Item item = getDropItem();
		if (item != null && rand.nextFloat() < 0.5F + 0.0625F * looting) {
			dropItem(item, 1);
		}
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	/* Position */

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (ridingEntity == null) {
			//It is moved without a snap while it dismounts
			setPosition(posX, posY, posZ);
			if (!worldObj.isRemote && !isDead) {
				updateAttachment();
			}
		}
		updatePeekAmount();
		if (teleportSteps > 0) {
			teleportSteps--;
		} else {
			oldPosition = null;
		}
	}

	private void updateAttachment() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(posY);
		int z = MathHelper.floor_double(posZ);
		if (ConfigTweaks.dyableShulkers && getColor() != NO_COLOR && worldObj.getBlock(x, y, z).getMaterial() == Material.water) {
			setColor(NO_COLOR);
		}
		if (!canStayAt(x, y, z, getAttachedSide())) {
			ForgeDirection side = findSide(x, y, z);
			if (side == null) {
				teleport();
			} else {
				setAttachedSide(side);
			}
		}
	}

	private void updatePeekAmount() {
		prevPeekAmount = peekAmount;
		float target = getPeek() * 0.01F;
		if (peekAmount == target) {
			return;
		}
		peekAmount = peekAmount < target ? Math.min(peekAmount + PEEK_PER_TICK, target) : Math.max(peekAmount - PEEK_PER_TICK, target);
		updateBox();
		float before = getPhysicalPeek(prevPeekAmount);
		float after = getPhysicalPeek(peekAmount);
		if (after > before) {
			pushOthers(before, after);
		}
	}

	@SuppressWarnings("unchecked")
	private void pushOthers(float before, float after) {
		ForgeDirection side = getAttachedSide().getOpposite();
		double push = after - before;
		for (Entity entity : (List<Entity>) worldObj.getEntitiesWithinAABBExcludingEntity(this, getBox(side, before, after, posX, posY, posZ))) {
			if (!(entity instanceof EntityShulker) && !entity.noClip && entity != riddenByEntity && entity != ridingEntity) {
				entity.moveEntity(push * side.offsetX, push * side.offsetY, push * side.offsetZ);
			}
		}
	}

	private static float getPhysicalPeek(float amount) {
		return 0.5F - MathHelper.sin((0.5F + amount) * (float) Math.PI) * 0.5F;
	}

	/**
	 * @param from How far out the part begins, -1 for the whole mob
	 * @param to   How far out the lid is
	 */
	private static AxisAlignedBB getBox(ForgeDirection side, double from, double to, double x, double y, double z) {
		AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - 0.5D, y, z - 0.5D, x + 0.5D, y + 1, z + 0.5D);
		double cut = 1 + from;
		if (side.offsetX + side.offsetY + side.offsetZ > 0) {
			box.maxX += side.offsetX * to;
			box.maxY += side.offsetY * to;
			box.maxZ += side.offsetZ * to;
			box.minX += side.offsetX * cut;
			box.minY += side.offsetY * cut;
			box.minZ += side.offsetZ * cut;
		} else {
			box.minX += side.offsetX * to;
			box.minY += side.offsetY * to;
			box.minZ += side.offsetZ * to;
			box.maxX += side.offsetX * cut;
			box.maxY += side.offsetY * cut;
			box.maxZ += side.offsetZ * cut;
		}
		return box;
	}

	private void updateBox() {
		boundingBox.setBB(getBox(getAttachedSide().getOpposite(), -1, getPhysicalPeek(peekAmount), posX, posY, posZ));
	}

	@Override
	public void setPosition(double x, double y, double z) {
		if (dataWatcher == null) {
			super.setPosition(x, y, z);
			return;
		}
		int oldX = MathHelper.floor_double(posX);
		int oldY = MathHelper.floor_double(posY);
		int oldZ = MathHelper.floor_double(posZ);
		if (ridingEntity == null) {
			posX = MathHelper.floor_double(x) + 0.5D;
			posY = MathHelper.floor_double(y + 0.5D);
			posZ = MathHelper.floor_double(z) + 0.5D;
		} else {
			posX = x;
			posY = y;
			posZ = z;
		}
		updateBox();
		if (ticksExisted == 0 || oldX == MathHelper.floor_double(posX) && oldY == MathHelper.floor_double(posY) && oldZ == MathHelper.floor_double(posZ)) {
			return;
		}
		dataWatcher.updateObject(PEEK, (byte) 0);
		isAirBorne = true;
		if (worldObj.isRemote && ridingEntity == null) {
			oldPosition = new BlockPos(oldX, oldY, oldZ);
			teleportSteps = TELEPORT_STEPS;
			lastTickPosX = prevPosX = posX;
			lastTickPosY = prevPosY = posY;
			lastTickPosZ = prevPosZ = posZ;
		}
	}

	/**
	 * Jumps to the new block at once, the renderer shows the way.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
		setPosition(x, y, z);
	}

	/**
	 * Only pistons and other shulkers' boxes move it.
	 */
	@Override
	public void moveEntity(double x, double y, double z) {
		if (x != 0 || y != 0 || z != 0) {
			setPosition(posX + x, posY + y, posZ + z);
		}
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		func_145775_I/*doBlockCollisions*/();
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		motionX = motionY = motionZ = 0;
		keepBodyStill();
	}

	private void keepBodyStill() {
		rotationYaw = prevRotationYaw = BODY_YAW;
		renderYawOffset = prevRenderYawOffset = BODY_YAW;
	}

	@Override
	protected float func_110146_f/*updateDistance*/(float yaw, float distance) {
		return BODY_YAW;
	}

	@Override
	public void mountEntity(Entity entity) {
		if (entity != null) {
			oldPosition = null;
			teleportSteps = 0;
			setAttachedSide(ForgeDirection.DOWN);
		}
		super.mountEntity(entity);
	}

	private ForgeDirection findSide(int x, int y, int z) {
		for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
			if (canStayAt(x, y, z, side)) {
				return side;
			}
		}
		return null;
	}

	private boolean canStayAt(int x, int y, int z, ForgeDirection side) {
		if (!worldObj.isAirBlock(x, y, z) && (worldObj.getBlock(x, y, z) != Blocks.piston_extension || !isAt(x, y, z))) {
			return false;
		}
		if (!worldObj.isSideSolid(x + side.offsetX, y + side.offsetY, z + side.offsetZ, side.getOpposite(), false)) {
			return false;
		}
		return isFree(getBox(side.getOpposite(), -1, 1, x + 0.5D, y, z + 0.5D));
	}

	private boolean isAt(int x, int y, int z) {
		return MathHelper.floor_double(posX) == x && MathHelper.floor_double(posY) == y && MathHelper.floor_double(posZ) == z;
	}

	private boolean isFree(AxisAlignedBB box) {
		return worldObj.getCollidingBoundingBoxes(this, box.contract(1.0E-6D, 1.0E-6D, 1.0E-6D)).isEmpty();
	}

	public boolean teleport() {
		if (worldObj.isRemote || !isEntityAlive()) {
			return false;
		}
		int oldX = MathHelper.floor_double(posX);
		int oldY = MathHelper.floor_double(posY);
		int oldZ = MathHelper.floor_double(posZ);
		for (int i = 0; i < TELEPORT_ATTEMPTS; i++) {
			int x = oldX + MathHelper.getRandomIntegerInRange(rand, -TELEPORT_DISTANCE, TELEPORT_DISTANCE);
			int y = oldY + MathHelper.getRandomIntegerInRange(rand, -TELEPORT_DISTANCE, TELEPORT_DISTANCE);
			int z = oldZ + MathHelper.getRandomIntegerInRange(rand, -TELEPORT_DISTANCE, TELEPORT_DISTANCE);
			if (y <= CompatBelowCore.getMinY(worldObj) || !worldObj.blockExists(x, 0, z) || !worldObj.isAirBlock(x, y, z) || !isFree(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1))) {
				continue;
			}
			ForgeDirection side = findSide(x, y, z);
			if (side != null && worldObj.getBlock(x + side.offsetX, y + side.offsetY, z + side.offsetZ) != Blocks.bedrock) {
				if (ridingEntity != null) {
					mountEntity(null);
				}
				if (riddenByEntity != null) {
					riddenByEntity.mountEntity(null);
				}
				setAttachedSide(side);
				playSound(Reference.MCAssetVer + ":entity.shulker.teleport", 1, 1);
				setPosition(x + 0.5D, y, z + 0.5D);
				VibrationManager.emit(worldObj, VibrationEvent.TELEPORT, oldX + 0.5D, oldY + 0.5D, oldZ + 0.5D, this, null);
				showTrail(oldX, oldY, oldZ, x, y, z);
				dataWatcher.updateObject(PEEK, (byte) 0);
				setAttackTarget(null);
				return true;
			}
		}
		return false;
	}

	private void showTrail(int oldX, int oldY, int oldZ, int x, int y, int z) {
		for (int i = 0; i < TRAIL_POINTS; i++) {
			double part = (double) i / (TRAIL_POINTS - 1);
			((WorldServer) worldObj).func_147487_a/*spawnParticles*/("portal", oldX + 0.5D + (x - oldX) * part, oldY + 0.5D + (y - oldY) * part, oldZ + 0.5D + (z - oldZ) * part,
					4, 0.5D, 0.5D, 0.5D, 0.1D);
		}
	}

	/* Damage */

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity direct = source.getSourceOfDamage();
		if (isClosed() && (direct instanceof EntityArrow || direct instanceof EntityThrownTrident)) {
			return false;
		}
		if (!super.attackEntityFrom(source, amount)) {
			return false;
		}
		if (getHealth() < getMaxHealth() * 0.5D && rand.nextInt(4) == 0) {
			teleport();
		} else if (direct instanceof EntityShulkerBullet) {
			duplicate();
		}
		return true;
	}

	private void duplicate() {
		double x = posX;
		double y = posY;
		double z = posZ;
		AxisAlignedBB around = boundingBox.expand(OTHERS_RANGE, OTHERS_RANGE, OTHERS_RANGE);
		if (isClosed() || !teleport()) {
			return;
		}
		int count = 0;
		for (Object shulker : worldObj.getEntitiesWithinAABB(EntityShulker.class, around)) {
			if (((EntityShulker) shulker).isEntityAlive()) {
				count++;
			}
		}
		if (worldObj.rand.nextFloat() >= (count - 1) / OTHERS_LIMIT) {
			EntityShulker shulker = new EntityShulker(worldObj);
			shulker.setColor(getColor());
			shulker.setLocationAndAngles(x, y, z, BODY_YAW, 0);
			worldObj.spawnEntityInWorld(shulker);
		}
	}

	/* Collision */

	@Override
	public boolean canBeCollidedWith() {
		return !isDead;
	}

	@Override
	public AxisAlignedBB getBoundingBox() {
		return isEntityAlive() ? boundingBox : null;
	}

	@Override
	public void applyEntityCollision(Entity entity) {
	}

	@Override
	public float getEyeHeight() {
		return 0.5F;
	}

	@Override
	public int getVerticalFaceSpeed() {
		return 180;
	}

	/* Rendering */

	public float getPeekAmount(float partialTicks) {
		return prevPeekAmount + (peekAmount - prevPeekAmount) * partialTicks;
	}

	/**
	 * @return How far from its position it has to be shown while it teleports, or null
	 */
	public Vec3 getRenderOffset(float partialTicks) {
		if (oldPosition == null || teleportSteps <= 0) {
			return null;
		}
		double scale = (teleportSteps - partialTicks) / TELEPORT_STEPS;
		scale *= scale;
		return Vec3.createVectorHelper((oldPosition.getX() - MathHelper.floor_double(posX)) * scale, (oldPosition.getY() - MathHelper.floor_double(posY)) * scale,
				(oldPosition.getZ() - MathHelper.floor_double(posZ)) * scale);
	}

	@Override
	public boolean interact(EntityPlayer p_70085_1_) {
		ItemStack stack = p_70085_1_.getCurrentEquippedItem();
		if (ConfigTweaks.dyableShulkers && stack != null) {
			if (stack.getItem() instanceof ItemBucket && ((ItemBucket) stack.getItem()).isFull == Blocks.flowing_water && getColor() != 16) {
				setColor((byte) 16);
				return true;
			}
			for (int oreID : OreDictionary.getOreIDs(stack)) {
				byte color = (byte) (~ArrayUtils.indexOf(ModRecipes.ore_dyes, OreDictionary.getOreName(oreID)) & 15);
				if (ArrayUtils.contains(ModRecipes.ore_dyes, OreDictionary.getOreName(oreID)) && getColor() != color) {
					setColor(color);
					if (!p_70085_1_.capabilities.isCreativeMode)
						--stack.stackSize;
					return true;
				}
			}
		}
		return super.interact(p_70085_1_);
	}

	/**
	 * Turns the head around the axis of the side that it sits on, and never up or down.
	 */
	private class ShulkerLookHelper extends EntityLookHelper {

		private static final int LOOK_TIME = 2;
		private static final float RETURN_SPEED = 10;

		private double x;
		private double y;
		private double z;
		private float speed;
		private int time;

		private ShulkerLookHelper() {
			super(EntityShulker.this);
		}

		@Override
		public void setLookPositionWithEntity(Entity entity, float yawSpeed, float pitchSpeed) {
			setLookPosition(entity.posX, entity instanceof EntityLivingBase ? entity.posY + entity.getEyeHeight() : (entity.boundingBox.minY + entity.boundingBox.maxY) / 2, entity.posZ, yawSpeed, pitchSpeed);
		}

		@Override
		public void setLookPosition(double x, double y, double z, float yawSpeed, float pitchSpeed) {
			this.x = x;
			this.y = y;
			this.z = z;
			speed = yawSpeed;
			time = LOOK_TIME;
		}

		@Override
		public void onUpdateLook() {
			rotationPitch = 0;
			if (time <= 0) {
				turnTo(0, RETURN_SPEED);
				return;
			}
			time--;
			ForgeDirection up = getAttachedSide().getOpposite();
			ForgeDirection forward = up.offsetY > 0 ? ForgeDirection.SOUTH : up.offsetY < 0 ? ForgeDirection.NORTH : ForgeDirection.DOWN;
			double dx = x - posX;
			double dy = y - posY - getEyeHeight();
			double dz = z - posZ;
			double toRight = dx * (up.offsetY * forward.offsetZ - up.offsetZ * forward.offsetY)
					+ dy * (up.offsetZ * forward.offsetX - up.offsetX * forward.offsetZ)
					+ dz * (up.offsetX * forward.offsetY - up.offsetY * forward.offsetX);
			double ahead = dx * forward.offsetX + dy * forward.offsetY + dz * forward.offsetZ;
			if (Math.abs(toRight) > 1.0E-5D || Math.abs(ahead) > 1.0E-5D) {
				turnTo((float) Math.toDegrees(Math.atan2(-toRight, ahead)), speed);
			}
		}

		private void turnTo(float yaw, float speed) {
			rotationYawHead += MathHelper.clamp_float(MathHelper.wrapAngleTo180_float(yaw - rotationYawHead), -speed, speed);
		}
	}

	private class WatchPlayer extends EntityAIWatchClosest {

		private WatchPlayer() {
			super(EntityShulker.this, EntityPlayer.class, 8);
		}

		@Override
		public void updateTask() {
			super.updateTask();
			getLookHelper().setLookPosition(closestEntity.posX, posY + getEyeHeight(), closestEntity.posZ, 10, getVerticalFaceSpeed());
		}
	}

	private class Attack extends EntityAIBase {

		private int delay;

		private Attack() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			EntityLivingBase target = getAttackTarget();
			return target != null && target.isEntityAlive() && worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
		}

		@Override
		public void startExecuting() {
			delay = 20;
			setPeek(OPEN);
		}

		@Override
		public void resetTask() {
			setPeek(0);
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			delay--;
			if (target == null || worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
				return;
			}
			getLookHelper().setLookPositionWithEntity(target, 180, 180);
			if (getDistanceSqToEntity(target) >= ATTACK_RANGE * ATTACK_RANGE) {
				setAttackTarget(null);
			} else if (delay <= 0) {
				delay = 20 + rand.nextInt(10) * 10;
				worldObj.spawnEntityInWorld(new EntityShulkerBullet(worldObj, EntityShulker.this, target, getAttachedSide()));
				playSound(Reference.MCAssetVer + ":entity.shulker.shoot", 2, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
			}
		}
	}

	private class Peek extends EntityAIBase {

		private static final int CHANCE = 13;

		private int time;

		@Override
		public boolean shouldExecute() {
			return getAttackTarget() == null && rand.nextInt(CHANCE) == 0
					&& canStayAt(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ), getAttachedSide());
		}

		@Override
		public boolean continueExecuting() {
			return getAttackTarget() == null && time > 0;
		}

		@Override
		public void startExecuting() {
			time = 20 * (1 + rand.nextInt(3));
			setPeek(PEEKING);
		}

		@Override
		public void resetTask() {
			if (getAttackTarget() == null) {
				setPeek(0);
			}
		}

		@Override
		public void updateTask() {
			time--;
		}
	}

	/**
	 * One that is in a team attacks monsters.
	 */
	private class DefendTeam extends EntityAITarget {

		private static final int CHANCE = 3;
		private static final double DEPTH = 4;

		private EntityLivingBase target;

		private DefendTeam() {
			super(EntityShulker.this, true);
			setMutexBits(1);
		}

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (getTeam() == null || rand.nextInt(CHANCE) != 0) {
				return false;
			}
			target = null;
			double range = getTargetDistance();
			double nearest = range * range;
			ForgeDirection side = getAttachedSide();
			AxisAlignedBB area = boundingBox.expand(side.offsetX == 0 ? range : DEPTH, side.offsetY == 0 ? range : DEPTH, side.offsetZ == 0 ? range : DEPTH);
			for (EntityLivingBase entity : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(EntityLivingBase.class, area)) {
				double distance = getDistanceSqToEntity(entity);
				if (entity instanceof IMob && distance < nearest && !isOnSameTeam(entity) && isSuitableTarget(entity, false)) {
					nearest = distance;
					target = entity;
				}
			}
			return target != null;
		}

		@Override
		public void startExecuting() {
			setAttackTarget(target);
			super.startExecuting();
		}
	}
}
