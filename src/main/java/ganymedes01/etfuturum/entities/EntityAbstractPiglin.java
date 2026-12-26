package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModEnchantments;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleChoice;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIOpenCustomDoor;
import ganymedes01.etfuturum.entities.ai.HazardPathNavigator;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.List;

/**
 * What piglins and piglin brutes have in common: their anger, which they share, and that they turn into zombie pigmen outside of the Nether.
 */
public abstract class EntityAbstractPiglin extends EntityMob implements IHoglinHunter {

	private static final int FLAGS = 16;
	protected static final int NEXT_DATA_ID = 17;

	private static final int IMMUNE = 1;
	private static final int AGGRESSIVE = 2;
	protected static final int CHARGING = 4;
	protected static final int DANCING = 8;

	protected static final double IDLE_SPEED = 0.6D;
	protected static final int SENSE_RANGE = 16;
	protected static final int SENSE_INTERVAL = 20;
	/** Nobody sees what it does if all players are further away. */
	private static final int AWAKE_RANGE = 64;
	private static final double MIN_VISIBLE_DISTANCE = 2;
	private static final int IDLE_RANGE = 8;
	private static final int LAND_ATTEMPTS = 10;
	private static final int UNREACHABLE_TIME = 200;
	private static final int REACH_CHECK_INTERVAL = 10;
	private static final double DOOR_DISTANCE = 2;
	private static final int ANGER_TIME = 600;
	private static final int CONVERSION_TIME = 300;
	private static final int NAUSEA_TIME = 200;

	public enum ArmPose {
		DEFAULT, ATTACKING_WITH_MELEE_WEAPON, CROSSBOW_HOLD, CROSSBOW_CHARGE, ADMIRING_ITEM, DANCING
	}

	private int timeInOverworld;
	private final AngerTarget angryAt = new AngerTarget();
	private int angerTime;
	private int universalAngerTime;
	private int unreachableTime;
	private boolean isAwake = true;
	/** The nearest one that it sees and is allowed to attack, no matter what they wear. */
	protected EntityPlayer nearestPlayer;

	/* What it does while it is idle */
	private EntityLivingBase lookTarget;
	private int lookTime;
	private EntityLivingBase walkTarget;
	private Vec3 walkGoal;
	private int walkDistance;

