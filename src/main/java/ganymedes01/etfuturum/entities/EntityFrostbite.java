package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.ai.EntityAIBreakTurtleEgg;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIStroll;
import ganymedes01.etfuturum.entities.ai.EntityAITargetAround;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * The zombie of snowy places. Its hits freeze, some of them throw ice balls from a distance. Water turns it into a zombie.
 */
public class EntityFrostbite extends EntityZombie implements IRangedAttackMob {

	private static final int CONVERTING = 16;
	private static final double NO_REINFORCEMENTS = -1;
	private static final int FREEZING_TIME = 60;
	private static final int MELEE_INTERVAL = 30;
	private static final float ICE_BALL_CHANCE = 0.25F;
	private static final float THROW_SPEED = 1.6F;
	private static final float THROW_RANGE = 16;
	/** How far away the target has to be before it throws, and from where on it goes back to hits. */
	private static final double MIN_RANGE_TO_START = 5;
	private static final double MIN_RANGE_TO_CONTINUE = 3;

	public EntityFrostbite(World world) {
		super(world);
		getNavigator().setCanSwim(false);

		tasks.taskEntries.clear();
		tasks.addTask(1, new ThrowTask());
		tasks.addTask(2, new EntityAIMeleeAttack(this, 1, false, MELEE_INTERVAL));
		tasks.addTask(3, new EntityAIStroll(this, 1));
		if (ModBlocks.TURTLE_EGG.isEnabled()) {
			tasks.addTask(4, new EntityAIBreakTurtleEgg(this, 1));
		}
		tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, 8));
		tasks.addTask(8, new EntityAILookIdle(this));

		targetTasks.taskEntries.clear();
		targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
		addTarget(2, EntityPlayer.class, 3, true, null);
		addTarget(3, EntityVillager.class, 3, false, null);
		addTarget(3, EntityIronGolem.class, 3, true, null);
		addTarget(5, EntityTurtle.class, 3, true, target -> ((EntityTurtle) target).isChild() && !target.isInWater());
	}

	private void addTarget(int priority, Class<? extends EntityLivingBase> type, int chance, boolean needsSight, IEntitySelector selector) {
		targetTasks.addTask(priority, new EntityAITargetAround(this, type, chance, needsSight, selector == null ? target -> true : selector));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(24);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.21D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(35);
		if (!ConfigEntities.enableModernZombies) {
			// The ones that EntityZombie calls for help are always normal zombies then, so it never does, also with the bonus of leaders
			getEntityAttribute(field_110186_bp).setBaseValue(NO_REINFORCEMENTS);
		}
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(CONVERTING, (byte) 0);
	}

	/**
	 * @return If water is about to turn it into a zombie
	 */
	public boolean isTurningIntoZombie() {
		return dataWatcher.getWatchableObjectByte(CONVERTING) != 0;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		setVillager(false);
		return data;
	}

	/**
	 * They wear no armor when they spawn.
	 */
	@Override
	protected void addRandomArmor() {
		if (ModItems.ICE_BALL.isEnabled() && rand.nextFloat() < ICE_BALL_CHANCE) {
			setCurrentItemOrArmor(0, ModItems.ICE_BALL.newItemStack());
		}
	}

	/**
	 * They don't break doors.
	 */
	@Override
	public void func_146070_a/*setCanBreakDoors*/(boolean canBreakDoors) {
	}

	/**
	 * It only appears on the surface, but there can be powder snow above it.
	 */
	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		while (ModBlocks.POWDER_SNOW.isEnabled() && worldObj.getBlock(x, y, z) == ModBlocks.POWDER_SNOW.get()) {
			y++;
		}
		return worldObj.canBlockSeeTheSky(x, y, z) && super.getCanSpawnHere();
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			return;
		}
		if (MobConversion.DROWNING.tick(this)) {
			MobConversion.convert(this, new EntityZombie(worldObj), "entity.frostbite.converted_to_zombie");
			return;
		}
		dataWatcher.updateObject(CONVERTING, (byte) (MobConversion.DROWNING.isConverting(this) ? 1 : 0));
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		swingItem();
		if (!super.attackEntityAsMob(target)) {
			return false;
		}
		if (ModPotions.freezing != null && target instanceof EntityLivingBase living && BlockPowderSnow.canFreeze(living)) {
			living.addPotionEffect(new PotionEffect(ModPotions.freezing.id, FREEZING_TIME));
		}
		return true;
	}

	/**
	 * Throws an ice ball, the frostbite keeps its own.
	 */
	@Override
	public void attackEntityWithRangedAttack(EntityLivingBase target, float power) {
		EntityIceBall ball = new EntityIceBall(worldObj, this);
		double x = target.posX - posX;
		double y = target.boundingBox.minY + target.height / 3 - ball.posY;
		double z = target.posZ - posZ;
		ball.setThrowableHeading(x, y + Math.sqrt(x * x + z * z) * EntityIceBall.GRAVITY * 4, z, THROW_SPEED, 14 - worldObj.difficultySetting.getDifficultyId() * 4);
		playSound(getSound("throw"), 1, 0.4F / (rand.nextFloat() * 0.4F + 0.8F));
		worldObj.spawnEntityInWorld(ball);
		swingItem();
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		int flesh = rand.nextInt(3) + rand.nextInt(looting + 1);
		if (flesh > 0) {
			dropItem(Items.rotten_flesh, flesh);
		}
		int iceBalls = rand.nextInt(4) + rand.nextInt(looting + 1);
		if (iceBalls > 0 && ModItems.ICE_BALL.isEnabled()) {
			dropItem(ModItems.ICE_BALL.get(), iceBalls);
		}
	}

	@Override
	protected void dropRareDrop(int looting) {
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.frostbite." + name;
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

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return ModEntityList.getEggFromEntity(this);
	}

	/**
	 * Goes on towards the target while it throws. Close to it the frostbite hits, except if it has no way to get there.
	 */
	private class ThrowTask extends EntityAIBase {

		private static final int PATH_INTERVAL = 10;
		private static final int CHECK_INTERVAL = 20;

		private int throwDelay = -1;
		private int pathDelay;
		private int nextCheck;
		private boolean isTargetReachable;
		private boolean isThrowing;

		private ThrowTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			EntityLivingBase target = getAttackTarget();
			if (target == null || !target.isEntityAlive() || getHeldItem() == null || getHeldItem().getItem() != ModItems.ICE_BALL.get()) {
				return false;
			}
			double distance = getDistanceSqToEntity(target);
			if (distance > THROW_RANGE * THROW_RANGE && !isThrowing) {
				return false;
			}
			double min = isThrowing ? MIN_RANGE_TO_CONTINUE : MIN_RANGE_TO_START;
			return distance >= min * min || !EntityAIMeleeAttack.isInReach(EntityFrostbite.this, target) && !canReach(target);
		}

		private boolean canReach(EntityLivingBase target) {
			if (ticksExisted >= nextCheck) {
				nextCheck = ticksExisted + CHECK_INTERVAL;
				PathEntity path = getNavigator().getPathToEntityLiving(target);
				PathPoint end = path == null ? null : path.getFinalPathPoint();
				isTargetReachable = end != null && target.getDistanceSq(end.xCoord + 0.5D, end.yCoord, end.zCoord + 0.5D) < 2.25D;
			}
			return isTargetReachable;
		}

		@Override
		public void startExecuting() {
			isThrowing = true;
			throwDelay = -1;
			pathDelay = 0;
		}

		@Override
		public void resetTask() {
			isThrowing = false;
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			EntityLivingBase target = getAttackTarget();
			if (target == null) {
				return;
			}
			getLookHelper().setLookPositionWithEntity(target, 30, 30);
			if (--pathDelay <= 0) {
				pathDelay = PATH_INTERVAL;
				getNavigator().tryMoveToEntityLiving(target, 1);
			}
			float distance = getDistanceToEntity(target) / THROW_RANGE;
			if (--throwDelay == 0) {
				if (distance > 1 || !getEntitySenses().canSee(target)) {
					return;
				}
				attackEntityWithRangedAttack(target, MathHelper.clamp_float(distance, 0.1F, 1));
				throwDelay = getInterval(distance);
			} else if (throwDelay < 0) {
				throwDelay = getInterval(distance);
			}
		}

		private int getInterval(float distance) {
			int min;
			int max;
			switch (worldObj.difficultySetting) {
				case EASY -> min = max = 60;
				case HARD -> {
					min = 15;
					max = 30;
				}
				default -> {
					min = 20;
					max = 40;
				}
			}
			return MathHelper.floor_float(min + (max - min) * distance);
		}
	}
}
