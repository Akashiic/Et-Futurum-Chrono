package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.api.AdvancementAPI;
import ganymedes01.etfuturum.entities.ai.EntityAICrossbowFight;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAIMoveAway;
import ganymedes01.etfuturum.entities.ai.EntityAISpearAttack;
import ganymedes01.etfuturum.entities.ai.NearbyBlocks;
import ganymedes01.etfuturum.items.ItemCrossbow;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Loves gold, gives items for it, and only leaves players alone that wear it.
 */
public class EntityPiglin extends EntityAbstractPiglin implements ICrossbowUser {

	private static final int BABY = NEXT_DATA_ID;
	private static final int OFFHAND = NEXT_DATA_ID + 1;

	private static final AttributeModifier BABY_SPEED = new AttributeModifier("Baby speed boost", 0.2D, 1).setSaved(false);

	private static final float BABY_CHANCE = 0.2F;
	private static final int SPEAR_CHANCE = 10;
	private static final float ARMOR_CHANCE = 0.1F;
	private static final float DANCE_CHANCE = 0.1F;
	private static final int INVENTORY_SIZE = 8;
	private static final int REPELLENT_RANGE = 8;
	private static final int REPELLENT_HEIGHT = 4;
	private static final int ZOMBIFIED_DISTANCE = 6;
	private static final int AVOID_DISTANCE = 12;
	private static final int ITEM_DISTANCE = 9;
	private static final int BACK_UP_DISTANCE = 5;
	private static final int CROSSBOW_DISTANCE = 8;
	private static final int JEALOUS_DISTANCE = 14;
	private static final int ADMIRE_TIME = 119;
	private static final int ADMIRING_DISABLED_TIME = 400;
	private static final int MAX_TIME_TO_REACH_ITEM = 200;
	private static final int EAT_COOLDOWN = 200;
	private static final int CELEBRATE_TIME = 300;
	private static final int BABY_FLEE_TIME = 100;
	private static final int TARGET_INTERVAL = 5;
	private static final int PICKUP_INTERVAL = 4;
	private static final int REPELLENT_INTERVAL = 2 * SENSE_INTERVAL;
	private static final byte OFFHAND_SWING_EVENT = 90;
	private static final int SWING_TICKS = 6;

	private enum Activity {
		ADMIRE, FIGHT, AVOID, CELEBRATE, RIDE, IDLE
	}

	private final ItemStack[] inventory = new ItemStack[INVENTORY_SIZE];
	private boolean cannotHunt;
	private Activity activity = Activity.IDLE;
	private boolean ignoresLoot;
	private boolean wasRemoved;
	private int chargeTicks;
	private int offhandSwingTicks;

	/* What it sees */
	private EntityLivingBase nemesis;
	private EntityLivingBase zombified;
	private EntityHoglin prey;
	private EntityHoglin babyHoglin;
	private EntityPlayer playerWithoutGold;
	private EntityPlayer playerWithLovedItem;
	private EntityItem wantedItem;
	private ChunkCoordinates repellent;
	private int visibleHoglins;
	private int visiblePiglins;

	/* What it remembers */
	private EntityLivingBase avoidTarget;
	private int avoidTime;
	private int admireTime;
	private int admiringDisabledTime;
	private int timeToReachItem;
	private int walkingToItemsDisabledTime;
	private int eatCooldown;
	private int huntCooldown;
	private ChunkCoordinates celebrateAt;
	private int celebrateTime;
	private EntityLiving rideTarget;
	private int rideTime;
	private int rideCooldown;

	public EntityPiglin(World world) {
		super(world);
		experienceValue = 5;
		setCanPickUpLoot(true);
		updateSize();
		huntCooldown = getRandomTime(30, 120);
		rideCooldown = getRandomTime(10, 40);
		tasks.addTask(1, new EntityAIMoveAway(this, 1, AVOID_DISTANCE) {
			@Override
			protected Vec3 getThreat() {
				return activity == Activity.AVOID && avoidTarget != null ? Vec3.createVectorHelper(avoidTarget.posX, avoidTarget.posY, avoidTarget.posZ) : null;
			}
		});
		tasks.addTask(2, new AdmireTask());
		if (ModItems.CROSSBOW.isEnabled()) {
			tasks.addTask(3, new EntityAICrossbowFight<>(this, 1) {
				@Override
				public boolean shouldExecute() {
					return activity == Activity.FIGHT && super.shouldExecute();
				}
			});
		}
		if (ModItems.GOLDEN_SPEAR.isEnabled()) {
			tasks.addTask(3, new EntityAISpearAttack(this, 1) {
				@Override
				public boolean shouldExecute() {
					return activity == Activity.FIGHT && super.shouldExecute();
				}
			});
		}
		tasks.addTask(3, new EntityAIMeleeAttack(this, 1) {
			@Override
			protected int getCheckInterval() {
				return 5;
			}

			@Override
			public boolean shouldExecute() {
				return activity == Activity.FIGHT && !hasCrossbow() && super.shouldExecute();
			}

			@Override
			public boolean continueExecuting() {
				return activity == Activity.FIGHT && !hasCrossbow() && super.continueExecuting();
			}
		});
		tasks.addTask(4, new EntityAIMoveAway(this, 1, REPELLENT_RANGE) {
			@Override
			protected Vec3 getThreat() {
				return repellent != null && (activity == Activity.IDLE || activity == Activity.CELEBRATE) ? Vec3.createVectorHelper(repellent.posX + 0.5D, repellent.posY, repellent.posZ + 0.5D) : null;
			}
		});
		tasks.addTask(5, new CelebrateTask());
		tasks.addTask(5, new MountTask());
		tasks.addTask(8, new WatchLovedItemTask());
		addIdleTasks(7, 9).add(2, () -> playerWithLovedItem == null && walkToLookTarget());
	}