	protected EntityAbstractPiglin(World world) {
		super(world);
		navigator = new HazardPathNavigator(this, world, HazardPathNavigator.Hazard.FIRE);
		getNavigator().setBreakDoors(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(6, new EntityAIOpenDoor(this, true) {
			@Override
			public void resetTask() {
				if (!isDoorUsedByOthers(entityPosX, entityPosY, entityPosZ)) {
					super.resetTask();
				}
			}
		});
		tasks.addTask(6, new EntityAIOpenCustomDoor(this, true) {
			@Override
			public void resetTask() {
				if (!isDoorUsedByOthers(entityPosX, entityPosY, entityPosZ)) {
					super.resetTask();
				}
			}
		});
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
	}

	protected final boolean getPiglinFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	protected final void setPiglinFlag(int flag, boolean value) {
		int flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	public abstract ArmPose getArmPose();

	public abstract boolean canHunt();

	/**
	 * @param sound Without the name of the mob
	 */
	protected abstract String getSound(String sound);

	@Override
	public boolean isAdult() {
		return !isChild();
	}

	public boolean isAggressive() {
		return getPiglinFlag(AGGRESSIVE);
	}

	protected void setAggressive(boolean aggressive) {
		setPiglinFlag(AGGRESSIVE, aggressive);
	}

	public boolean isImmuneToZombification() {
		return getPiglinFlag(IMMUNE);
	}

	public void setImmuneToZombification(boolean immune) {
		setPiglinFlag(IMMUNE, immune);
	}

	/**
	 * @return If it turns into a zombie pigman, which happens everywhere but in the Nether
	 */
	public boolean isConverting() {
		return !worldObj.provider.isHellWorld && !isImmuneToZombification();
	}

	protected static boolean isMeleeWeapon(ItemStack stack) {
		Item item = stack == null ? null : stack.getItem();
		return item instanceof ItemSword || item instanceof ItemAxe || item instanceof ItemTool || item instanceof ItemHoe;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsImmuneToZombification", isImmuneToZombification());
		nbt.setInteger("TimeInOverworld", timeInOverworld);
		angryAt.write(nbt, "PiglinAngryAt");
		nbt.setInteger("PiglinAngerTime", angerTime);
		nbt.setInteger("PiglinUniversalAngerTime", universalAngerTime);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setImmuneToZombification(nbt.getBoolean("IsImmuneToZombification"));
		timeInOverworld = nbt.getInteger("TimeInOverworld");
		angryAt.read(nbt, "PiglinAngryAt");
		angerTime = nbt.getInteger("PiglinAngerTime");
		universalAngerTime = nbt.getInteger("PiglinUniversalAngerTime");
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return isChild() ? 0.78F : 1.79F;
	}

	@Override
	public double getYOffset() {
		return super.getYOffset() - (isChild() ? 0.1D : 0.5D);
	}

	@Override
	public float getBlockPathWeight(int x, int y, int z) {
		return 0;
	}

	/* Anger */

	protected EntityLivingBase getAngryAt() {
		return angryAt.get(worldObj);
	}

	protected void calmDown() {
		angryAt.clear();
		angerTime = 0;
	}

	protected static boolean hasUniversalAnger(World world) {
		return ModernGameRule.UNIVERSAL_ANGER.isEnabled(world);
	}

	/**
	 * @return If it is really dead and not just gone
	 */
	protected static boolean hasDied(EntityLivingBase target) {
		return target.getHealth() <= 0;
	}

	protected boolean isForgiven(EntityLivingBase target) {
		return !(target instanceof EntityPlayer) || ModernGameRule.FORGIVE_DEAD_PLAYERS.isEnabled(worldObj);
	}

	/**
	 * @return The one that it is most angry at if it is allowed to attack it, which is any player that it sees with universal anger
	 */
	protected EntityLivingBase getAngerTarget() {
		EntityLivingBase target = getAngryAt();
		if (target != null && isAttackable(target)) {
			return target;
		}
		return universalAngerTime > 0 ? getNearestPlayer() : null;
	}

	protected EntityPlayer getNearestPlayer() {
		return nearestPlayer != null && isAttackable(nearestPlayer) ? nearestPlayer : null;
	}

	/**
	 * @return If it is allowed to fight with it, no matter if it sees it
	 */
	protected boolean isAttackable(EntityLivingBase target) {
		return target != this && target.worldObj == worldObj && IHoglin.isAttackable(target) && !(target instanceof EntityPlayer && worldObj.difficultySetting == EnumDifficulty.PEACEFUL);
	}

	/**
	 * How far it sees, hears and looks for others.
	 */
	protected double getSenseRange() {
		return SENSE_RANGE;
	}

	/**
	 * Players are harder to see if they sneak, are invisible or wear the head of a piglin.
	 */
	protected boolean seesPlayer(EntityPlayer player) {
		double range = getSenseRange();
		if (player.isSneaking()) {
			range *= 0.8D;
		}
		if (player.isInvisible()) {
			range *= 0.7D * Math.max(player.getArmorVisibility(), 0.1D);
		}
		if (PiglinItems.isPiglinHead(player.getEquipmentInSlot(4))) {
			range *= 0.5D;
		}
		range = Math.max(range, MIN_VISIBLE_DISTANCE);
		return getDistanceSqToEntity(player) < range * range && getEntitySenses().canSee(player);
	}

	public void setAngryAt(EntityLivingBase target) {
		if (isAttackable(target)) {
			angryAt.set(target);
			angerTime = ANGER_TIME;
			unreachableTime = 0;
			if (target instanceof EntityPlayer && hasUniversalAnger(worldObj)) {
				universalAngerTime = ANGER_TIME;
			}
		}
	}

	protected void setAngryAtNearestPlayer(EntityLivingBase otherwise) {
		setAngryAt(getNearestPlayer() == null ? otherwise : getNearestPlayer());
	}

	protected void retaliate(EntityLivingBase attacker) {
		if (!isAttackable(attacker) || IHoglin.isMuchFurtherThanTarget(this, attacker)) {
			return;
		}
		if (attacker instanceof EntityPlayer && hasUniversalAnger(worldObj)) {
			setAngryAtNearestPlayer(attacker);
			for (EntityAbstractPiglin piglin : getNearbyAdults()) {
				if (piglin.getNearestPlayer() != null) {
					piglin.setAngryAt(piglin.getNearestPlayer());
				}
			}
		} else {
			setAngryAt(attacker);
			callOthers(attacker);
		}
	}

	/**
	 * Makes all the adults around angry at it too, except at hoglins if they don't hunt.
	 */
	protected void callOthers(EntityLivingBase target) {
		for (EntityAbstractPiglin piglin : getNearbyAdults()) {
			if (target instanceof EntityHoglin hoglin && !(piglin.canHunt() && hoglin.canBeHunted())) {
				continue;
			}
			EntityLivingBase current = piglin.getAngryAt();
			if (current == null || !current.isEntityAlive() || piglin.getDistanceSqToEntity(target) < piglin.getDistanceSqToEntity(current)) {
				piglin.setAngryAt(target);
			}
		}
	}

	@SuppressWarnings("unchecked")
	protected List<EntityAbstractPiglin> getNearbyAdults() {
		double range = getSenseRange();
		return worldObj.selectEntitiesWithinAABB(EntityAbstractPiglin.class, boundingBox.expand(range, range, range),
				other -> other != this && other.isEntityAlive() && ((EntityAbstractPiglin) other).isAdult());
	}

	protected static boolean isNemesis(Entity entity) {
		return entity instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == 1 || entity instanceof EntityWither;
	}

	@SuppressWarnings("unchecked")
	protected List<EntityLivingBase> getVisibleEntities() {
		double range = getSenseRange();
		return worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, boundingBox.expand(range, range, range),
				other -> other != this && other.isEntityAlive() && (other instanceof EntityPlayer player ? seesPlayer(player) : isInteresting(other) && getEntitySenses().canSee(other)));
	}

	protected boolean isInteresting(Entity other) {
		return isNemesis(other);
	}

	protected EntityLivingBase getNearer(EntityLivingBase first, EntityLivingBase second) {
		return first != null && first.isEntityAlive() && (second == null || getDistanceSqToEntity(first) <= getDistanceSqToEntity(second)) ? first : second;
	}

	/**
	 * It looks around once per second, and not at all if there are no players near it.
	 */
	protected boolean isTimeToLookAround() {
		if ((ticksExisted + getEntityId()) % SENSE_INTERVAL != 0) {
			return false;
		}
		isAwake = getAttackTarget() != null || worldObj.getClosestPlayerToEntity(this, AWAKE_RANGE) != null;
		return isAwake;
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		swingItem();
		return PiglinItems.hitWithWeapon(this, () -> super.attackEntityAsMob(target));
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean hurt = super.attackEntityFrom(source, amount);
		if (hurt && !worldObj.isRemote && isEntityAlive() && source.getEntity() instanceof EntityLivingBase attacker && attacker != this) {
			onHurtBy(attacker);
		}
		return hurt;
	}

	protected abstract void onHurtBy(EntityLivingBase attacker);

	@Override
	protected void updateAITasks() {
		universalAngerTime = Math.max(0, universalAngerTime - 1);
		if (angryAt.isSet()) {
			EntityLivingBase target = getAngryAt();
			if (--angerTime <= 0 || target != null && hasDied(target) && isForgiven(target)) {
				calmDown();
			}
		}
		updateReach();
		super.updateAITasks();
		if (!isConverting()) {
			timeInOverworld = 0;
		} else if (isEntityAlive() && ++timeInOverworld > CONVERSION_TIME) {
			convert();
		}
	}

	protected void convert() {
		timeInOverworld = 0;
		EntityPigZombie pigman = new EntityPigZombie(worldObj);
		addPotionEffect(new PotionEffect(Potion.confusion.id, NAUSEA_TIME));
		if (MobConversion.convert(this, pigman, null)) {
			playSound(getSound("converted_to_zombified"));
		}
	}

	/**
	 * It takes a new look at whom to attack if it could not get to its target for a while.
	 */
	private void updateReach() {
		EntityLivingBase target = getAttackTarget();
		if (target == null) {
			unreachableTime = 0;
		} else if ((ticksExisted + getEntityId()) % REACH_CHECK_INTERVAL == 0) {
			if (canReach(target)) {
				unreachableTime = 0;
			} else if ((unreachableTime += REACH_CHECK_INTERVAL) > UNREACHABLE_TIME) {
				unreachableTime = 0;
				setAttackTarget(null);
			}
		}
	}

	protected boolean canReach(EntityLivingBase target) {
		if (EntityAIMeleeAttack.isInReach(this, target)) {
			return true;
		}
		PathEntity path = getNavigator().getPath();
		PathPoint end = path == null ? null : path.getFinalPathPoint();
		return end != null && Math.abs(end.xCoord + 0.5D - target.posX) < 2 && Math.abs(end.zCoord + 0.5D - target.posZ) < 2
				&& Math.abs(end.yCoord - target.boundingBox.minY) < 2;
	}

	/* Idling */

	/**
	 * Lets it walk around, visit others and look at them. Subclasses add where else it goes.
	 */
	protected EntityAIIdleChoice addIdleTasks(int movePriority, int lookPriority) {
		EntityAIIdleChoice look = new EntityAIIdleChoice(this, 2, () -> isAwake && canLookAround(), () -> lookTarget != null) {
			@Override
			public void updateTask() {
				super.updateTask();
				updateLookTarget();
			}

			@Override
			public void resetTask() {
				lookTarget = null;
			}
		};
		look.add(1, () -> lookAt(findNearestVisible(EntityPlayer.class)));
		look.add(1, () -> lookAt(findNearestVisible(EntityPiglin.class)));
		look.add(1, () -> lookAt(findNearestVisible(EntityLivingBase.class)));
		tasks.addTask(lookPriority, look);

		EntityAIIdleChoice move = new EntityAIIdleChoice(this, 1, () -> isAwake && canWalkAround(), () -> !getNavigator().noPath()) {
			@Override
			public void updateTask() {
				updateWalk();
				super.updateTask();
			}

			@Override
			public void resetTask() {
				stopWalking();
			}
		};
		move.add(2, () -> stroll(10, 7));
		move.add(2, () -> walkTo(findNearestVisible(EntityPiglin.class), 2));
		tasks.addTask(movePriority, move);
		return move;
	}

	protected abstract boolean canWalkAround();

	protected abstract boolean canLookAround();

	@SuppressWarnings("unchecked")
	protected EntityLivingBase findNearestVisible(Class<? extends EntityLivingBase> type) {
		EntityLivingBase nearest = null;
		double nearestDistance = IDLE_RANGE * IDLE_RANGE;
		for (EntityLivingBase other : (List<EntityLivingBase>) worldObj.getEntitiesWithinAABB(type, boundingBox.expand(IDLE_RANGE, IDLE_RANGE, IDLE_RANGE))) {
			double distance = getDistanceSqToEntity(other);
			if (other != this && distance <= nearestDistance && other.isEntityAlive() && other != riddenByEntity
					&& (other instanceof EntityPlayer player ? seesPlayer(player) : getEntitySenses().canSee(other))) {
				nearest = other;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	protected boolean lookAt(EntityLivingBase target) {
		if (target == null) {
			return false;
		}
		lookTarget = target;
		lookTime = 45 + rand.nextInt(46);
		return true;
	}

	private void updateLookTarget() {
		if (lookTarget == null) {
			return;
		}
		if (--lookTime <= 0 || !lookTarget.isEntityAlive() || !getEntitySenses().canSee(lookTarget)) {
			lookTarget = null;
		} else {
			getLookHelper().setLookPosition(lookTarget.posX, lookTarget.posY + lookTarget.getEyeHeight(), lookTarget.posZ, 10, getVerticalFaceSpeed());
		}
	}

	protected boolean walkToLookTarget() {
		return walkTo(lookTarget, 3);
	}

	/**
	 * @param distance Where it stops, in blocks
	 */
	protected boolean walkTo(EntityLivingBase target, int distance) {
		if (target == null || !target.isEntityAlive()) {
			return false;
		}
		walkTarget = target;
		return walkTo(target.posX, target.boundingBox.minY, target.posZ, distance);
	}

	protected boolean walkTo(double x, double y, double z, int distance) {
		walkGoal = Vec3.createVectorHelper(x, y, z);
		walkDistance = distance;
		if (!isAtGoal()) {
			getNavigator().tryMoveToXYZ(x, y, z, IDLE_SPEED);
		}
		return true;
	}

	protected boolean stroll(int range, int height) {
		Vec3 target = findLand(range, height);
		return target != null && getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, IDLE_SPEED);
	}

	private boolean isAtGoal() {
		return Math.abs(MathHelper.floor_double(posX) - MathHelper.floor_double(walkGoal.xCoord)) + Math.abs(MathHelper.floor_double(boundingBox.minY) - MathHelper.floor_double(walkGoal.yCoord))
				+ Math.abs(MathHelper.floor_double(posZ) - MathHelper.floor_double(walkGoal.zCoord)) <= walkDistance;
	}

	private void updateWalk() {
		if (getNavigator().noPath()) {
			walkGoal = null;
			walkTarget = null;
		} else if (walkGoal != null) {
			if (isAtGoal()) {
				stopWalking();
			} else if (walkTarget != null && walkTarget.getDistanceSq(walkGoal.xCoord, walkGoal.yCoord, walkGoal.zCoord) > 4) {
				walkTo(walkTarget, walkDistance);
			}
		}
	}

	private void stopWalking() {
		walkGoal = null;
		walkTarget = null;
		getNavigator().clearPathEntity();
	}

	/**
	 * @return A random place on the ground without liquids, or null if it has not found one
	 */
	protected Vec3 findLand(int range, int height) {
		for (int i = 0; i < LAND_ATTEMPTS; i++) {
			int x = MathHelper.floor_double(posX) + rand.nextInt(2 * range + 1) - range;
			int y = MathHelper.floor_double(boundingBox.minY) + rand.nextInt(2 * height + 1) - height;
			int z = MathHelper.floor_double(posZ) + rand.nextInt(2 * range + 1) - range;
			if (!worldObj.blockExists(x, y, z)) {
				continue;
			}
			while (y < worldObj.getActualHeight() && worldObj.getBlock(x, y, z).getMaterial().isSolid()) {
				y++;
			}
			Material material = worldObj.getBlock(x, y, z).getMaterial();
			if (worldObj.getBlock(x, y - 1, z).isOpaqueCube() && !material.isLiquid() && material != Material.fire) {
				return Vec3.createVectorHelper(x + 0.5D, y, z + 0.5D);
			}
		}
		return null;
	}

	/**
	 * @return If others of its kind walk through the door right now, then it does not close it
	 */
	private boolean isDoorUsedByOthers(int x, int y, int z) {
		for (Object other : worldObj.getEntitiesWithinAABB(getClass(), boundingBox.expand(4, 4, 4))) {
			EntityAbstractPiglin piglin = (EntityAbstractPiglin) other;
			if (piglin != this && piglin.isEntityAlive() && piglin.getDistanceSq(x + 0.5D, y - 0.5D, z + 0.5D) < DOOR_DISTANCE * DOOR_DISTANCE && piglin.walksThrough(x, y, z)) {
				return true;
			}
		}
		return false;
	}

	private boolean walksThrough(int x, int y, int z) {
		PathEntity path = getNavigator().getPath();
		if (path == null || path.isFinished() || path.getCurrentPathIndex() < 1) {
			return false;
		}
		for (int i = path.getCurrentPathIndex() - 1; i <= path.getCurrentPathIndex(); i++) {
			PathPoint point = path.getPathPointFromIndex(i);
			if (point.xCoord == x && point.zCoord == z && Math.abs(point.yCoord - y) <= 1) {
				return true;
			}
		}
		return false;
	}

	/* Equipment */

	/**
	 * @return If it always takes this one instead of something that it does not like as much
	 */
	protected boolean isPreferred(ItemStack stack) {
		return false;
	}

	/**
	 * @return If it is a kind of weapon that it uses better than others
	 */
	protected boolean isPreferredWeapon(ItemStack stack) {
		return false;
	}

	protected boolean isBetterEquipment(ItemStack stack) {
		return isBetterEquipment(stack, getArmorPosition(stack));
	}

	private boolean isBetterEquipment(ItemStack stack, int slot) {
		ItemStack current = getEquipmentInSlot(slot);
		if (current == null) {
			return true;
		} else if (ModEnchantments.bindingCurse != null && EnchantmentHelper.getEnchantmentLevel(ModEnchantments.bindingCurse.effectId, current) > 0) {
			return false;
		} else if (isPreferred(stack) != isPreferred(current)) {
			return isPreferred(stack);
		}
		double difference;
		if (slot == 0) {
			if (isPreferredWeapon(stack) != isPreferredWeapon(current)) {
				return isPreferredWeapon(stack);
			}
			difference = PiglinItems.getWeaponDamage(stack) - PiglinItems.getWeaponDamage(current);
		} else {
			difference = getArmorPoints(stack) - getArmorPoints(current);
		}
		return difference == 0 ? isBetterVersion(stack, current) : difference > 0;
	}

	private static int getArmorPoints(ItemStack stack) {
		return stack.getItem() instanceof ItemArmor armor ? armor.damageReduceAmount : 0;
	}

	private static boolean isBetterVersion(ItemStack stack, ItemStack current) {
		int enchantments = EnchantmentHelper.getEnchantments(stack).size() - EnchantmentHelper.getEnchantments(current).size();
		if (enchantments != 0) {
			return enchantments > 0;
		}
		int damage = (stack.isItemStackDamageable() ? stack.getItemDamage() : 0) - (current.isItemStackDamageable() ? current.getItemDamage() : 0);
		return damage == 0 ? stack.hasDisplayName() && !current.hasDisplayName() : damage < 0;
	}

	/**
	 * Armor that is not better than what it wears goes into its hand if that is empty.
	 */
	protected boolean equipIfBetter(ItemStack stack) {
		int slot = getArmorPosition(stack);
		if (!isBetterEquipment(stack, slot)) {
			if (slot == 0 || getHeldItem() != null) {
				return false;
			}
			slot = 0;
		}
		ItemStack current = getEquipmentInSlot(slot);
		if (current != null && Math.max(rand.nextFloat() - 0.1F, 0) < equipmentDropChances[slot]) {
			entityDropItem(current, 0);
		}
		equip(slot, stack);
		return true;
	}

	protected void equip(int slot, ItemStack stack) {
		setCurrentItemOrArmor(slot, stack);
		equipmentDropChances[slot] = 2;
		func_110163_bv/*enablePersistence*/();
	}

	/* Drops */

	/**
	 * Babies drop their equipment too.
	 */
	@Override
	protected boolean func_146066_aG/*canDropLoot*/() {
		return true;
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
	}

	/* Sounds */

	protected void playSound(String sound) {
		if (sound != null) {
			playSound(sound, getSoundVolume(), getSoundPitch());
		}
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
}
