package ganymedes01.etfuturum.entities;

import cpw.mods.fml.common.eventhandler.Event;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.EntityAISwim;
import ganymedes01.etfuturum.entities.ai.EntityAISwimAway;
import ganymedes01.etfuturum.entities.ai.FishMoveHelper;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.items.ItemMobBucket;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

/**
 * What all fish have in common. They are not an EntityWaterMob, because then they would count for the limit of squids, see FishSpawnHandler.
 */
public abstract class EntityFish extends EntityCreature implements IAnimals, IBucketable {

	private static final float SWIM_ACCELERATION = 0.01F;
	private static final int SWIM_CHANCE = 14;
	private static final int IDLE_AGE = 100;
	private static final int FULL_AIR = 300;
	private static final double DESPAWN_DISTANCE = 64;
	private static final int SPAWN_DEPTH = 13;
	private static final int BONE_MEAL = 15;
	private static final float BONE_MEAL_CHANCE = 0.05F;

	private final SlowMotion slowMotion = new SlowMotion();
	private boolean dropsCooked;

	public EntityFish(World world) {
		super(world);
		moveHelper = new FishMoveHelper(this);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.SWIM);
		tasks.addTask(0, new EntityAISwim.Panic(this, 1.25D));
		tasks.addTask(2, new EntityAISwimAway(this, EntityPlayer.class, 8, 1.6D, 1.4D));
		tasks.addTask(4, new EntityAISwim(this, 1) {
			@Override
			public boolean shouldExecute() {
				return rand.nextInt(SWIM_CHANCE) == 0 && getAge() < IDLE_AGE && canSwimAround() && super.shouldExecute();
			}
		});
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(3);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.7D);
	}

	protected abstract ModItems getBucket();

	protected abstract ItemFishFood.FishType getFishType();

	/**
	 * @return The start of the names of its sounds
	 */
	protected abstract String getSoundName();

	protected final String getSound(String name) {
		return Reference.MCAssetVer + ":entity." + getSoundName() + "." + name;
	}

	protected boolean canSwimAround() {
		return true;
	}

	@Override
	public void writeToBucket(NBTTagCompound nbt) {
	}

	@Override
	public void readFromBucket(NBTTagCompound nbt) {
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		return ItemMobBucket.catchMob(player, this, getBucket()) || super.interact(player);
	}

	/**
	 * Changes the size around the middle of the fish.
	 */
	protected void resize(float newWidth, float newHeight) {
		double x = posX;
		double y = posY;
		double z = posZ;
		setSize(newWidth, newHeight);
		setPosition(x, y, z);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return height * 0.65F;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public int getTalkInterval() {
		return 120;
	}

	@Override
	public boolean allowLeashing() {
		return false;
	}

	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return 1 + rand.nextInt(3);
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

	/**
	 * Needed for the sound of swimming.
	 */
	@Override
	protected boolean canTriggerWalking() {
		return isInWater();
	}

	@Override
	public void onEntityUpdate() {
		int air = getAir();
		super.onEntityUpdate();
		AquaticMovement.updateAir(this, air, FULL_AIR, isInWater(), DamageSource.drown);
	}

	@Override
	public void onLivingUpdate() {
		if (!worldObj.isRemote && AquaticMovement.flop(this)) {
			playSound(getSound("flop"), getSoundVolume(), getSoundPitch());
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
			moveFlying(strafe, forward, SWIM_ACCELERATION);
			moveEntity(motionX, motionY, motionZ);
			motionX *= 0.9D;
			motionY = motionY * 0.9D - 0.005D;
			motionZ *= 0.9D;
			AquaticMovement.updateLimbs(this, 4);
		} else {
			super.moveEntityWithHeading(strafe, forward);
		}
		slowMotion.remember(this);
	}

	/**
	 * They only appear in the water near the surface of the sea or a river, and not where they would be gone right away.
	 */
	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		int seaLevel = worldObj.provider.getAverageGroundLevel() - 1;
		return y >= seaLevel - SPAWN_DEPTH && y <= seaLevel && isWater(x, y - 1, z) && isWater(x, y, z) && isWater(x, y + 1, z)
				&& worldObj.getClosestPlayerToEntity(this, DESPAWN_DISTANCE) != null && worldObj.checkNoEntityCollision(boundingBox);
	}

	private boolean isWater(int x, int y, int z) {
		return worldObj.getBlock(x, y, z).getMaterial() == Material.water;
	}

	@Override
	public int getMaxSpawnedInChunk() {
		return 8;
	}

	@Override
	public boolean isCreatureType(EnumCreatureType type, boolean forSpawnCount) {
		return !(forSpawnCount && isNoDespawnRequired()) && super.isCreatureType(type, forSpawnCount);
	}

	@Override
	protected void despawnEntity() {
		super.despawnEntity();
		if (ticksExisted % 32 == 0 && !isDead && !isNoDespawnRequired()) {
			EntityPlayer player = worldObj.getClosestPlayerToEntity(this, -1);
			if (player != null && getDistanceSqToEntity(player) > DESPAWN_DISTANCE * DESPAWN_DISTANCE && ForgeEventFactory.canEntityDespawn(this) != Event.Result.DENY) {
				setDead();
			}
		}
	}

	@Override
	public void onDeath(DamageSource source) {
		dropsCooked = isBurning() || source.getSourceOfDamage() instanceof EntityLivingBase attacker && EnchantmentHelper.getFireAspectModifier(attacker) > 0;
		super.onDeath(source);
	}

	@Override
	protected Item getDropItem() {
		return Items.fish;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		ItemFishFood.FishType type = getFishType();
		entityDropItem(new ItemStack(dropsCooked && type.func_150973_i/*canBeCooked*/() ? Items.cooked_fished : Items.fish, 1, type.func_150976_a/*getMeta*/()), 0);
		if (rand.nextFloat() < BONE_MEAL_CHANCE) {
			entityDropItem(new ItemStack(Items.dye, 1, BONE_MEAL), 0);
		}
	}

	@Override
	protected String getSwimSound() {
		return Reference.MCAssetVer + ":entity.fish.swim";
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
}