	@Override
	protected boolean canWalkAround() {
		return activity == Activity.IDLE || activity == Activity.AVOID;
	}

	@Override
	protected boolean canLookAround() {
		return canWalkAround() || activity == Activity.CELEBRATE || activity == Activity.RIDE && ridingEntity != null;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(16);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.35D);
		getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(5);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(BABY, (byte) 0);
		dataWatcher.addObjectByDataType(OFFHAND, 5);
	}

	private int getRandomTime(int minSeconds, int maxSeconds) {
		return MathHelper.getRandomIntegerInRange(rand, minSeconds * 20, maxSeconds * 20);
	}

	@Override
	public boolean isChild() {
		return dataWatcher.getWatchableObjectByte(BABY) != 0;
	}

	public void setChild(boolean isBaby) {
		dataWatcher.updateObject(BABY, (byte) (isBaby ? 1 : 0));
		IAttributeInstance speed = getEntityAttribute(SharedMonsterAttributes.movementSpeed);
		speed.removeModifier(BABY_SPEED);
		if (isBaby) {
			speed.applyModifier(BABY_SPEED);
		}
		updateSize();
	}

	private void updateSize() {
		if (isChild()) {
			setSize(0.49F, 0.98F);
		} else {
			setSize(0.6F, 1.95F);
		}
	}

	@Override
	public void func_145781_i/*onDataChange*/(int id) {
		super.func_145781_i/*onDataChange*/(id);
		if (id == BABY && worldObj.isRemote) {
			updateSize();
		}
	}

	/**
	 * @return What it looks at while it admires it, which newer versions call the item in its off hand
	 */
	public ItemStack getOffhandItem() {
		return dataWatcher.getWatchableObjectItemStack(OFFHAND);
	}

	private void setOffhandItem(ItemStack stack) {
		dataWatcher.updateObject(OFFHAND, stack);
	}

	@Override
	public boolean canHunt() {
		return !cannotHunt;
	}

	@Override
	public boolean isChargingCrossbow() {
		return getPiglinFlag(CHARGING);
	}

	@Override
	public void setChargingCrossbow(boolean charging) {
		setPiglinFlag(CHARGING, charging);
	}

	@Override
	public float getCrossbowCharge(float partialTicks) {
		return hasCrossbow() ? Math.min(1, (chargeTicks + partialTicks) / ItemCrossbow.getChargeTicks(getHeldItem())) : 0;
	}

	@Override
	public void onCrossbowAttackPerformed() {
		entityAge = 0;
	}

	private boolean hasCrossbow() {
		return getHeldItem() != null && getHeldItem().getItem() instanceof ItemCrossbow;
	}

	/**
	 * @return How far the arm that throws items has moved, 0 to 1
	 */
	public float getOffhandSwing(float partialTicks) {
		return offhandSwingTicks == 0 ? 0 : MathHelper.clamp_float((SWING_TICKS - offhandSwingTicks + partialTicks) / SWING_TICKS, 0, 1);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handleHealthUpdate(byte event) {
		if (event == OFFHAND_SWING_EVENT) {
			offhandSwingTicks = SWING_TICKS;
		} else {
			super.handleHealthUpdate(event);
		}
	}

	public boolean isDancing() {
		return getPiglinFlag(DANCING);
	}

	@Override
	public ArmPose getArmPose() {
		if (isDancing()) {
			return ArmPose.DANCING;
		} else if (PiglinItems.isLoved(getOffhandItem())) {
			return ArmPose.ADMIRING_ITEM;
		} else if (isAggressive() && isMeleeWeapon(getHeldItem())) {
			return ArmPose.ATTACKING_WITH_MELEE_WEAPON;
		} else if (isChargingCrossbow()) {
			return ArmPose.CROSSBOW_CHARGE;
		}
		return hasCrossbow() && ItemCrossbow.isCharged(getHeldItem()) ? ArmPose.CROSSBOW_HOLD : ArmPose.DEFAULT;
	}

	/* Saving */

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setBoolean("IsBaby", isChild());
		nbt.setBoolean("CannotHunt", cannotHunt);
		nbt.setInteger("HuntCooldown", huntCooldown);
		nbt.setInteger("AdmireTime", admireTime);
		nbt.setInteger("AdmiringDisabledTime", admiringDisabledTime);
		if (getOffhandItem() != null) {
			nbt.setTag("OffhandItem", getOffhandItem().writeToNBT(new NBTTagCompound()));
		}
		NBTTagList items = new NBTTagList();
		for (ItemStack stack : inventory) {
			if (stack != null) {
				items.appendTag(stack.writeToNBT(new NBTTagCompound()));
			}
		}
		nbt.setTag("Inventory", items);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		if (!nbt.hasKey("CanPickUpLoot")) {
			setCanPickUpLoot(true);
		}
		setChild(nbt.getBoolean("IsBaby"));
		cannotHunt = nbt.getBoolean("CannotHunt");
		if (nbt.hasKey("HuntCooldown")) {
			huntCooldown = nbt.getInteger("HuntCooldown");
		}
		admireTime = nbt.getInteger("AdmireTime");
		admiringDisabledTime = nbt.getInteger("AdmiringDisabledTime");
		setOffhandItem(ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("OffhandItem")));
		NBTTagList items = nbt.getTagList("Inventory", 10);
		for (int i = 0; i < inventory.length; i++) {
			inventory[i] = i < items.tagCount() ? ItemStack.loadItemStackFromNBT(items.getCompoundTagAt(i)) : null;
		}
	}

	/* Spawning */

	@Override
	public boolean getCanSpawnHere() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY);
		int z = MathHelper.floor_double(posZ);
		return !PiglinItems.isNetherWartBlock(worldObj, x, y - 1, z) && worldObj.difficultySetting != EnumDifficulty.PEACEFUL
				&& worldObj.checkNoEntityCollision(boundingBox) && worldObj.getCollidingBoundingBoxes(this, boundingBox).isEmpty() && !worldObj.isAnyLiquid(boundingBox);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		data = super.onSpawnWithEgg(data);
		if (rand.nextFloat() < BABY_CHANCE) {
			setChild(true);
		} else {
			addRandomArmor();
		}
		enchantEquipment();
		return data;
	}

	@Override
	protected void addRandomArmor() {
		setCurrentItemOrArmor(0, ModItems.CROSSBOW.isEnabled() && rand.nextBoolean() ? ModItems.CROSSBOW.newItemStack()
				: ModItems.GOLDEN_SPEAR.isEnabled() && rand.nextInt(SPEAR_CHANCE) == 0 ? ModItems.GOLDEN_SPEAR.newItemStack() : new ItemStack(Items.golden_sword));
		Item[] armor = {Items.golden_boots, Items.golden_leggings, Items.golden_chestplate, Items.golden_helmet};
		for (int i = 0; i < armor.length; i++) {
			if (rand.nextFloat() < ARMOR_CHANCE) {
				setCurrentItemOrArmor(i + 1, new ItemStack(armor[i]));
			}
		}
	}

	/* Ticks */

	/**
	 * Unlike other monsters, it does not disappear in peaceful.
	 */
	@Override
	public void onUpdate() {
		wasRemoved = isDead;
		super.onUpdate();
		if (isDead && !wasRemoved && worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
			isDead = false;
		}
	}

	@Override
	public void onLivingUpdate() {
		//It picks up items in its own way
		ignoresLoot = true;
		super.onLivingUpdate();
		ignoresLoot = false;
		if (worldObj.isRemote) {
			chargeTicks = isChargingCrossbow() ? chargeTicks + 1 : 0;
			offhandSwingTicks = Math.max(0, offhandSwingTicks - 1);
		} else if (isEntityAlive() && (ticksExisted + getEntityId()) % PICKUP_INTERVAL == 0 && canPickUpLoot() && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			pickUpItems();
		}
		wasRemoved = isDead;
	}

	@Override
	protected void updateAITasks() {
		updateTimers();
		EntityLivingBase oldTarget = getAttackTarget();
		if (oldTarget != null && hasDied(oldTarget)) {
			celebrate(oldTarget);
		} else if (oldTarget != null && !oldTarget.isEntityAlive()) {
			changeTarget(null);
		}
		boolean looksAround = isTimeToLookAround();
		if (looksAround) {
			lookAround();
		}
		updateFears();
		updateAdmiring();
		if (isNearZombified()) {
			changeTarget(null);
		} else if ((ticksExisted + getEntityId()) % TARGET_INTERVAL == 0 && (activity == Activity.IDLE || activity == Activity.CELEBRATE || activity == Activity.FIGHT)) {
			changeTarget(isAdult() ? findTarget() : null);
		}
		if (activity == Activity.IDLE) {
			if (looksAround) {
				startHunting();
			}
			startRiding();
		}
		updateRiding();
		updateActivity();
		super.updateAITasks();
		if (activity == Activity.FIGHT) {
			backUpIfTooClose();
		}
	}

	private void updateTimers() {
		admireTime = Math.max(0, admireTime - 1);
		admiringDisabledTime = Math.max(0, admiringDisabledTime - 1);
		walkingToItemsDisabledTime = Math.max(0, walkingToItemsDisabledTime - 1);
		eatCooldown = Math.max(0, eatCooldown - 1);
		huntCooldown = Math.max(0, huntCooldown - 1);
		if (celebrateTime > 0 && --celebrateTime == 0) {
			stopCelebrating();
		}
	}

	private void updateActivity() {
		Activity oldActivity = activity;
		if (admireTime > 0) {
			activity = Activity.ADMIRE;
		} else if (getAttackTarget() != null) {
			activity = Activity.FIGHT;
		} else if (avoidTarget != null) {
			activity = Activity.AVOID;
		} else if (celebrateAt != null) {
			activity = Activity.CELEBRATE;
		} else {
			activity = rideTarget != null ? Activity.RIDE : Activity.IDLE;
		}
		if (activity != oldActivity) {
			playSound(getActivitySound());
		}
		setAggressive(getAttackTarget() != null);
	}

	/* Senses */

	@Override
	protected boolean isInteresting(Entity other) {
		return super.isInteresting(other) || isZombified(other) || other instanceof EntityHoglin || other instanceof EntityAbstractPiglin;
	}

	private static boolean isZombified(Entity entity) {
		return entity instanceof EntityPigZombie || entity instanceof EntityZoglin;
	}

	private void lookAround() {
		nemesis = null;
		zombified = null;
		prey = null;
		babyHoglin = null;
		nearestPlayer = null;
		playerWithoutGold = null;
		playerWithLovedItem = null;
		visibleHoglins = 0;
		visiblePiglins = 0;
		for (EntityLivingBase other : getVisibleEntities()) {
			if (other instanceof EntityPlayer player) {
				if (isAttackable(player)) {
					nearestPlayer = (EntityPlayer) getNearer(nearestPlayer, player);
					if (!PiglinItems.isWearingGold(player)) {
						playerWithoutGold = (EntityPlayer) getNearer(playerWithoutGold, player);
					}
				}
				if (PiglinItems.isLoved(player.getHeldItem())) {
					playerWithLovedItem = (EntityPlayer) getNearer(playerWithLovedItem, player);
				}
			} else if (other instanceof EntityHoglin hoglin) {
				if (hoglin.isChild()) {
					babyHoglin = (EntityHoglin) getNearer(babyHoglin, hoglin);
				} else {
					visibleHoglins++;
					if (hoglin.canBeHunted()) {
						prey = (EntityHoglin) getNearer(prey, hoglin);
					}
				}
			} else if (other instanceof EntityAbstractPiglin piglin) {
				if (piglin.isAdult()) {
					visiblePiglins++;
				}
			} else if (isZombified(other)) {
				zombified = getNearer(zombified, other);
			} else if (isNemesis(other)) {
				nemesis = getNearer(nemesis, other);
			}
		}
		if ((ticksExisted + getEntityId()) % REPELLENT_INTERVAL == 0) {
			repellent = NearbyBlocks.findNearest(this, REPELLENT_RANGE, REPELLENT_HEIGHT, PiglinItems::isRepellent);
		}
		wantedItem = super.canPickUpLoot() && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing") ? findWantedItem() : null;
	}

	@SuppressWarnings("unchecked")
	private EntityItem findWantedItem() {
		EntityItem nearest = null;
		double nearestDistance = ITEM_DISTANCE * ITEM_DISTANCE;
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(ITEM_DISTANCE, ITEM_DISTANCE, ITEM_DISTANCE))) {
			double distance = getDistanceSqToEntity(item);
			if (distance < nearestDistance && item.isEntityAlive() && wantsToPickUp(item.getEntityItem()) && canEntityBeSeen(item)) {
				nearest = item;
				nearestDistance = distance;
			}
		}
		return nearest;
	}

	/* Fears */

	private boolean isNearZombified() {
		return zombified != null && zombified.isEntityAlive() && getDistanceSqToEntity(zombified) < ZOMBIFIED_DISTANCE * ZOMBIFIED_DISTANCE;
	}

	private boolean isOutnumbered() {
		return visibleHoglins > visiblePiglins + 1;
	}

	private void updateFears() {
		if (avoidTarget != null) {
			if (--avoidTime <= 0 || !avoidTarget.isEntityAlive() || avoidTarget instanceof EntityHoglin && !isOutnumbered()
					|| isZombified(avoidTarget) && avoidTarget != zombified) {
				avoidTarget = null;
			}
		} else if (isNearZombified()) {
			avoid(zombified, getRandomTime(5, 7));
		} else if (isChild() && nemesis != null && nemesis.isEntityAlive()) {
			avoid(nemesis, getRandomTime(5, 7));
		}
	}

	private void avoid(EntityLivingBase target, int time) {
		avoidTarget = target;
		avoidTime = time;
	}

	private void retreatFromNearest(EntityLivingBase target) {
		avoid(getNearer(getAttackTarget(), getNearer(avoidTarget, target)), getRandomTime(5, 20));
		calmDown();
		changeTarget(null);
		getNavigator().clearPathEntity();
		stopHunting();
	}

	/* Fighting */

	private void changeTarget(EntityLivingBase target) {
		if (getAttackTarget() != target) {
			setAttackTarget(target);
		}
	}

	private EntityLivingBase findTarget() {
		if (getAngerTarget() != null) {
			return getAngerTarget();
		} else if (nemesis != null && isAttackable(nemesis)) {
			return nemesis;
		}
		return playerWithoutGold != null && isAttackable(playerWithoutGold) && !PiglinItems.isWearingGold(playerWithoutGold) ? playerWithoutGold : null;
	}

	@Override
	public void setAngryAt(EntityLivingBase target) {
		super.setAngryAt(target);
		if (target instanceof EntityHoglin && canHunt()) {
			stopHunting();
		}
	}

	/**
	 * Makes piglins angry at a player that takes their gold.
	 *
	 * @param onlyIfSeen If it only bothers those who see it
	 */
	@SuppressWarnings("unchecked")
	public static void angerNearby(EntityPlayer player, boolean onlyIfSeen) {
		List<EntityPiglin> piglins = player.worldObj.getEntitiesWithinAABB(EntityPiglin.class, player.boundingBox.expand(SENSE_RANGE, SENSE_RANGE, SENSE_RANGE));
		for (EntityPiglin piglin : piglins) {
			if (piglin.activity == Activity.IDLE && (!onlyIfSeen || piglin.canEntityBeSeen(player))) {
				if (hasUniversalAnger(player.worldObj)) {
					piglin.setAngryAtNearestPlayer(player);
				} else {
					piglin.setAngryAt(player);
				}
			}
		}
	}

	@Override
	protected void onHurtBy(EntityLivingBase attacker) {
		if (attacker instanceof EntityPiglin) {
			return;
		}
		if (getOffhandItem() != null) {
			stopHoldingItem(false);
		}
		stopCelebrating();
		admireTime = 0;
		if (attacker instanceof EntityPlayer) {
			admiringDisabledTime = ADMIRING_DISABLED_TIME;
		}
		if (avoidTarget != null && avoidTarget.getClass() != attacker.getClass()) {
			avoidTarget = null;
		}
		if (isChild()) {
			avoid(attacker, BABY_FLEE_TIME);
			if (isAttackable(attacker)) {
				callOthers(attacker);
			}
		} else if (attacker instanceof EntityHoglin && isOutnumbered()) {
			retreatFromNearest(attacker);
			for (EntityAbstractPiglin other : getNearbyAdults()) {
				if (other instanceof EntityPiglin piglin && canEntityBeSeen(piglin)) {
					piglin.retreatFromNearest(attacker);
				}
			}
		} else if (activity != Activity.AVOID) {
			retaliate(attacker);
		}
	}

	/**
	 * Keeps its distance while it shoots.
	 */
	private void backUpIfTooClose() {
		EntityLivingBase target = getAttackTarget();
		if (target != null && hasCrossbow() && getDistanceSqToEntity(target) < BACK_UP_DISTANCE * BACK_UP_DISTANCE && getEntitySenses().canSee(target)) {
			getNavigator().clearPathEntity();
			rotationYaw = rotationYawHead;
			float speed = (float) getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 0.75F;
			setAIMoveSpeed(speed);
			setMoveForward(-speed);
		}
	}

	@Override
	protected boolean canReach(EntityLivingBase target) {
		return hasCrossbow() && getDistanceSqToEntity(target) < CROSSBOW_DISTANCE * CROSSBOW_DISTANCE && getEntitySenses().canSee(target) || super.canReach(target);
	}

	/* Hunting */

	private void stopHunting() {
		huntCooldown = getRandomTime(30, 120);
	}

	private void startHunting() {
		if (huntCooldown > 0 || cannotHunt || isChild() || getAngryAt() != null || prey == null || !prey.isEntityAlive() || !prey.canBeHunted()) {
			return;
		}
		List<EntityPiglin> others = new ArrayList<>();
		for (EntityAbstractPiglin other : getNearbyAdults()) {
			if (other instanceof EntityPiglin piglin && canEntityBeSeen(piglin)) {
				if (piglin.huntCooldown > 0) {
					return;
				}
				others.add(piglin);
			}
		}
		setAngryAt(prey);
		callOthers(prey);
		others.forEach(EntityPiglin::stopHunting);
	}

	private void celebrate(EntityLivingBase victim) {
		celebrateAt = new ChunkCoordinates(MathHelper.floor_double(victim.posX), MathHelper.floor_double(victim.posY), MathHelper.floor_double(victim.posZ));
		celebrateTime = CELEBRATE_TIME;
		//All of them have to make the same decision
		if (victim instanceof EntityHoglin && new Random(victim.getEntityId() * 0x9E3779B97F4A7C15L).nextFloat() < DANCE_CHANCE) {
			setPiglinFlag(DANCING, true);
		}
		if (isForgiven(victim)) {
			calmDown();
		}
		changeTarget(null);
	}

	private void stopCelebrating() {
		celebrateAt = null;
		celebrateTime = 0;
		setPiglinFlag(DANCING, false);
	}

	/* Riding */

	private void startRiding() {
		if (isChild() && --rideCooldown <= 0) {
			rideCooldown = getRandomTime(10, 40);
			if (babyHoglin != null && babyHoglin.isEntityAlive() && babyHoglin.isChild()) {
				rideTarget = babyHoglin;
				rideTime = getRandomTime(10, 30);
			}
		}
	}

	private void updateRiding() {
		if (rideTarget != null && (--rideTime <= 0 || !rideTarget.isEntityAlive() || !rideTarget.isChild() || hurtTime > 0 || rideTarget.hurtTime > 0
				|| ridingEntity == null && getDistanceSqToEntity(rideTarget) > REPELLENT_RANGE * REPELLENT_RANGE
				|| ridingEntity instanceof EntityPiglin && ridingEntity.ridingEntity == null)) {
			rideTarget = null;
		}
		if (rideTarget == null && isChild() && (ridingEntity instanceof EntityPiglin || ridingEntity instanceof EntityHoglin) && ((EntityLiving) ridingEntity).isChild()) {
			mountEntity(null);
		}
	}

	/**
	 * Up to three of them can sit on top of each other.
	 */
	private void mountTopOf(Entity mount) {
		for (int i = 0; i < 2 && mount.riddenByEntity != null; i++) {
			mount = mount.riddenByEntity;
		}
		if (mount != this && mount.riddenByEntity == null) {
			mountEntity(mount);
		}
	}

	/* Items */

	@Override
	public boolean canPickUpLoot() {
		return !ignoresLoot && super.canPickUpLoot();
	}

	private boolean isHoldingLovedItem() {
		return PiglinItems.isLoved(getOffhandItem());
	}

	private boolean wantsToPickUp(ItemStack stack) {
		if (stack == null || stack.getItem() == null || isChild() && stack.getItem() == Items.leather || PiglinItems.isRepellent(stack)
				|| admiringDisabledTime > 0 && getAttackTarget() != null) {
			return false;
		} else if (PiglinItems.isCurrency(stack)) {
			return !isHoldingLovedItem();
		} else if (stack.getItem() == Items.gold_nugget) {
			return addToInventory(stack, true) < stack.stackSize;
		} else if (PiglinItems.isFood(stack)) {
			return eatCooldown == 0 && addToInventory(stack, true) < stack.stackSize;
		} else if (PiglinItems.isLoved(stack)) {
			return !isHoldingLovedItem() && addToInventory(stack, true) < stack.stackSize;
		}
		return isBetterEquipment(stack);
	}

	@SuppressWarnings("unchecked")
	private void pickUpItems() {
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 0, 1))) {
			if (item.isEntityAlive() && item.delayBeforeCanPickup <= 0 && wantsToPickUp(item.getEntityItem())) {
				pickUp(item);
			}
		}
	}

	private void pickUp(EntityItem item) {
		getNavigator().clearPathEntity();
		ItemStack stack = item.getEntityItem();
		int count = stack.getItem() == Items.gold_nugget ? stack.stackSize : 1;
		onItemPickup(item, count);
		ItemStack taken = stack.splitStack(count);
		if (stack.stackSize <= 0) {
			item.setDead();
		} else {
			item.setEntityItemStack(stack);
		}
		if (PiglinItems.isLoved(taken)) {
			timeToReachItem = 0;
			if (item.func_145800_j/*getThrower*/() != null) {
				awardDistraction(worldObj.getPlayerEntityByName(item.func_145800_j/*getThrower*/()));
			}
			admire(taken);
		} else if (PiglinItems.isFood(taken) && eatCooldown == 0) {
			eatCooldown = EAT_COOLDOWN;
		} else if (!equipIfBetter(taken)) {
			putInInventory(taken);
		}
	}

	private void awardDistraction(EntityPlayer player) {
		if (player != null && isAdult() && !PiglinItems.isWearingGold(player)) {
			AdvancementAPI.award(player, "distract_piglin");
		}
	}

	@Override
	protected boolean isPreferred(ItemStack stack) {
		return PiglinItems.isLoved(stack) || isPreferredWeapon(stack);
	}

	@Override
	protected boolean isPreferredWeapon(ItemStack stack) {
		return isAdult() && (stack.getItem() instanceof ItemCrossbow || ModItems.GOLDEN_SPEAR.isEnabled() && stack.getItem() == ModItems.GOLDEN_SPEAR.get());
	}

	/**
	 * @param simulate If nothing should change
	 * @return How many of them do not fit in
	 */
	private int addToInventory(ItemStack stack, boolean simulate) {
		int count = stack.stackSize;
		for (int pass = 0; pass < 2; pass++) {
			for (int i = 0; i < inventory.length && count > 0; i++) {
				ItemStack slot = inventory[i];
				if (pass == 0 && slot != null && slot.isItemEqual(stack) && ItemStack.areItemStackTagsEqual(slot, stack)) {
					int moved = Math.min(count, slot.getMaxStackSize() - slot.stackSize);
					if (moved > 0) {
						count -= moved;
						slot.stackSize += simulate ? 0 : moved;
					}
				} else if (pass == 1 && slot == null) {
					if (!simulate) {
						inventory[i] = stack.copy();
						inventory[i].stackSize = count;
					}
					count = 0;
				}
			}
		}
		return count;
	}

	private void putInInventory(ItemStack stack) {
		int rest = addToInventory(stack, false);
		if (rest > 0) {
			ItemStack thrown = stack.copy();
			thrown.stackSize = rest;
			throwItem(thrown, null);
		}
	}

	/**
	 * Unlike that of other monsters, its equipment doesn't give more.
	 */
	@Override
	protected int getExperiencePoints(EntityPlayer player) {
		return experienceValue;
	}

	private void dropInventory() {
		for (int i = 0; i < inventory.length; i++) {
			if (inventory[i] != null) {
				entityDropItem(inventory[i], 0);
				inventory[i] = null;
			}
		}
	}

	/**
	 * @param player The one to throw it to, or null if it doesn't matter where it goes
	 */
	private void throwItem(ItemStack stack, EntityPlayer player) {
		worldObj.setEntityState(this, OFFHAND_SWING_EVENT);
		Vec3 target = player == null ? findLand(4, 2) : Vec3.createVectorHelper(player.posX, player.boundingBox.minY, player.posZ);
		if (target == null) {
			target = Vec3.createVectorHelper(posX, posY, posZ);
		}
		double y = posY + getEyeHeight() - 0.3D;
		EntityItem item = new EntityItem(worldObj, posX, y, posZ, stack);
		Vec3 motion = Vec3.createVectorHelper(target.xCoord - posX, target.yCoord + 1 - posY, target.zCoord - posZ).normalize();
		item.motionX = motion.xCoord * 0.3D;
		item.motionY = motion.yCoord * 0.3D;
		item.motionZ = motion.zCoord * 0.3D;
		item.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(item);
	}

	private EntityPlayer getVisiblePlayer() {
		EntityPlayer player = worldObj.getClosestPlayerToEntity(this, SENSE_RANGE);
		return player != null && canEntityBeSeen(player) ? player : null;
	}

	/* Admiring */

	private void updateAdmiring() {
		if (admireTime == 0 && getOffhandItem() != null) {
			stopHoldingItem(true);
		}
		boolean seesItem = wantedItem != null && wantedItem.isEntityAlive() && getDistanceSqToEntity(wantedItem) < ITEM_DISTANCE * ITEM_DISTANCE;
		if (admireTime == 0) {
			if (seesItem && admiringDisabledTime == 0 && walkingToItemsDisabledTime == 0 && PiglinItems.isLoved(wantedItem.getEntityItem())) {
				admireTime = ADMIRE_TIME;
			}
		} else if (!isHoldingLovedItem()) {
			if (!seesItem) {
				admireTime = 0;
			} else if (++timeToReachItem > MAX_TIME_TO_REACH_ITEM) {
				admireTime = 0;
				timeToReachItem = 0;
				walkingToItemsDisabledTime = MAX_TIME_TO_REACH_ITEM;
			}
		}
	}

	private void admire(ItemStack stack) {
		if (getOffhandItem() != null) {
			entityDropItem(getOffhandItem(), 0);
		}
		setOffhandItem(stack);
		if (!PiglinItems.isCurrency(stack)) {
			func_110163_bv/*enablePersistence*/();
		}
		admireTime = ADMIRE_TIME;
	}

	/**
	 * @param canBarter If it gives something for the gold. Otherwise, the gold is lost.
	 */
	private void stopHoldingItem(boolean canBarter) {
		ItemStack stack = getOffhandItem();
		setOffhandItem(null);
		if (isAdult()) {
			if (!PiglinItems.isCurrency(stack)) {
				if (!equipIfBetter(stack)) {
					putInInventory(stack);
				}
			} else if (canBarter) {
				ItemStack barter = PiglinItems.getBarter(rand);
				if (barter != null) {
					throwItem(barter, getVisiblePlayer());
				}
			}
		} else if (!equipIfBetter(stack)) {
			ItemStack held = getHeldItem();
			if (PiglinItems.isLoved(held)) {
				putInInventory(held);
			} else if (held != null) {
				throwItem(held, getVisiblePlayer());
			}
			equip(0, stack);
		}
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (isChild() || !PiglinItems.isCurrency(held) || isHoldingLovedItem()) {
			return super.interact(player);
		}
		if (!worldObj.isRemote) {
			if (admiringDisabledTime > 0 || admireTime > 0) {
				return super.interact(player);
			}
			ItemStack taken = held.copy();
			taken.stackSize = 1;
			awardDistraction(player);
			admire(taken);
			getNavigator().clearPathEntity();
			if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
				player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
			}
		}
		return true;
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		super.dropEquipment(hitByPlayer, looting);
		if (getOffhandItem() != null) {
			entityDropItem(getOffhandItem(), 0);
			setOffhandItem(null);
		}
		dropInventory();
	}

	@Override
	protected void convert() {
		if (getOffhandItem() != null) {
			entityDropItem(getOffhandItem(), 0);
			setOffhandItem(null);
		}
		dropInventory();
		super.convert();
	}

	/* Sounds */

	@Override
	protected String getSound(String sound) {
		return Reference.MCAssetVer + ":entity.piglin." + sound;
	}

	private String getActivitySound() {
		if (activity == Activity.FIGHT) {
			return getSound("angry");
		} else if (isConverting() || activity == Activity.AVOID && avoidTarget != null && getDistanceSqToEntity(avoidTarget) < AVOID_DISTANCE * AVOID_DISTANCE) {
			return getSound("retreat");
		} else if (activity == Activity.ADMIRE) {
			return getSound("admiring_item");
		} else if (activity == Activity.CELEBRATE) {
			return getSound("celebrate");
		} else if (playerWithLovedItem != null) {
			return getSound("jealous");
		}
		return getSound(repellent != null ? "retreat" : "ambient");
	}

	@Override
	protected String getLivingSound() {
		return activity == Activity.IDLE ? getActivitySound() : null;
	}

	/* Tasks */

	/**
	 * Walks to gold, and stands still while it looks at what it has.
	 */
	private class AdmireTask extends EntityAIBase {

		private int pathDelay;

		private AdmireTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return activity == Activity.ADMIRE;
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
			pathDelay = 0;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			if (isHoldingLovedItem() || wantedItem == null) {
				getNavigator().clearPathEntity();
				return;
			}
			getLookHelper().setLookPositionWithEntity(wantedItem, 30, 30);
			if (--pathDelay <= 0) {
				pathDelay = 10;
				getNavigator().tryMoveToEntityLiving(wantedItem, 1);
			}
		}
	}

	/**
	 * Goes to where the victim has died and stays around there.
	 */
	private class CelebrateTask extends EntityAIBase {

		private int delay;

		private CelebrateTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return activity == Activity.CELEBRATE && celebrateAt != null;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			if (--delay > 0 || celebrateAt == null) {
				return;
			}
			delay = 10 + rand.nextInt(10);
			int distance = isDancing() ? 4 : 2;
			if (getDistanceSq(celebrateAt.posX + 0.5D, celebrateAt.posY, celebrateAt.posZ + 0.5D) > distance * distance) {
				getNavigator().tryMoveToXYZ(celebrateAt.posX + 0.5D, celebrateAt.posY, celebrateAt.posZ + 0.5D, isDancing() ? IDLE_SPEED : 1);
			} else if (rand.nextInt(3) == 0) {
				stroll(2, 1);
			}
		}
	}

	private class MountTask extends EntityAIBase {

		private MountTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return activity == Activity.RIDE && rideTarget != null && ridingEntity == null;
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			if (rideTarget == null) {
				return;
			}
			if (boundingBox.expand(0.5D, 0.5D, 0.5D).intersectsWith(rideTarget.boundingBox)) {
				mountTopOf(rideTarget);
			} else if (getNavigator().noPath() || ticksExisted % 10 == 0) {
				getNavigator().tryMoveToEntityLiving(rideTarget, 0.8D);
			}
		}
	}

	private class WatchLovedItemTask extends EntityAIBase {

		private WatchLovedItemTask() {
			setMutexBits(2);
		}

		@Override
		public boolean shouldExecute() {
			return playerWithLovedItem != null && playerWithLovedItem.isEntityAlive() && getDistanceSqToEntity(playerWithLovedItem) < JEALOUS_DISTANCE * JEALOUS_DISTANCE;
		}

		@Override
		public void updateTask() {
			getLookHelper().setLookPosition(playerWithLovedItem.posX, playerWithLovedItem.posY + playerWithLovedItem.getEyeHeight(), playerWithLovedItem.posZ, 10, getVerticalFaceSpeed());
		}
	}
}
