package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.JukeboxMusic;
import ganymedes01.etfuturum.core.handlers.ParrotShoulderHandler;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.FlyMoveHelper;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.attributes.EtFuturumEntityAttributes;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class EntityParrot extends EntityTameable implements INoGravityEntity {

	private static final int VARIANT = 18;
	private static final int FLYING = 19;

	private static final byte TAMED_EVENT = 7;
	private static final byte NOT_TAMED_EVENT = 6;
	private static final int TAME_CHANCE = 10;
	private static final int COOKIE_POISON_TICKS = 900;

	private static final float ACCELERATION = 0.02F;
	private static final double AIR_DRAG = 0.91D;
	private static final double FALL_DRAG = 0.6D;

	private static final double IMITATION_RANGE = 20;
	private static final int IMITATION_CHANCE = 400;
	private static final int RANDOM_IMITATION_CHANCE = 1000;
	private static final int DANCE_CHECK_INTERVAL = 5;
	private static final double DANCE_RANGE = 3.46D;
	/** How long a parrot stays away from shoulders after it got off one or was loaded. */
	private static final int RIDE_COOLDOWN = 100;

	private static final Map<Class<?>, String> IMITATIONS = new HashMap<>();

	static {
		IMITATIONS.put(EntityBlaze.class, "blaze");
		IMITATIONS.put(EntityCaveSpider.class, "spider");
		IMITATIONS.put(EntityCreeper.class, "creeper");
		IMITATIONS.put(EntityDragon.class, "ender_dragon");
		IMITATIONS.put(EntityGhast.class, "ghast");
		IMITATIONS.put(EntityMagmaCube.class, "magma_cube");
		IMITATIONS.put(EntitySilverfish.class, "silverfish");
		IMITATIONS.put(EntitySkeleton.class, "skeleton");
		IMITATIONS.put(EntitySlime.class, "slime");
		IMITATIONS.put(EntitySpider.class, "spider");
		IMITATIONS.put(EntityWitch.class, "witch");
		IMITATIONS.put(EntityWither.class, "wither");
		IMITATIONS.put(EntityZombie.class, "zombie");
		IMITATIONS.put(EntityBogged.class, "bogged");
		IMITATIONS.put(EntityBreeze.class, "breeze");
		IMITATIONS.put(EntityCamelHusk.class, "camel_husk");
		IMITATIONS.put(EntityCreaking.class, "creaking");
		IMITATIONS.put(EntityDrowned.class, "drowned");
		IMITATIONS.put(EntityElderGuardian.class, "elder_guardian");
		IMITATIONS.put(EntityEndermite.class, "endermite");
		IMITATIONS.put(EntityFrostbite.class, "frostbite");
		IMITATIONS.put(EntityGuardian.class, "guardian");
		IMITATIONS.put(EntityHoglin.class, "hoglin");
		IMITATIONS.put(EntityHusk.class, "husk");
		IMITATIONS.put(EntityParched.class, "parched");
		IMITATIONS.put(EntityPhantom.class, "phantom");
		IMITATIONS.put(EntityShulker.class, "shulker");
		IMITATIONS.put(EntityStray.class, "stray");
		IMITATIONS.put(EntityEvoker.class, "evoker");
		IMITATIONS.put(EntityIllusioner.class, "illusioner");
		IMITATIONS.put(EntityPiglin.class, "piglin");
		IMITATIONS.put(EntityPiglinBrute.class, "piglin_brute");
		IMITATIONS.put(EntityPillager.class, "pillager");
		IMITATIONS.put(EntityRavager.class, "ravager");
		IMITATIONS.put(EntityVex.class, "vex");
		IMITATIONS.put(EntityVindicator.class, "vindicator");
		IMITATIONS.put(EntityWarden.class, "warden");
		IMITATIONS.put(EntityZoglin.class, "zoglin");
		IMITATIONS.put(EntityZombieNautilus.class, "zombie_nautilus");
		IMITATIONS.put(EntityZombieVillager.class, "zombie_villager");
	}

	/**
	 * The sounds of parrots that imitate a mob, without the part that all of them have in common.
	 */
	public static final String[] IMITATED_MOBS = {"blaze", "bogged", "breeze", "camel_husk", "creaking", "creeper", "drowned", "elder_guardian", "ender_dragon", "endermite", "evoker", "frostbite", "ghast", "guardian", "hoglin", "husk", "illusioner", "magma_cube", "parched", "phantom",
			"piglin", "piglin_brute", "pillager", "ravager", "shulker", "silverfish", "skeleton", "slime", "spider", "stray", "vex", "vindicator", "warden", "witch", "wither", "wither_skeleton", "zoglin", "zombie", "zombie_horse", "zombie_nautilus", "zombie_villager"};

	private final SlowMotion slowMotion = new SlowMotion();
	private float moveVertical;
	private boolean noGravity;
	private int rideCooldown = RIDE_COOLDOWN;
	private double flownDistance;
	private double nextFlapSound = 1;

	private float flap, prevFlap;
	private float flapSpeed, prevFlapSpeed;
	private float flapping = 1;
	private boolean dancing;

	public EntityParrot(World world) {
		super(world);
		setSize(0.5F, 0.9F);
		moveHelper = new FlyMoveHelper(this, 10, false);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.FLY);
		tasks.addTask(0, new EntityAIPanic(this, 1.25D));
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(2, aiSit);
		tasks.addTask(2, new FollowOwnerTask());
		tasks.addTask(2, new WanderTask());
		tasks.addTask(3, new LandOnShoulderTask());
		tasks.addTask(3, new FollowMobTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(EtFuturumEntityAttributes.flyingSpeed).setBaseValue(0.4D);
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(3);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(6);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(VARIANT, (byte) 0);
		dataWatcher.addObject(FLYING, (byte) 0);
	}

	public Variant getVariant() {
		return Variant.byId(dataWatcher.getWatchableObjectByte(VARIANT));
	}

	public void setVariant(Variant variant) {
		dataWatcher.updateObject(VARIANT, (byte) variant.ordinal());
	}

	public boolean isFlying() {
		return worldObj.isRemote ? dataWatcher.getWatchableObjectByte(FLYING) != 0 : !onGround;
	}

	public boolean isDancing() {
		return dancing;
	}

	/**
	 * @return How far the wings are away from the body, in radians
	 */
	public float getFlapAngle(float partialTicks) {
		float position = prevFlap + (flap - prevFlap) * partialTicks;
		float speed = prevFlapSpeed + (flapSpeed - prevFlapSpeed) * partialTicks;
		return (MathHelper.sin(position) + 1) * speed;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setInteger("Variant", getVariant().ordinal());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setVariant(Variant.byId(nbt.getInteger("Variant")));
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setVariant(Variant.byId(rand.nextInt(Variant.VALUES.length)));
		return super.onSpawnWithEgg(data);
	}

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		Block ground = worldObj.getBlock(x, y - 1, z);
		return (ground == Blocks.grass || isTree(ground) || ground.getMaterial() == Material.air) && worldObj.getFullBlockLightValue(x, y, z) > 8 && worldObj.checkNoEntityCollision(boundingBox)
				&& worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	private static boolean isTree(Block block) {
		return block.getMaterial() == Material.leaves || block instanceof BlockLog;
	}

	/* Parrots don't have babies */

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return null;
	}

	@Override
	public boolean canMateWith(EntityAnimal animal) {
		return false;
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return false;
	}

	/* Movement */

	@Override
	public void setMoveVertical(float vertical) {
		moveVertical = vertical;
	}

	@Override
	public void setNoGravity(boolean value) {
		noGravity = value;
	}

	@Override
	public boolean hasNoGravity() {
		return noGravity;
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	protected void updateAITick() {
		super.updateAITick();
		slowMotion.restore(this);
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (worldObj.isRemote ? !isFlying() : !noGravity || isInWater() || handleLavaMovement()) {
			super.moveEntityWithHeading(strafe, forward);
			return;
		}
		if (worldObj.isRemote) {
			//The server says where it is
			motionX = motionY = motionZ = 0;
		} else {
			double drag = AIR_DRAG;
			float acceleration = ACCELERATION;
			if (onGround) {
				drag *= worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ)).slipperiness;
				acceleration = getAIMoveSpeed() * (float) (0.16277136D / (drag * drag * drag));
			}
			moveFlying(strafe, forward, acceleration);
			motionY += moveVertical * acceleration;
			moveEntity(motionX, motionY, motionZ);
			motionX *= drag;
			motionY *= AIR_DRAG;
			motionZ *= drag;
			slowMotion.remember(this);
		}
		AquaticMovement.updateLimbs(this, 4);
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		if (worldObj.isRemote) {
			updateWings();
			if (ticksExisted % DANCE_CHECK_INTERVAL == 0) {
				dancing = JukeboxMusic.isPlayingNear(posX, posY, posZ, DANCE_RANGE);
			}
			return;
		}
		if (!onGround && motionY < 0) {
			motionY *= FALL_DRAG;
		}
		if (rideCooldown > 0) {
			rideCooldown--;
		}
		dataWatcher.updateObject(FLYING, (byte) (onGround ? 0 : 1));
		double x = posX - prevPosX;
		double y = posY - prevPosY;
		double z = posZ - prevPosZ;
		flownDistance += Math.sqrt(x * x + y * y + z * z) * 0.6D;
		if (!onGround && !isInWater() && flownDistance > nextFlapSound) {
			playSound(getSound("fly"), 0.15F, 1);
			nextFlapSound = flownDistance + 0.5D;
		}
		if (rand.nextInt(IMITATION_CHANCE) == 0) {
			imitateNearbyMob(this);
		}
	}

	private void updateWings() {
		prevFlap = flap;
		prevFlapSpeed = flapSpeed;
		boolean flying = isFlying() && !isRiding();
		flapSpeed = MathHelper.clamp_float(flapSpeed + (flying ? 1.2F : -0.3F), 0, 1);
		if (flying) {
			flapping = 1;
		}
		flapping *= 0.9F;
		flap += flapping * 2;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	protected void updateFallState(double distance, boolean onGround) {
	}

	@Override
	protected void collideWithEntity(Entity entity) {
		if (!(entity instanceof EntityPlayer)) {
			super.collideWithEntity(entity);
		}
	}

	/**
	 * Entities push each other from a short distance, which would keep a parrot from ever reaching its owner's shoulder.
	 */
	@Override
	public void applyEntityCollision(Entity entity) {
		if (!(entity instanceof EntityPlayer) || boundingBox.intersectsWith(entity.boundingBox)) {
			super.applyEntityCollision(entity);
		}
	}

	/* Interaction */

	private static boolean isFood(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.wheat_seeds || item == Items.melon_seeds || item == Items.pumpkin_seeds || ModItems.BEETROOT_SEEDS.isEnabled() && item == ModItems.BEETROOT_SEEDS.get()
				|| ModItems.TORCHFLOWER_SEEDS.isEnabled() && item == ModItems.TORCHFLOWER_SEEDS.get() || ModItems.PITCHER_POD.isEnabled() && item == ModItems.PITCHER_POD.get();
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held != null && held.getItem() == Items.cookie) {
			if (!worldObj.isRemote) {
				consumeHeldItem(player, held);
				addPotionEffect(new PotionEffect(Potion.poison.id, COOKIE_POISON_TICKS));
				attackEntityFrom(DamageSource.causePlayerDamage(player), Float.MAX_VALUE);
			}
			return true;
		}
		if (!isTamed() && held != null && isFood(held)) {
			if (!worldObj.isRemote) {
				consumeHeldItem(player, held);
				playSound(getSound("eat"), 1, getPitch(rand));
				if (rand.nextInt(TAME_CHANCE) == 0) {
					setTamed(true);
					func_152115_b/*setOwnerId*/(player.getUniqueID().toString());
					getNavigator().clearPathEntity();
					worldObj.setEntityState(this, TAMED_EVENT);
				} else {
					worldObj.setEntityState(this, NOT_TAMED_EVENT);
				}
			}
			return true;
		}
		if (isTamed() && !isFlying() && player.getUniqueID().toString().equals(func_152113_b/*getOwnerId*/())) {
			if (super.interact(player)) {
				return true;
			}
			if (!worldObj.isRemote) {
				aiSit.setSitting(!isSitting());
				isJumping = false;
				getNavigator().clearPathEntity();
			}
			return true;
		}
		return super.interact(player);
	}

	private static void consumeHeldItem(EntityPlayer player, ItemStack held) {
		if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float damage) {
		if (isEntityInvulnerable()) {
			return false;
		}
		aiSit.setSitting(false);
		return super.attackEntityFrom(source, damage);
	}

	@Override
	protected Item getDropItem() {
		return Items.feather;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		dropItem(Items.feather, 1 + rand.nextInt(2) + rand.nextInt(looting + 1));
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.parrot." + name;
	}

	private static float getPitch(Random random) {
		return 1 + (random.nextFloat() - random.nextFloat()) * 0.2F;
	}

	private static String getAmbientSound(World world, Random random) {
		if (world.difficultySetting != EnumDifficulty.PEACEFUL && random.nextInt(RANDOM_IMITATION_CHANCE) == 0) {
			return getSound("imitate." + IMITATED_MOBS[random.nextInt(IMITATED_MOBS.length)]);
		}
		return getSound("ambient");
	}

	/**
	 * @return The sound of a parrot that imitates that mob, or null if they don't
	 */
	private static String getImitation(EntityLiving mob) {
		if (mob instanceof EntityHorse horse && !(horse instanceof EntityCamel)) {
			return horse.getHorseType() == 3 ? "zombie_horse" : null;
		}
		String imitation = IMITATIONS.get(ModernMobs.getType(mob));
		if (mob instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == 1 && "skeleton".equals(imitation)) {
			return "wither_skeleton";
		}
		if (mob instanceof EntityZombie zombie && zombie.isVillager() && "zombie".equals(imitation)) {
			return "zombie_villager";
		}
		return imitation;
	}

	/**
	 * @param entity The parrot, or the player it sits on
	 * @return If there was a mob to imitate
	 */
	private static boolean imitateNearbyMob(EntityLivingBase entity) {
		World world = entity.worldObj;
		if (!entity.isEntityAlive() || world.rand.nextBoolean()) {
			return false;
		}
		List<String> sounds = new ArrayList<>();
		List<EntityLiving> mobs = world.getEntitiesWithinAABB(EntityLiving.class, entity.boundingBox.expand(IMITATION_RANGE, IMITATION_RANGE, IMITATION_RANGE));
		for (EntityLiving mob : mobs) {
			String imitation = getImitation(mob);
			if (imitation != null) {
				sounds.add(imitation);
			}
		}
		if (sounds.isEmpty()) {
			return false;
		}
		world.playSoundEffect(entity.posX, entity.posY, entity.posZ, getSound("imitate." + sounds.get(world.rand.nextInt(sounds.size()))), 0.7F, getPitch(world.rand));
		return true;
	}

	/**
	 * The parrot on the shoulder of that player says something.
	 */
	public static void playShoulderSound(EntityPlayer player) {
		if (!imitateNearbyMob(player)) {
			World world = player.worldObj;
			world.playSoundEffect(player.posX, player.posY, player.posZ, getAmbientSound(world, world.rand), 1, getPitch(world.rand));
		}
	}

	@Override
	protected String getLivingSound() {
		return getAmbientSound(worldObj, rand);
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

	@Override
	protected float getSoundPitch() {
		return getPitch(rand);
	}

	@Override
	protected float getSoundVolume() {
		return 1;
	}

	public enum Variant {
		RED_BLUE, BLUE, GREEN, YELLOW_BLUE, GRAY;

		public static final Variant[] VALUES = values();

		public static Variant byId(int id) {
			return VALUES[MathHelper.clamp_int(id, 0, VALUES.length - 1)];
		}

		public String getName() {
			return name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	private class FollowOwnerTask extends EntityAIBase {

		private static final double START_DISTANCE = 5;
		private static final double STOP_DISTANCE = 1;
		private static final double TELEPORT_DISTANCE = 12;
		private static final int PATH_INTERVAL = 10;
		private static final int TELEPORT_TRIES = 10;
		private static final double SHOULDER_DISTANCE = 1.5D;
		private static final int MAX_SHOULDER_TICKS = 40;

		private EntityLivingBase owner;
		private int nextPath;
		private int shoulderTicks;

		private FollowOwnerTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (!isTamed() || isSitting() || getLeashed() || isRiding()) {
				return false;
			}
			owner = getOwner();
			return owner != null && owner.worldObj == worldObj && getDistanceSqToEntity(owner) >= START_DISTANCE * START_DISTANCE && !(owner instanceof EntityPlayer player && ParrotShoulderHandler.isSpectating(player));
		}

		@Override
		public void startExecuting() {
			nextPath = 0;
			shoulderTicks = 0;
			updateTask();
		}

		@Override
		public boolean continueExecuting() {
			if (isSitting() || getLeashed() || !owner.isEntityAlive() || owner.worldObj != worldObj) {
				return false;
			}
			return canReachShoulder() || !getNavigator().noPath() && getDistanceSqToEntity(owner) > STOP_DISTANCE * STOP_DISTANCE;
		}

		/**
		 * A path ends next to the owner, which is not near enough to sit down.
		 */
		private boolean canReachShoulder() {
			return shoulderTicks < MAX_SHOULDER_TICKS && rideCooldown <= 0 && getDistanceSqToEntity(owner) < SHOULDER_DISTANCE * SHOULDER_DISTANCE
					&& owner instanceof EntityPlayerMP player && ParrotShoulderHandler.canCarryParrots(player) && ParrotShoulderHandler.hasFreeShoulder(player);
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPositionWithEntity(owner, 10, getVerticalFaceSpeed());
			if (canReachShoulder()) {
				shoulderTicks++;
				getNavigator().clearPathEntity();
				getMoveHelper().setMoveTo(owner.posX, owner.boundingBox.minY + owner.height / 2, owner.posZ, 1);
				return;
			}
			if (--nextPath > 0) {
				return;
			}
			nextPath = PATH_INTERVAL;
			if (getDistanceSqToEntity(owner) >= TELEPORT_DISTANCE * TELEPORT_DISTANCE) {
				teleport();
			} else {
				getNavigator().tryMoveToEntityLiving(owner, 1);
			}
		}

		private void teleport() {
			for (int i = 0; i < TELEPORT_TRIES; i++) {
				int offsetX = rand.nextInt(7) - 3;
				int offsetZ = rand.nextInt(7) - 3;
				if (Math.abs(offsetX) < 2 && Math.abs(offsetZ) < 2) {
					continue;
				}
				int x = MathHelper.floor_double(owner.posX) + offsetX;
				int y = MathHelper.floor_double(owner.boundingBox.minY) + rand.nextInt(3) - 1;
				int z = MathHelper.floor_double(owner.posZ) + offsetZ;
				if (canStandAt(x, y, z)) {
					setLocationAndAngles(x + 0.5D, y, z + 0.5D, rotationYaw, rotationPitch);
					getNavigator().clearPathEntity();
					return;
				}
			}
		}

		private boolean canStandAt(int x, int y, int z) {
			Block ground = worldObj.getBlock(x, y - 1, z);
			if (!isTree(ground) && !World.doesBlockHaveSolidTopSurface(worldObj, x, y - 1, z)) {
				return false;
			}
			double size = width / 2;
			AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x + 0.5D - size, y, z + 0.5D - size, x + 0.5D + size, y + height, z + 0.5D + size);
			return worldObj.getCollidingBoundingBoxes(EntityParrot.this, box).isEmpty() && !worldObj.isAnyLiquid(box);
		}

		@Override
		public void resetTask() {
			owner = null;
			getNavigator().clearPathEntity();
		}
	}

	/**
	 * Flies around, mostly to trees.
	 */
	private class WanderTask extends EntityAIBase {

		private static final int CHANCE = 40;
		private static final int TREE_RANGE = 3;
		private static final int TREE_HEIGHT = 6;
		private static final int RANGE = 8;
		private static final int HEIGHT = 7;
		private static final int MAX_HOVER_HEIGHT = 3;

		private Vec3 target;

		private WanderTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (isSitting() || isRiding() || rand.nextInt(CHANCE) != 0) {
				return false;
			}
			target = findTree();
			if (target == null) {
				Vec3 look = getLookVec();
				target = AquaticMovement.findTarget(EntityParrot.this, RANGE, HEIGHT, Vec3.createVectorHelper(posX + look.xCoord, posY, posZ + look.zCoord), Math.PI / 2, this::isAboveGround);
			}
			return target != null;
		}

		/** Always the first one, in the same order as in newer versions, so they gather on the same trees. */
		private Vec3 findTree() {
			int homeX = MathHelper.floor_double(posX);
			int homeY = MathHelper.floor_double(boundingBox.minY);
			int homeZ = MathHelper.floor_double(posZ);
			for (int z = homeZ - TREE_RANGE; z <= homeZ + TREE_RANGE; z++) {
				for (int y = homeY - TREE_HEIGHT; y <= homeY + TREE_HEIGHT; y++) {
					for (int x = homeX - TREE_RANGE; x <= homeX + TREE_RANGE; x++) {
						if ((x != homeX || y != homeY || z != homeZ) && isTree(worldObj.getBlock(x, y - 1, z)) && worldObj.isAirBlock(x, y, z) && worldObj.isAirBlock(x, y + 1, z)) {
							return Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
						}
					}
				}
			}
			return null;
		}

		private boolean isAboveGround(Vec3 position) {
			return AquaticMovement.isAboveGround(worldObj, position, MAX_HOVER_HEIGHT);
		}

		@Override
		public void startExecuting() {
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath() && !isSitting();
		}
	}

	private class LandOnShoulderTask extends EntityAIBase {

		@Override
		public boolean shouldExecute() {
			return rideCooldown <= 0 && isTamed() && !isSitting() && !getLeashed() && !isRiding() && getOwner() instanceof EntityPlayerMP player && ParrotShoulderHandler.canCarryParrots(player);
		}

		@Override
		public void updateTask() {
			if (getOwner() instanceof EntityPlayerMP player && boundingBox.intersectsWith(player.boundingBox)) {
				ParrotShoulderHandler.sitOnShoulder(player, EntityParrot.this);
			}
		}
	}

	private class FollowMobTask extends EntityAIBase {

		private static final double RANGE = 7;
		private static final double STOP_DISTANCE = 3;
		private static final int PATH_INTERVAL = 10;

		private EntityLiving mob;
		private int nextPath;

		private FollowMobTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (isSitting() || isRiding()) {
				return false;
			}
			List<EntityLiving> mobs = worldObj.getEntitiesWithinAABB(EntityLiving.class, boundingBox.expand(RANGE, RANGE, RANGE));
			for (EntityLiving other : mobs) {
				if (!(other instanceof EntityParrot) && !other.isInvisible() && other.isEntityAlive()) {
					mob = other;
					return true;
				}
			}
			return false;
		}

		@Override
		public void startExecuting() {
			nextPath = 0;
			updateTask();
		}

		@Override
		public boolean continueExecuting() {
			return !getNavigator().noPath() && mob.isEntityAlive() && !isSitting() && getDistanceSqToEntity(mob) > STOP_DISTANCE * STOP_DISTANCE;
		}

		@Override
		public void updateTask() {
			if (getLeashed()) {
				return;
			}
			getLookHelper().setLookPositionWithEntity(mob, 10, getVerticalFaceSpeed());
			if (--nextPath > 0) {
				return;
			}
			nextPath = PATH_INTERVAL;
			double distance = getDistanceSqToEntity(mob);
			if (distance > STOP_DISTANCE * STOP_DISTANCE) {
				getNavigator().tryMoveToEntityLiving(mob, 1);
			} else {
				getNavigator().clearPathEntity();
				if (distance <= STOP_DISTANCE) {
					getNavigator().tryMoveToXYZ(2 * posX - mob.posX, posY, 2 * posZ - mob.posZ, 1);
				}
			}
		}

		@Override
		public void resetTask() {
			mob = null;
			getNavigator().clearPathEntity();
		}
	}
}
