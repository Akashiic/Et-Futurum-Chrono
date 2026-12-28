package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIClimbPowderSnow;
import ganymedes01.etfuturum.entities.ai.EntityAICustomAvoidEntity;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveToBlock;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.ExtendedEntityMoveHelper;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCarrot;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import java.util.Arrays;
import java.util.List;

public class EntityRabbit extends EntityAnimal {

	/** The number of the killer bunny, which only commands and spawners make. */
	public static final int KILLER_TYPE = 99;

	private static final double ATTACK_DAMAGE = 3;
	private static final double KILLER_ATTACK_DAMAGE = 8;
	private static final int KILLER_ARMOR = 8;
	private static final double LEAP_RANGE = 4;
	private static final int BIOME_COLOR_CHANCE = 20;
	private static final double STROLL_SPEED = 0.6D;
	private static final double FLEE_SPEED = 2.2D;
	private static final double SWIM_SPEED = 1.5D;
	private static final float VANILLA_JUMP = 0.42F;
	private static final float SLOW_JUMP = 0.2F;
	private static final float FAST_JUMP = 0.3F;
	private static final float CLIMBING_JUMP = 0.5F;
	private static final double STANDING_JUMP_PUSH = 0.1D;
	private static final int JUMP_DURATION = 15;
	private static final int JUMP_DELAY = 10;
	private static final int FLEEING_JUMP_DELAY = 3;
	private static final float SAFE_FALL = 3;
	private static final int CARROT_DELAY = 40;
	private static final int IDLE_ANIMATION_DELAY = 180;

	/** Only used on the client. */
	public final AnimationTimer hopAnimation = new AnimationTimer();
	/** Only used on the client. */
	public final AnimationTimer headTiltAnimation = new AnimationTimer();

	private final RabbitMoveHelper rabbitMoveHelper;
	private final RabbitJumpHelper rabbitJumpHelper;
	private boolean hasKillerTasks;
	private int hopTicks;
	private int hopDuration;
	private int hopDelay;
	private boolean wasOnGround;
	private int carrotTicks;
	private int idleAnimationDelay;

