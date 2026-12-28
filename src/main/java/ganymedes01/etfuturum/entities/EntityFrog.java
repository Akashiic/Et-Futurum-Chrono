package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAIBreed;
import ganymedes01.etfuturum.entities.ai.EntityAILongJump;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.SwimmingMoveHelper;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome.Climate;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.List;
import java.util.function.Predicate;

public class EntityFrog extends EntityAnimal implements EntityAILongJump.Jumper, IHeadTurnLimit {

	private static final int VARIANT = 16;
	private static final int POSE = 17;
	private static final float DAMAGE = 10;
	private static final int FALL_REDUCTION = 5;
	private static final int[] SIDES = {2, 3, 4, 5};

	public final AnimationTimer jumpAnimation = new AnimationTimer();
	public final AnimationTimer croakAnimation = new AnimationTimer();
	public final AnimationTimer tongueAnimation = new AnimationTimer();
	public final AnimationTimer swimIdleAnimation = new AnimationTimer();

	private final SwimmingMoveHelper swimming;
	private final SlowMotion slowMotion = new SlowMotion();
	private boolean pregnant;

	public EntityFrog(World world) {
		super(world);
		setSize(0.5F, 0.5F);
		stepHeight = 1;
		moveHelper = swimming = new SwimmingMoveHelper(this, 85, 10, 0.02F, 0.1F);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.WALK);
		tasks.addTask(0, new EntityAIPanic(this, 2));
		tasks.addTask(1, new EntityAIBreed(this, 1, mate -> pregnant = true));
		tasks.addTask(2, new EntityAITemptWith(this, 1.25D, this::isBreedingItem));
		tasks.addTask(3, new TongueTask());
		tasks.addTask(4, new LaySpawnTask());
		tasks.addTask(5, new FindLandTask());
		tasks.addTask(6, new EntityAILongJump<>(this, 100, 140, 4, 2) {
			@Override
			public boolean shouldExecute() {
				return !pregnant && super.shouldExecute();
			}
		});
		tasks.addTask(7, new CroakTask());
		tasks.addTask(8, new StrollTask());
		tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, 6, 0.045F));
	}

	@Override
	public float getMaxHeadTurn() {
		return 5;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, (byte) Variant.TEMPERATE.ordinal());
		dataWatcher.addObject(POSE, (byte) Pose.STANDING.ordinal());
	}

	public Variant getVariant() {
		return Variant.VALUES[dataWatcher.getWatchableObjectByte(VARIANT)];
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
	}

	private Pose getPose() {
		return Pose.VALUES[dataWatcher.getWatchableObjectByte(POSE)];
	}

	private void setPose(Pose pose) {
		dataWatcher.updateObject(POSE, (byte) pose.ordinal());
	}

	public void setPregnant(boolean pregnant) {
		this.pregnant = pregnant;
	}

	public boolean isPregnant() {
		return pregnant;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("variant", getVariant().name);
		nbt.setBoolean("Pregnant", pregnant);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		for (Variant variant : Variant.VALUES) {
			if (variant.name.equals(nbt.getString("variant"))) {
				setVariant(variant);
			}
		}
		pregnant = nbt.getBoolean("Pregnant");
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setVariant(Variant.getForBiome(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posZ)));
		return super.onSpawnWithEgg(data);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		Block ground = worldObj.getBlock(x, y - 1, z);
		return (ground == Blocks.grass || ground == ModBlocks.MUD.get() || ground == ModBlocks.MANGROVE_ROOTS.get() || ground == ModBlocks.MUDDY_MANGROVE_ROOTS.get())
				&& worldObj.getFullBlockLightValue(x, y, z) > 8 && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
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

	/**
	 * Tadpoles are the babies of frogs.
	 */
	@Override
	public boolean isChild() {
		return false;
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return null;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return stack.getItem() == Items.slime_ball;
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			Pose pose = getPose();
			jumpAnimation.animateWhen(pose == Pose.LONG_JUMPING, ticksExisted);
			croakAnimation.animateWhen(pose == Pose.CROAKING, ticksExisted);
			tongueAnimation.animateWhen(pose == Pose.USING_TONGUE, ticksExisted);
			swimIdleAnimation.animateWhen(isInWater() && limbSwingAmount < 1.0E-5F, ticksExisted);
		}
	}

	@Override
	protected void updateAITick() {
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		float limbs = limbSwing;
		float amount = limbSwingAmount;
		boolean jumping = getPose() == Pose.LONG_JUMPING;
		if (jumping) {
			EntityAILongJump.move(this);
		} else if (isInWater()) {
			AquaticMovement.swim(this, strafe, swimming.getVertical(), forward, getAIMoveSpeed());
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
		limbSwing = limbs;
		limbSwingAmount = amount;
		AquaticMovement.updateLimbs(this, jumping ? 0 : 25);
	}

	@Override
	public void setLongJumping(boolean jumping) {
		setPose(jumping ? Pose.LONG_JUMPING : Pose.STANDING);
		playSound(getSound(jumping ? "long_jump" : "step"), jumping ? 1 : 2, 1);
	}

	@Override
	public boolean prefersToLandOn(World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		return block == Blocks.waterlily || ModBlocks.BIG_DRIPLEAF.isEnabled() && block == ModBlocks.BIG_DRIPLEAF.get();
	}

	@Override
	public boolean canAlwaysLandOn(World world, int x, int y, int z) {
		if (!canLandIn(world, x, y, z)) {
			return false;
		}
		Block block = world.getBlock(x, y, z);
		return prefersToLandOn(world, x, y, z) || prefersToLandOn(world, x, y - 1, z) || block instanceof BlockTrapDoor
				|| block.getMaterial() == Material.air && world.getBlock(x, y - 1, z) instanceof BlockTrapDoor;
	}

	@Override
	public boolean canLandIn(World world, int x, int y, int z) {
		return !world.getBlock(x, y - 1, z).getMaterial().isLiquid() && !world.getBlock(x, y, z).getMaterial().isLiquid() && !world.getBlock(x, y + 1, z).getMaterial().isLiquid();
	}

	@Override
	protected void fall(float distance) {
		super.fall(distance - FALL_REDUCTION);
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.frog." + name;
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
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getSound("step"), 0.15F, 1);
	}

	/**
	 * @return If a frog can swallow that mob, only the smallest slimes and magma cubes
	 */
	public static boolean canEat(Entity entity) {
		return entity instanceof EntitySlime slime && slime.isEntityAlive() && slime.getSlimeSize() == 1;
	}

	/**
	 * Slimes always leave a slime ball when they are eaten, and magma cubes a froglight with the color of the frog.
	 */
	public static void replaceDrops(LivingDropsEvent event) {
		if (!(event.source.getEntity() instanceof EntityFrog frog) || !(event.entity instanceof EntitySlime)) {
			return;
		}
		event.drops.clear();
		if (!(event.entity instanceof EntityMagmaCube)) {
			addDrop(event, new ItemStack(Items.slime_ball));
		} else if (ModBlocks.FROGLIGHT.isEnabled()) {
			addDrop(event, ModBlocks.FROGLIGHT.newItemStack(1, frog.getVariant().froglight));
		}
	}

	private static void addDrop(LivingDropsEvent event, ItemStack stack) {
		event.drops.add(new EntityItem(event.entity.worldObj, event.entity.posX, event.entity.posY, event.entity.posZ, stack));
	}

	private boolean goTo(BlockPos pos, double speed) {
		return pos != null && getNavigator().tryMoveToXYZ(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, speed);
	}

	/**
	 * @return The closest position on dry land, where the condition is true
	 */
	private BlockPos findLand(int range, Predicate<BlockPos> condition) {
		BlockPos start = new BlockPos(this);
		BlockPos best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (int x = -range; x <= range; x++) {
			for (int z = -range; z <= range; z++) {
				for (int y = -range; y <= range; y++) {
					int distance = Math.abs(x) + Math.abs(y) + Math.abs(z);
					BlockPos pos = start.add(x, y, z);
					if (distance < bestDistance && (x != 0 || z != 0) && isLand(pos) && condition.test(pos)) {
						best = pos;
						bestDistance = distance;
					}
				}
			}
		}
		return best;
	}

	private boolean isLand(BlockPos pos) {
		Block block = worldObj.getBlock(pos.getX(), pos.getY(), pos.getZ());
		return !block.getMaterial().isLiquid() && block.getCollisionBoundingBoxFromPool(worldObj, pos.getX(), pos.getY(), pos.getZ()) == null
				&& World.doesBlockHaveSolidTopSurface(worldObj, pos.getX(), pos.getY() - 1, pos.getZ());
	}

	private static BlockPos findPlaceForSpawn(World world, BlockPos pos) {
		for (int side : SIDES) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			if (ModBlocks.FROGSPAWN.get().canPlaceBlockAt(world, pos.getX() + direction.offsetX, pos.getY(), pos.getZ() + direction.offsetZ)) {
				return pos.add(direction.offsetX, 0, direction.offsetZ);
			}
		}
		return null;
	}

	public enum Variant {
		TEMPERATE("minecraft:temperate", 0),
		WARM("minecraft:warm", 2),
		COLD("minecraft:cold", 1);

		private static final Variant[] VALUES = values();
		private static final float WARM_TEMPERATURE = 0.95F;
		private static final float COLD_TEMPERATURE = 0.15F;

		private final String name;
		private final int froglight;

		Variant(String name, int froglight) {
			this.name = name;
			this.froglight = froglight;
		}

		private static Variant getForBiome(World world, int x, int z) {
			BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
			if (biome instanceof OverworldBiome own) {
				return own.getFrogClimate() == Climate.COLD ? COLD : own.getFrogClimate() == Climate.WARM ? WARM : TEMPERATE;
			}
			if (world.provider instanceof WorldProviderEnd || biome.getEnableSnow() || biome.temperature < COLD_TEMPERATURE) {
				return COLD;
			}
			return biome.temperature >= WARM_TEMPERATURE || BiomeDictionary.isBiomeOfType(biome, Type.JUNGLE) ? WARM : TEMPERATE;
		}
	}

	private enum Pose {
		STANDING,
		CROAKING,
		USING_TONGUE,
		LONG_JUMPING;

		private static final Pose[] VALUES = values();
	}

	private class TongueTask extends EntityAIBase {

		private static final double RANGE = 10;
		private static final double TONGUE_LENGTH = 1.75D;
		private static final double PULL_SPEED = 0.75D;
		private static final int CATCH_TICKS = 6;
		private static final int ANIMATION_TICKS = 10;
		private static final int TIMEOUT = 100;

		private EntityLivingBase target;
		private int nextSearch;
		private int ticks;
		private int tongueTicks;

		private TongueTask() {
			setMutexBits(3);
		}

		@Override
		@SuppressWarnings("unchecked")
		public boolean shouldExecute() {
			if (ticksExisted < nextSearch || isInLove() || getPose() != Pose.STANDING) {
				return false;
			}
			target = null;
			double closest = RANGE * RANGE;
			for (EntitySlime slime : (List<EntitySlime>) worldObj.getEntitiesWithinAABB(EntitySlime.class, boundingBox.expand(RANGE, RANGE, RANGE))) {
				double distance = getDistanceSqToEntity(slime);
				if (distance < closest && canEat(slime) && canEntityBeSeen(slime)) {
					target = slime;
					closest = distance;
				}
			}
			if (target != null && !canReach()) {
				nextSearch = ticksExisted + TIMEOUT;
				return false;
			}
			return target != null;
		}

		private boolean canReach() {
			if (isInTongueRange()) {
				return true;
			}
			PathEntity path = getNavigator().getPathToEntityLiving(target);
			PathPoint end = path == null ? null : path.getFinalPathPoint();
			return end != null && target.getDistanceSq(end.xCoord + 0.5D, end.yCoord, end.zCoord + 0.5D) < TONGUE_LENGTH * TONGUE_LENGTH;
		}

		private boolean isInTongueRange() {
			return getDistanceSqToEntity(target) < TONGUE_LENGTH * TONGUE_LENGTH;
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			tongueTicks = 0;
		}

		@Override
		public boolean continueExecuting() {
			return tongueTicks > 0 ? tongueTicks <= ANIMATION_TICKS : ticks < TIMEOUT && target.isEntityAlive();
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPositionWithEntity(target, 45, 90);
			if (tongueTicks > 0) {
				if (++tongueTicks == CATCH_TICKS + 1) {
					eat();
				}
			} else if (isInTongueRange()) {
				shootTongue();
			} else if (ticks++ % 10 == 0) {
				getNavigator().tryMoveToEntityLiving(target, 2);
			}
		}

		private void shootTongue() {
			tongueTicks = 1;
			getNavigator().clearPathEntity();
			rotationYaw = renderYawOffset = rotationYawHead;
			setPose(Pose.USING_TONGUE);
			playSound(getSound("tongue"), 2, 1);
			Vec3 pull = Vec3.createVectorHelper(posX - target.posX, boundingBox.minY - target.boundingBox.minY, posZ - target.posZ).normalize();
			target.motionX = pull.xCoord * PULL_SPEED;
			target.motionY = pull.yCoord * PULL_SPEED;
			target.motionZ = pull.zCoord * PULL_SPEED;
			target.velocityChanged = true;
		}

		private void eat() {
			playSound(getSound("eat"), 2, 1);
			if (target.isEntityAlive()) {
				target.attackEntityFrom(DamageSource.causeMobDamage(EntityFrog.this), DAMAGE);
				if (!target.isEntityAlive()) {
					target.setDead();
				}
			}
		}

		@Override
		public void resetTask() {
			target = null;
			if (getPose() == Pose.USING_TONGUE) {
				setPose(Pose.STANDING);
			}
		}
	}

	private class LaySpawnTask extends EntityAIBase {

		private static final int SEARCH_TICKS = 40;
		private static final int RANGE = 8;

		private int ticks;

		private LaySpawnTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return pregnant && !isInWater() && onGround && ModBlocks.FROGSPAWN.isEnabled() && rand.nextInt(10) == 0;
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			goTo(findLand(RANGE, pos -> findPlaceForSpawn(worldObj, pos) != null), 1);
		}

		@Override
		public boolean continueExecuting() {
			return pregnant && (ticks == 0 || !getNavigator().noPath());
		}

		@Override
		public void updateTask() {
			if (ticks++ % 5 != 0 || isInWater() || !onGround) {
				return;
			}
			BlockPos place = findPlaceForSpawn(worldObj, new BlockPos(posX, boundingBox.minY + 0.5D, posZ));
			if (place != null) {
				worldObj.setBlock(place.getX(), place.getY(), place.getZ(), ModBlocks.FROGSPAWN.get(), 0, 3);
				VibrationManager.emit(worldObj, VibrationEvent.BLOCK_PLACE, place.getX() + 0.5D, place.getY() + 0.5D, place.getZ() + 0.5D, EntityFrog.this, ModBlocks.FROGSPAWN.get());
				playSound(getSound("lay_spawn"), 1, 1);
				pregnant = false;
				getNavigator().clearPathEntity();
			} else if (ticks > SEARCH_TICKS * 5) {
				getNavigator().clearPathEntity();
			}
		}
	}

	private class FindLandTask extends EntityAIBase {

		private static final int SEARCH_TICKS = 60;
		private static final int RANGE = 8;
		private static final double SPEED = 1.5D;

		private int nextSearch;
		private BlockPos land;

		private FindLandTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (!isInWater() || ticksExisted < nextSearch) {
				return false;
			}
			nextSearch = ticksExisted + SEARCH_TICKS;
			land = findLand(RANGE, pos -> true);
			return land != null;
		}

		@Override
		public void startExecuting() {
			goTo(land, SPEED);
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath();
		}
	}

	private EntityPlayer findNearbyPlayer() {
		EntityPlayer player = worldObj.getClosestPlayerToEntity(this, 6);
		return player != null && getEntitySenses().canSee(player) ? player : null;
	}

	private class CroakTask extends EntityAIBase {

		private static final int TICKS = 60;
		/** The others are walks. With somebody to look at, half of them go there. */
		private static final float CHANCE = 0.75F;
		private static final float CHANCE_WITH_PLAYER = 0.6F;

		private int ticks;

		private CroakTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return onGround && !isInWater() && getPose() == Pose.STANDING && getNavigator().noPath() && rand.nextFloat() < (findNearbyPlayer() == null ? CHANCE : CHANCE_WITH_PLAYER);
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			setPose(Pose.CROAKING);
		}

		@Override
		public boolean continueExecuting() {
			return ticks < TICKS && !isInWater();
		}

		@Override
		public void updateTask() {
			ticks++;
		}

		@Override
		public void resetTask() {
			if (getPose() == Pose.CROAKING) {
				setPose(Pose.STANDING);
			}
		}
	}

	private class StrollTask extends EntityAIBase {

		private static final double VISIT_DISTANCE = 3;

		private final WalkLimit limit = new WalkLimit();
		private Vec3 target;
		private EntityPlayer visited;

		private StrollTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			visited = null;
			if (!isInWater()) {
				visited = findNearbyPlayer();
				if (visited != null && rand.nextBoolean()) {
					target = Vec3.createVectorHelper(visited.posX, visited.boundingBox.minY, visited.posZ);
					return getDistanceSqToEntity(visited) > VISIT_DISTANCE * VISIT_DISTANCE;
				}
				visited = null;
				target = RandomPlaces.onLand(EntityFrog.this, 10, 7);
				return target != null;
			}
			target = AquaticMovement.findTarget(EntityFrog.this, 10, 7, null, 0,
					position -> isInWater() ? AquaticMovement.isWater(worldObj, position) : AquaticMovement.isReachable(worldObj, position));
			return target != null;
		}

		@Override
		public void startExecuting() {
			limit.start(EntityFrog.this);
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, isInWater() ? 0.75D : 1);
		}

		@Override
		public boolean continueExecuting() {
			return limit.isWalking(EntityFrog.this) && (visited == null || getDistanceSqToEntity(visited) > VISIT_DISTANCE * VISIT_DISTANCE);
		}

		@Override
		public void resetTask() {
			limit.stop(EntityFrog.this);
		}
	}
}