	public EntityRabbit(World world) {
		super(world);
		setSize(0.49F, 0.6F);
		jumpHelper = rabbitJumpHelper = new RabbitJumpHelper();
		moveHelper = rabbitMoveHelper = new RabbitMoveHelper();
		idleAnimationDelay = pickIdleAnimationDelay();
		getNavigator().setAvoidsWater(true);
		tasks.addTask(1, new EntityAISwimming(this));
		tasks.addTask(1, new EntityAIClimbPowderSnow(this));
		tasks.addTask(1, new AIPanic());
		tasks.addTask(2, new EntityAIMate(this, 0.8D));
		tasks.addTask(3, new EntityAITemptWith(this, 1.0D, this::isBreedingItem));
		tasks.addTask(4, new AIFlee(EntityPlayer.class, 8));
		tasks.addTask(4, new AIFlee(EntityWolf.class, 10));
		tasks.addTask(4, new AIFlee(EntityMob.class, 4));
		tasks.addTask(5, new AIRaidFarm());
		tasks.addTask(6, new EntityAIWander(this, STROLL_SPEED));
		tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, 10.0F));
		setMovementSpeed(0);
	}

	@Override
	public void setScaleForAge(boolean child) {
		setSize(child ? 0.24F : 0.49F, child ? 0.4F : 0.6F);
		setScale(1);
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.39F : 0.59F;
	}

	private void setMovementSpeed(double speed) {
		getNavigator().setSpeed(speed);
		rabbitMoveHelper.setMoveTo(rabbitMoveHelper.getX(), rabbitMoveHelper.getY(), rabbitMoveHelper.getZ(), speed);
	}

	@Override
	public void setJumping(boolean jumping) {
		super.setJumping(jumping);
		if (jumping) {
			playSound(getJumpingSound(), getSoundVolume(), ((rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F) * 0.8F);
		}
	}

	private void startHop() {
		setJumping(true);
		hopDuration = JUMP_DURATION;
		hopTicks = 0;
	}

	private float getJumpPower() {
		if (isCollidedHorizontally || isJumping && rabbitMoveHelper.getY() > posY + 0.5D) {
			return CLIMBING_JUMP;
		}
		Vec3 next = getNextPathPosition();
		if (next != null && next.yCoord > posY + 0.5D) {
			return CLIMBING_JUMP;
		}
		return rabbitMoveHelper.getSpeed() <= STROLL_SPEED ? SLOW_JUMP : FAST_JUMP;
	}

	private Vec3 getNextPathPosition() {
		PathEntity path = getNavigator().getPath();
		return path == null || path.isFinished() ? null : path.getPosition(this);
	}

	@Override
	protected void jump() {
		super.jump();
		motionY += getJumpPower() - VANILLA_JUMP;
		if (rabbitMoveHelper.getSpeed() > 0 && motionX * motionX + motionZ * motionZ < 0.01D) {
			// A push forwards and up, as it would hop on the spot from a standstill
			double up = isChild() ? 0.5D : 1.5D;
			double push = STANDING_JUMP_PUSH / Math.sqrt(up * up + 1);
			float yaw = rotationYaw * (float) Math.PI / 180;
			motionX -= MathHelper.sin(yaw) * push;
			motionY += up * push;
			motionZ += MathHelper.cos(yaw) * push;
		}
		if (!worldObj.isRemote) {
			worldObj.setEntityState(this, (byte) 1);
		}
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(18, (byte) 0);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData livingdata) {
		super.onSpawnWithEgg(livingdata);
		RabbitGroup group = livingdata instanceof RabbitGroup rabbits ? rabbits : new RabbitGroup(getTypeForBiome());
		setRabbitType(group.type);
		return AgeableGroupData.join(this, group, 1);
	}

	private int getTypeForBiome() {
		BiomeGenBase biome = worldObj.getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
		List<BiomeDictionary.Type> types = Arrays.asList(BiomeDictionary.getTypesForBiome(biome));
		if (types.contains(BiomeDictionary.Type.SANDY)) {
			return RabbitTypes.GOLD.ordinal();
		}
		if (types.contains(BiomeDictionary.Type.SNOWY)) {
			return (rand.nextInt(100) < 80 ? RabbitTypes.WHITE : RabbitTypes.WHITE_SPLOTCHED).ordinal();
		}
		int random = rand.nextInt(100);
		return (random < 50 ? RabbitTypes.BROWN : random < 90 ? RabbitTypes.SALT : RabbitTypes.BLACK).ordinal();
	}

	@Override
	protected boolean isAIEnabled() {
		return true;
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		if (hopDelay > 0) {
			hopDelay--;
		}
		if (carrotTicks > 0) {
			carrotTicks = Math.max(0, carrotTicks - rand.nextInt(3));
		}
		if (onGround) {
			if (!wasOnGround) {
				setJumping(false);
				hopDelay = rabbitMoveHelper.getSpeed() < FLEE_SPEED ? JUMP_DELAY : FLEEING_JUMP_DELAY;
			}
			if (isKiller() && hopDelay == 0) {
				leapAtTarget();
			}
			if (!rabbitJumpHelper.wantsToJump() && rabbitMoveHelper.isUpdating() && hopDelay == 0) {
				Vec3 next = getNextPathPosition();
				if (next != null) {
					face(next.xCoord, next.zCoord);
				} else {
					face(rabbitMoveHelper.getX(), rabbitMoveHelper.getZ());
				}
				startHop();
			}
		}
		wasOnGround = onGround;
	}

	private void leapAtTarget() {
		EntityLivingBase target = getAttackTarget();
		if (target != null && getDistanceSqToEntity(target) < LEAP_RANGE * LEAP_RANGE) {
			face(target.posX, target.posZ);
			rabbitMoveHelper.setMoveTo(target.posX, target.posY, target.posZ, rabbitMoveHelper.getSpeed());
			startHop();
			wasOnGround = true;
		}
	}

	private void face(double x, double z) {
		rotationYaw = (float) (Math.atan2(z - posZ, x - posX) * 180.0D / Math.PI) - 90.0F;
	}

	@Override
	public void onLivingUpdate() {
		if (worldObj.isRemote) {
			updateAnimations();
		}
		super.onLivingUpdate();
		if (hopTicks != hopDuration) {
			hopTicks++;
		} else if (hopDuration != 0) {
			hopTicks = 0;
			hopDuration = 0;
			setJumping(false);
		}
	}

	/**
	 * The check shrinks the bounding box by 0.4 at each end, which leaves nothing of an animal this low, so it would sink as soon as
	 * it got near the surface. Shrinking by a third of the height instead keeps the splash and the current.
	 */
	@Override
	public boolean handleWaterMovement() {
		double extra = Math.max(0, 0.4D - height / 3);
		boundingBox.minY -= extra;
		boundingBox.maxY += extra;
		boolean touching = super.handleWaterMovement();
		boundingBox.minY += extra;
		boundingBox.maxY -= extra;
		return touching;
	}

	/**
	 * Rabbits are too light to trample farmland.
	 */
	@Override
	protected void updateFallState(double motion, boolean landed) {
		if (landed && fallDistance <= SAFE_FALL && worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY - 0.2D), MathHelper.floor_double(posZ)) == Blocks.farmland) {
			fallDistance = 0;
		}
		super.updateFallState(motion, landed);
	}

	private int pickIdleAnimationDelay() {
		return IDLE_ANIMATION_DELAY + rand.nextInt(40);
	}

	private void updateAnimations() {
		if (getLeashed()) {
			headTiltAnimation.stop();
		}
		if (idleAnimationDelay <= 0 && !getLeashed()) {
			idleAnimationDelay = pickIdleAnimationDelay();
			headTiltAnimation.start(ticksExisted);
		} else if (hopTicks > 0) {
			hopAnimation.startIfStopped(ticksExisted);
			headTiltAnimation.stop();
		} else {
			idleAnimationDelay--;
			hopAnimation.stop();
		}
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(3.0);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(ATTACK_DAMAGE);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("RabbitType", getRabbitType());
		nbt.setInteger("MoreCarrotTicks", carrotTicks);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setRabbitType(nbt.getInteger("RabbitType"));
		carrotTicks = nbt.getInteger("MoreCarrotTicks");
	}

	protected String getJumpingSound() {
		return Reference.MCAssetVer + ":entity.rabbit.jump";
	}

	@Override
	protected String getLivingSound() {
		return Reference.MCAssetVer + ":entity.rabbit.ambient";
	}

	@Override
	protected String getHurtSound() {
		return Reference.MCAssetVer + ":entity.rabbit.hurt";
	}

	@Override
	protected String getDeathSound() {
		return Reference.MCAssetVer + ":entity.rabbit.death";
	}

	@Override
	protected void dropFewItems(boolean hitRencently, int fortune) {
		int j = rand.nextInt(2) + rand.nextInt(1 + fortune);

		for (int i = 0; i < j; i++)
			dropItem(ModItems.RABBIT_HIDE.get(), 1);

		j = 1 + rand.nextInt(1 + fortune);

		for (int i = 0; i < j; i++)
			if (isBurning())
				dropItem(ModItems.RABBIT_COOKED.get(), 1);
			else
				dropItem(ModItems.RABBIT_RAW.get(), 1);

		if (hitRencently && rand.nextFloat() < (fortune > 0 ? 0.1F + fortune * 0.03F : 0.1F))
			entityDropItem(new ItemStack(ModItems.RABBIT_FOOT.get()), 0.0F);
	}

	private boolean isRabbitBreedingItem(Item item) {
		return item == Items.carrot || item == Items.golden_carrot || item == Item.getItemFromBlock(Blocks.yellow_flower);
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack != null && isRabbitBreedingItem(stack.getItem());
	}

	public byte getRabbitType() {
		return dataWatcher.getWatchableObjectByte(18);
	}

	public void setRabbitType(int type) {
		dataWatcher.updateObject(18, (byte) type);
		if (worldObj == null || worldObj.isRemote) {
			return;
		}
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(isKiller() ? KILLER_ATTACK_DAMAGE : ATTACK_DAMAGE);
		if (isKiller() && !hasKillerTasks) {
			hasKillerTasks = true;
			tasks.addTask(4, new AIEvilAttack());
			targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
			targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 3, true));
			targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityWolf.class, 3, true));
		}
		if (isKiller() && !hasCustomNameTag()) {
			setCustomNameTag(StatCollector.translateToLocal("entity.etfuturum.killer_bunny.name"));
		}
	}

	public boolean isKiller() {
		return getRabbitType() == KILLER_TYPE;
	}

	@Override
	public int getTotalArmorValue() {
		return isKiller() ? KILLER_ARMOR : super.getTotalArmorValue();
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (!target.attackEntityFrom(DamageSource.causeMobDamage(this), (float) getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue())) {
			return false;
		}
		if (isKiller()) {
			playSound(Reference.MCAssetVer + ":entity.rabbit.attack", 1.0F, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
		}
		return true;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable mate) {
		EntityRabbit baby = new EntityRabbit(worldObj);
		if (rand.nextInt(BIOME_COLOR_CHANCE) == 0) {
			baby.setRabbitType(getTypeForBiome());
		} else {
			baby.setRabbitType(mate instanceof EntityRabbit rabbit && rand.nextBoolean() ? rabbit.getRabbitType() : getRabbitType());
		}
		return baby;
	}

	private void spawnHopParticle() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY - 0.2D);
		int z = MathHelper.floor_double(posZ);
		Block block = worldObj.getBlock(x, y, z);
		if (block.getMaterial() != Material.air) {
			worldObj.spawnParticle("blockcrack_" + Block.getIdFromBlock(block) + "_" + worldObj.getBlockMetadata(x, y, z),
					posX + (rand.nextFloat() - 0.5D) * width, boundingBox.minY + 0.1D, posZ + (rand.nextFloat() - 0.5D) * width,
					motionX * -4, 1.5D, motionZ * -4);
		}
	}

	@Override
	public void handleHealthUpdate(byte id) {
		if (id == 1) {
			spawnHopParticle();
			hopDuration = JUMP_DURATION;
			hopTicks = 0;
		} else {
			super.handleHealthUpdate(id);
		}
	}

	class AIEvilAttack extends EntityAIAttackOnCollide {

		public AIEvilAttack() {
			super(EntityRabbit.this, 1.4D, true);
		}

		@Override
		public boolean shouldExecute() {
			return isKiller() && super.shouldExecute();
		}
	}

	class AIFlee extends EntityAICustomAvoidEntity {

		public AIFlee(Class<? extends Entity> type, float distance) {
			super(EntityRabbit.this, type, distance, FLEE_SPEED, FLEE_SPEED, entity -> !(entity instanceof EntityPlayer player && player.capabilities.isCreativeMode));
		}

		@Override
		public boolean shouldExecute() {
			return !isKiller() && super.shouldExecute();
		}
	}

	class AIPanic extends EntityAIPanic {

		public AIPanic() {
			super(EntityRabbit.this, FLEE_SPEED);
		}

		@Override
		public void updateTask() {
			super.updateTask();
			setMovementSpeed(FLEE_SPEED);
		}
	}

	class RabbitJumpHelper extends EntityJumpHelper {

		private boolean requested;

		public RabbitJumpHelper() {
			super(EntityRabbit.this);
		}

		public boolean wantsToJump() {
			return requested;
		}

		@Override
		public void setJumping() {
			requested = true;
		}

		@Override
		public void doJump() {
			if (requested) {
				startHop();
				requested = false;
			}
		}
	}

	/**
	 * It only moves while it hops, and stands still between two hops.
	 */
	class RabbitMoveHelper extends ExtendedEntityMoveHelper {

		private double hopSpeed;

		public RabbitMoveHelper() {
			super(EntityRabbit.this);
		}

		@Override
		public void setMoveTo(double x, double y, double z, double speed) {
			if (isInWater()) {
				speed = SWIM_SPEED;
			}
			boolean jumping = action == Action.JUMPING;
			super.setMoveTo(x, y, z, speed);
			if (jumping) {
				action = Action.JUMPING;
			}
			if (speed > 0) {
				hopSpeed = speed;
			}
		}

		@Override
		public void onUpdateMoveHelper() {
			if (onGround && !isJumping && !rabbitJumpHelper.wantsToJump()) {
				setMovementSpeed(0);
			} else if (isUpdating() || action == Action.JUMPING) {
				setMovementSpeed(hopSpeed);
			}
			super.onUpdateMoveHelper();
		}
	}

	/**
	 * Takes one stage of growth from ripe carrots.
	 */
	class AIRaidFarm extends EntityAIMoveToBlock {

		private boolean wantsToRaid;
		private boolean canRaid;

		public AIRaidFarm() {
			super(EntityRabbit.this, 0.7D, 16);
		}

		@Override
		public boolean shouldExecute() {
			if (runDelay <= 0) {
				if (!worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
					return false;
				}
				canRaid = false;
				wantsToRaid = carrotTicks <= 0;
			}
			return super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			return canRaid && super.continueExecuting();
		}

		@Override
		protected boolean isAtDestination() {
			return getDistanceSq(destinationBlock.getX() + 0.5D, destinationBlock.getY() + 1.5D, destinationBlock.getZ() + 0.5D) < 1;
		}

		@Override
		public void updateTask() {
			super.updateTask();
			getLookHelper().setLookPosition(destinationBlock.getX() + 0.5D, destinationBlock.getY() + 1, destinationBlock.getZ() + 0.5D, 10.0F, getVerticalFaceSpeed());
			if (getIsAboveDestination()) {
				if (canRaid) {
					eatCarrot(destinationBlock.getX(), destinationBlock.getY() + 1, destinationBlock.getZ());
				}
				canRaid = false;
				runDelay = 20;
			}
		}

		private void eatCarrot(int x, int y, int z) {
			Block block = worldObj.getBlock(x, y, z);
			if (!(block instanceof BlockCarrot)) {
				return;
			}
			int age = worldObj.getBlockMetadata(x, y, z);
			if (age == 0) {
				worldObj.func_147480_a/*breakBlock*/(x, y, z, true);
			} else {
				worldObj.setBlockMetadataWithNotify(x, y, z, age - 1, 2);
				VibrationManager.runMuted(() -> worldObj.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(block) + (age << 12)));
				VibrationManager.emit(worldObj, VibrationEvent.BLOCK_CHANGE, x, y, z, EntityRabbit.this, null);
			}
			carrotTicks = CARROT_DELAY;
		}

		@Override
		protected boolean shouldMoveTo(World world, BlockPos pos) {
			// Ends the task as soon as it is on its way. It eats if it is still there when it looks for carrots the next time, so it does not empty a farm at once
			if (wantsToRaid && !canRaid && world.getBlock(pos.getX(), pos.getY() + 1, pos.getZ()) instanceof BlockCarrot && world.getBlockMetadata(pos.getX(), pos.getY() + 1, pos.getZ()) >= 7) {
				canRaid = true;
				return true;
			}
			return false;
		}
	}

	private static class RabbitGroup extends AgeableGroupData {

		private final int type;

		private RabbitGroup(int type) {
			super(1);
			this.type = type;
		}
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	private enum RabbitTypes {
		BROWN,
		WHITE,
		BLACK,
		WHITE_SPLOTCHED,
		GOLD,
		SALT
	}
}
