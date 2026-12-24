package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.entities.ai.EntityAICustomAvoidEntity;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public class EntityPanda extends EntityAnimal {

	private static final int FLAGS = 16;
	private static final int GENES = 17;
	private static final int FLAG_SCARED = 1;
	private static final int FLAG_SNEEZING = 2;
	private static final int FLAG_ROLLING = 4;
	private static final int FLAG_SITTING = 8;
	private static final int FLAG_ON_BACK = 16;
	private static final int FLAG_UNHAPPY = 32;
	private static final int FLAG_EATING = 64;

	private static final int UNHAPPY_TICKS = 32;
	private static final int SNEEZE_TICKS = 20;
	private static final int SLIME_BALL_CHANCE = 700;
	private static final int ROLL_TICKS = 32;
	private static final double ROLL_HOP = 0.27D;
	private static final int EAT_SOUND_INTERVAL = 5;
	private static final int PICK_UP_INTERVAL = 5;
	private static final int MUTATION_CHANCE = 32;
	private static final float BABY_CHANCE = 0.2F;

	private int unhappyTicks;
	private int sneezeTicks;
	private int rollTicks;
	private int eatTicks;
	private double rollX;
	private double rollZ;
	private final Transition sitting = new Transition();
	private final Transition onBack = new Transition();
	private final Transition rolling = new Transition();

	public EntityPanda(World world) {
		super(world);
		setSize(1.3F, 1.25F);
		moveHelper = new PandaMoveHelper();
		getNavigator().setAvoidsWater(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(2, new PanicTask());
		tasks.addTask(2, new BreedTask());
		tasks.addTask(3, new AttackTask());
		tasks.addTask(4, new EntityAITemptWith(this, 1, this::isBreedingItem));
		tasks.addTask(6, new AvoidTask(EntityPlayer.class, 8));
		tasks.addTask(6, new AvoidTask(EntityMob.class, 4));
		tasks.addTask(7, new SitTask());
		tasks.addTask(8, new LieOnBackTask());
		tasks.addTask(8, new SneezeTask());
		tasks.addTask(9, new WatchPlayerTask());
		tasks.addTask(10, new EntityAILookIdle(this));
		tasks.addTask(12, new RollTask());
		tasks.addTask(13, new EntityAIFollowParent(this, 1.25D));
		tasks.addTask(14, new EntityAIWander(this, 1));
		targetTasks.addTask(1, new HurtByTargetTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(6);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15D);
	}

	/**
	 * Weak pandas have less health and lazy ones are slower. Call it when the genes of a new panda are set.
	 */
	private void setAttributesFromGenes() {
		if (getVariant() == Gene.WEAK) {
			getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10);
			setHealth(Math.min(getHealth(), getMaxHealth()));
		} else if (getVariant() == Gene.LAZY) {
			getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.07D);
		}
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) 0);
		dataWatcher.addObject(GENES, (byte) 0);
	}

	private boolean getMobFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setMobFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	/* Genes */

	public Gene getMainGene() {
		return Gene.byId(dataWatcher.getWatchableObjectByte(GENES) & 7);
	}

	public Gene getHiddenGene() {
		return Gene.byId(dataWatcher.getWatchableObjectByte(GENES) >> 3 & 7);
	}

	public void setGenes(Gene main, Gene hidden) {
		dataWatcher.updateObject(GENES, (byte) (main.ordinal() | hidden.ordinal() << 3));
	}

	/**
	 * @return The personality that the genes lead to
	 */
	public Gene getVariant() {
		Gene main = getMainGene();
		return main.recessive && main != getHiddenGene() ? Gene.NORMAL : main;
	}

	private void inheritGenes(EntityPanda parent1, EntityPanda parent2) {
		boolean swap = rand.nextBoolean();
		Gene main = (swap ? parent2 : parent1).getRandomGene(rand);
		Gene hidden = (swap ? parent1 : parent2).getRandomGene(rand);
		if (rand.nextInt(MUTATION_CHANCE) == 0) {
			main = Gene.getRandom(rand);
		}
		if (rand.nextInt(MUTATION_CHANCE) == 0) {
			hidden = Gene.getRandom(rand);
		}
		setGenes(main, hidden);
	}

	private Gene getRandomGene(Random random) {
		return random.nextBoolean() ? getMainGene() : getHiddenGene();
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		EntityPanda child = new EntityPanda(worldObj);
		child.inheritGenes(this, parent instanceof EntityPanda panda ? panda : this);
		child.setAttributesFromGenes();
		return child;
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		setGenes(Gene.getRandom(rand), Gene.getRandom(rand));
		setAttributesFromGenes();
		return AgeableGroupData.join(this, super.onSpawnWithEgg(data), BABY_CHANCE);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setString("MainGene", getMainGene().getName());
		nbt.setString("HiddenGene", getHiddenGene().getName());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		setGenes(Gene.byName(nbt.getString("MainGene")), Gene.byName(nbt.getString("HiddenGene")));
		if (!nbt.hasKey("Attributes")) {
			setAttributesFromGenes();
		}
	}

	/* State */

	public boolean isScared() {
		return getMobFlag(FLAG_SCARED);
	}

	public boolean isSneezing() {
		return getMobFlag(FLAG_SNEEZING);
	}

	public int getSneezeTicks() {
		return sneezeTicks;
	}

	public boolean isRolling() {
		return getMobFlag(FLAG_ROLLING);
	}

	public int getRollTicks() {
		return rollTicks;
	}

	public boolean isSitting() {
		return getMobFlag(FLAG_SITTING);
	}

	private void setSitting(boolean value) {
		setMobFlag(FLAG_SITTING, value);
	}

	public boolean isOnBack() {
		return getMobFlag(FLAG_ON_BACK);
	}

	public boolean isUnhappy() {
		return getMobFlag(FLAG_UNHAPPY);
	}

	@Override
	public boolean isEating() {
		return getMobFlag(FLAG_EATING);
	}

	@Override
	public void setEating(boolean value) {
		eatTicks = value ? 1 : 0;
		setMobFlag(FLAG_EATING, value);
	}

	public float getSittingAmount(float partialTicks) {
		return sitting.get(partialTicks);
	}

	public float getOnBackAmount(float partialTicks) {
		return onBack.get(partialTicks);
	}

	public float getRollingAmount(float partialTicks) {
		return rolling.get(partialTicks);
	}

	private boolean canPerformAction() {
		return !isOnBack() && !isScared() && !isEating() && !isRolling() && !isSitting();
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			updateAnimations();
			return;
		}
		if (!isEntityAlive()) {
			return;
		}
		if (getVariant() == Gene.WORRIED) {
			setMobFlag(FLAG_SCARED, worldObj.isThundering());
			if (isScared() && !isInWater()) {
				setSitting(true);
				setEating(false);
			} else if (!isEating() && getHeldItem() == null) {
				setSitting(false);
			}
		}
		if (unhappyTicks > 0) {
			if (unhappyTicks == 29 || unhappyTicks == 14) {
				playSound(getSound("cant_breed"), 1, 1);
			}
			unhappyTicks--;
			setMobFlag(FLAG_UNHAPPY, unhappyTicks > 0);
		}
		if (isSneezing()) {
			sneezeTicks++;
			if (sneezeTicks > SNEEZE_TICKS) {
				setMobFlag(FLAG_SNEEZING, false);
				sneezeTicks = 0;
				sneeze();
			} else if (sneezeTicks == 1) {
				playSound(getSound("pre_sneeze"), 1, 1);
			}
		}
		if (isRolling()) {
			roll();
		} else {
			rollTicks = 0;
		}
		if (isSitting()) {
			rotationPitch = 0;
		}
		if (ticksExisted % PICK_UP_INTERVAL == 0 && !isChild() && getHeldItem() == null && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			pickUpFood();
		}
		updateEating();
	}

	private void updateAnimations() {
		sitting.update(isSitting());
		onBack.update(isOnBack());
		rolling.update(isRolling());
		rollTicks = isRolling() ? rollTicks + 1 : 0;
		if (isSneezing()) {
			sneezeTicks++;
		} else if (sneezeTicks > 0) {
			sneezeTicks = 0;
			spawnSneezeParticle();
		}
		if (isEating()) {
			if (eatTicks++ % EAT_SOUND_INTERVAL == 0) {
				spawnEatingParticles();
			}
		} else {
			eatTicks = 0;
		}
	}

	/* Food */

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return ModItems.BAMBOO.isEnabled() && stack.getItem() == ModItems.BAMBOO.get();
	}

	private boolean eatsFromGround(ItemStack stack) {
		return stack != null && (isBreedingItem(stack) || stack.getItem() == Items.cake);
	}

	private boolean canPickUp(Entity entity) {
		return entity instanceof EntityItem item && item.isEntityAlive() && item.delayBeforeCanPickup <= 0 && eatsFromGround(item.getEntityItem());
	}

	@SuppressWarnings("unchecked")
	private List<EntityItem> findFood(double range) {
		return worldObj.selectEntitiesWithinAABB(EntityItem.class, boundingBox.expand(range, range, range), this::canPickUp);
	}

	private void pickUpFood() {
		List<EntityItem> items = findFood(1);
		if (items.isEmpty()) {
			return;
		}
		EntityItem item = items.get(0);
		setFood(item.getEntityItem().copy());
		onItemPickup(item, item.getEntityItem().stackSize);
		item.setDead();
	}

	private void setFood(ItemStack stack) {
		setCurrentItemOrArmor(0, stack);
		// Always drops it when it dies
		setEquipmentDropChance(0, 2);
	}

	private void dropFood() {
		if (getHeldItem() != null) {
			entityDropItem(getHeldItem(), 0);
			setCurrentItemOrArmor(0, null);
		}
	}

	private void updateEating() {
		boolean hasFood = getHeldItem() != null;
		if (!hasFood || !isSitting()) {
			if (isEating()) {
				setEating(false);
			}
			return;
		}
		if (!isEating()) {
			if (!isScared() && rand.nextInt(80) == 0) {
				setEating(true);
			}
			return;
		}
		if (eatTicks % EAT_SOUND_INTERVAL == 0) {
			playSound(getSound("eat"), 0.5F + 0.5F * rand.nextInt(2), (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1);
		}
		if (eatTicks > 80 && rand.nextInt(20) == 0) {
			if (eatTicks > 100 && eatsFromGround(getHeldItem())) {
				setCurrentItemOrArmor(0, null);
				VibrationManager.emit(VibrationEvent.EAT, this);
				setSitting(false);
			}
			setEating(false);
			return;
		}
		eatTicks++;
	}

	private void spawnEatingParticles() {
		ItemStack stack = getHeldItem();
		if (stack == null) {
			return;
		}
		String particle = "iconcrack_" + Item.getIdFromItem(stack.getItem()) + (stack.getHasSubtypes() ? "_" + stack.getItemDamage() : "");
		for (int i = 0; i < 6; i++) {
			Vec3 motion = Vec3.createVectorHelper((rand.nextFloat() - 0.5D) * 0.1D, rand.nextFloat() * 0.1D + 0.1D, (rand.nextFloat() - 0.5D) * 0.1D);
			motion.rotateAroundX(-rotationPitch * (float) Math.PI / 180F);
			motion.rotateAroundY(-rotationYaw * (float) Math.PI / 180F);
			Vec3 position = Vec3.createVectorHelper((rand.nextFloat() - 0.5D) * 0.8D, -rand.nextFloat() * 0.6D - 0.3D, 1 + (rand.nextFloat() - 0.5D) * 0.4D);
			position.rotateAroundY(-renderYawOffset * (float) Math.PI / 180F);
			worldObj.spawnParticle(particle, posX + position.xCoord, posY + getEyeHeight() + 1 + position.yCoord, posZ + position.zCoord, motion.xCoord, motion.yCoord + 0.05D, motion.zCoord);
		}
	}

	private void sitDown() {
		if (!isInWater()) {
			setMoveForward(0);
			getNavigator().clearPathEntity();
			setSitting(true);
		}
	}

	@Override
	public boolean interact(EntityPlayer player) {
		if (isScared()) {
			return false;
		}
		if (isOnBack()) {
			if (!worldObj.isRemote) {
				setMobFlag(FLAG_ON_BACK, false);
			}
			return true;
		}
		ItemStack stack = player.getHeldItem();
		if (stack == null || !isBreedingItem(stack)) {
			return super.interact(player);
		}
		setAttackTarget(null);
		if (isChild()) {
			// Food makes them grow in ServerEventHandler, like all other animals
			return false;
		}
		if (super.interact(player)) {
			return true;
		}
		if (isSitting() || isInWater()) {
			return false;
		}
		if (worldObj.isRemote) {
			return true;
		}
		sitDown();
		setEating(true);
		if (getHeldItem() != null && !player.capabilities.isCreativeMode) {
			dropFood();
		}
		ItemStack food = stack.copy();
		food.stackSize = 1;
		setFood(food);
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
		}
		return true;
	}

	/* Sneezing and rolling */

	private void spawnSneezeParticle() {
		float yaw = renderYawOffset * (float) Math.PI / 180F;
		double distance = (width + 1) * 0.5D;
		CustomParticles.spawnSneeze(worldObj, posX - distance * MathHelper.sin(yaw), posY + getEyeHeight() - 0.1D, posZ + distance * MathHelper.cos(yaw), motionX, 0, motionZ);
	}

	@SuppressWarnings("unchecked")
	private void sneeze() {
		playSound(getSound("sneeze"), 1, 1);
		for (EntityPanda panda : (List<EntityPanda>) worldObj.getEntitiesWithinAABB(EntityPanda.class, boundingBox.expand(10, 10, 10))) {
			if (!panda.isChild() && panda.onGround && !panda.isInWater() && panda.canPerformAction()) {
				panda.jump();
			}
		}
		if (rand.nextInt(SLIME_BALL_CHANCE) == 0 && worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
			dropItem(Items.slime_ball, 1);
		}
	}

	private void roll() {
		rollTicks++;
		if (rollTicks > ROLL_TICKS) {
			setMobFlag(FLAG_ROLLING, false);
			return;
		}
		if (rollTicks == 1) {
			float yaw = rotationYaw * (float) Math.PI / 180F;
			double speed = isChild() ? 0.1D : 0.2D;
			rollX = motionX - MathHelper.sin(yaw) * speed;
			rollZ = motionZ + MathHelper.cos(yaw) * speed;
			motionY = ROLL_HOP;
		} else if (rollTicks == 7 || rollTicks == 15 || rollTicks == 23) {
			motionX = 0;
			motionZ = 0;
			if (onGround) {
				motionY = ROLL_HOP;
			}
			return;
		}
		motionX = rollX;
		motionZ = rollZ;
	}

	/* Attacks */

	@Override
	public boolean canAttackClass(Class<? extends Entity> entityClass) {
		return super.canAttackClass(entityClass) && (worldObj.difficultySetting != EnumDifficulty.PEACEFUL || !EntityPlayer.class.isAssignableFrom(entityClass));
	}

	@Override
	public boolean attackEntityAsMob(Entity target) {
		if (getVariant() != Gene.AGGRESSIVE) {
			setAttackTarget(null);
		}
		boolean hit = EntityAIMeleeAttack.hit(this, target);
		if (hit) {
			playSound(getSound("bite"), 1, 1);
		}
		return hit;
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (!worldObj.isRemote) {
			setSitting(false);
		}
		return super.attackEntityFrom(source, amount);
	}

	@Override
	public boolean allowLeashing() {
		return false;
	}

	/* Drops and sounds */

	@Override
	protected Item getDropItem() {
		return ModItems.BAMBOO.get();
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (ModItems.BAMBOO.isEnabled()) {
			dropItem(ModItems.BAMBOO.get(), 1);
		}
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.panda." + name;
	}

	@Override
	protected String getLivingSound() {
		return switch (getVariant()) {
			case AGGRESSIVE -> getSound("aggressive_ambient");
			case WORRIED -> getSound("worried_ambient");
			default -> getSound("ambient");
		};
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

	public enum Gene {
		NORMAL("normal", false),
		LAZY("lazy", false),
		WORRIED("worried", false),
		PLAYFUL("playful", false),
		BROWN("brown", true),
		WEAK("weak", true),
		AGGRESSIVE("aggressive", false);

		private static final Gene[] VALUES = values();

		private final String name;
		private final boolean recessive;

		Gene(String name, boolean recessive) {
			this.name = name;
			this.recessive = recessive;
		}

		public String getName() {
			return name;
		}

		private static Gene byId(int id) {
			return id < VALUES.length ? VALUES[id] : NORMAL;
		}

		private static Gene byName(String name) {
			for (Gene gene : VALUES) {
				if (gene.name.equals(name)) {
					return gene;
				}
			}
			return NORMAL;
		}

		public static Gene getRandom(Random random) {
			return switch (random.nextInt(16)) {
				case 0 -> LAZY;
				case 1 -> WORRIED;
				case 2 -> PLAYFUL;
				case 4 -> AGGRESSIVE;
				case 3, 5, 6, 7, 8 -> WEAK;
				case 9, 10 -> BROWN;
				default -> NORMAL;
			};
		}
	}

	/**
	 * How far the panda has changed to one of its poses.
	 */
	private static class Transition {

		private float amount;
		private float lastAmount;

		private void update(boolean active) {
			lastAmount = amount;
			amount = MathHelper.clamp_float(amount + (active ? 0.15F : -0.19F), 0, 1);
		}

		private float get(float partialTicks) {
			return lastAmount + (amount - lastAmount) * partialTicks;
		}
	}

	private class PandaMoveHelper extends EntityMoveHelper {

		private PandaMoveHelper() {
			super(EntityPanda.this);
		}

		@Override
		public void onUpdateMoveHelper() {
			if (canPerformAction()) {
				super.onUpdateMoveHelper();
			} else {
				setMoveForward(0);
			}
		}
	}

	/**
	 * A task that starts by chance. The game only asks tasks to start every third tick.
	 */
	private abstract class RandomTask extends EntityAIBase {

		private static final int TICK_RATE = 3;

		protected boolean isTimeToStart(int averageTicks) {
			return rand.nextInt(averageTicks / TICK_RATE) == 0;
		}
	}

	private class PanicTask extends EntityAIPanic {

		private PanicTask() {
			super(EntityPanda.this, 2);
		}

		@Override
		public boolean shouldExecute() {
			return isBurning() && super.shouldExecute();
		}

		@Override
		public boolean continueExecuting() {
			if (isSitting()) {
				getNavigator().clearPathEntity();
				return false;
			}
			return super.continueExecuting();
		}
	}

	/**
	 * Pandas only breed where they find bamboo, and complain about it if there is none.
	 */
	private class BreedTask extends EntityAIMate {

		private static final int UNHAPPY_COOLDOWN = 600;
		private static final int SEARCH_INTERVAL = 20;
		private static final int SEARCH_RANGE = 7;
		private static final int SEARCH_HEIGHT = 3;

		private int nextUnhappy;
		private int nextSearch;
		private boolean foundBamboo;

		private BreedTask() {
			super(EntityPanda.this, 1);
		}

		@Override
		public boolean shouldExecute() {
			if (unhappyTicks > 0 || !super.shouldExecute()) {
				return false;
			}
			if (ticksExisted >= nextSearch) {
				foundBamboo = findBamboo();
				nextSearch = ticksExisted + SEARCH_INTERVAL;
			}
			if (!foundBamboo && ticksExisted >= nextUnhappy) {
				unhappyTicks = UNHAPPY_TICKS;
				setMobFlag(FLAG_UNHAPPY, true);
				nextUnhappy = ticksExisted + UNHAPPY_COOLDOWN;
			}
			return foundBamboo;
		}

		private boolean findBamboo() {
			if (!ModBlocks.BAMBOO.isEnabled()) {
				return false;
			}
			int x = MathHelper.floor_double(posX);
			int y = MathHelper.floor_double(boundingBox.minY);
			int z = MathHelper.floor_double(posZ);
			for (int i = -SEARCH_RANGE; i <= SEARCH_RANGE; i++) {
				for (int k = -SEARCH_RANGE; k <= SEARCH_RANGE; k++) {
					for (int j = 0; j < SEARCH_HEIGHT; j++) {
						if (worldObj.getBlock(x + i, y + j, z + k) == ModBlocks.BAMBOO.get()) {
							return true;
						}
					}
				}
			}
			return false;
		}
	}

	private class AttackTask extends EntityAIMeleeAttack {

		private AttackTask() {
			super(EntityPanda.this, 1.2D);
		}

		@Override
		public boolean shouldExecute() {
			return canPerformAction() && super.shouldExecute();
		}
	}

	/**
	 * Only aggressive pandas help others, and go on after they have bitten once.
	 */
	private class HurtByTargetTask extends EntityAIHurtByTarget {

		private HurtByTargetTask() {
			super(EntityPanda.this, false);
		}

		@Override
		@SuppressWarnings("unchecked")
		public void startExecuting() {
			super.startExecuting();
			EntityLivingBase attacker = getAttackTarget();
			double range = getTargetDistance();
			for (EntityPanda panda : (List<EntityPanda>) worldObj.getEntitiesWithinAABB(EntityPanda.class, boundingBox.expand(range, 10, range))) {
				if (panda != EntityPanda.this && panda != attacker && panda.getVariant() == Gene.AGGRESSIVE && panda.getAttackTarget() == null) {
					panda.setAttackTarget(attacker);
				}
			}
		}
	}

	private class AvoidTask extends EntityAICustomAvoidEntity {

		private AvoidTask(Class<? extends EntityLivingBase> type, float distance) {
			super(EntityPanda.this, type, distance, 2, 2, entity -> !(entity instanceof EntityPlayer player) || !player.capabilities.disableDamage);
		}

		@Override
		public boolean shouldExecute() {
			return getVariant() == Gene.WORRIED && canPerformAction() && super.shouldExecute();
		}
	}

	/**
	 * Fetches food from the ground, and sits down to eat it.
	 */
	private class SitTask extends EntityAIBase {

		private static final double SPEED = 1.2D;

		private int nextStart;
		private EntityItem food;

		private SitTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (nextStart > ticksExisted || isChild() || isInWater() || !canPerformAction() || unhappyTicks > 0) {
				return false;
			}
			return getHeldItem() != null || ticksExisted % 2 == 0 && !findFood(6).isEmpty();
		}

		@Override
		public boolean continueExecuting() {
			if (!isSitting() && getHeldItem() == null && (food == null || !food.isEntityAlive())) {
				return false;
			}
			return !isInWater() && (getVariant() == Gene.LAZY || rand.nextInt(600) != 0) && rand.nextInt(2000) != 0;
		}

		@Override
		public void startExecuting() {
			nextStart = 0;
			food = null;
			if (getHeldItem() != null) {
				sitDown();
				return;
			}
			List<EntityItem> items = findFood(8);
			if (!items.isEmpty()) {
				food = items.get(0);
				getNavigator().tryMoveToXYZ(food.posX, food.posY, food.posZ, SPEED);
			}
		}

		@Override
		public void updateTask() {
			if (isSitting()) {
				return;
			}
			if (getHeldItem() != null) {
				sitDown();
			} else if (food != null && getNavigator().noPath()) {
				// The path of such a wide mob ends too far from the item
				getMoveHelper().setMoveTo(food.posX, food.posY, food.posZ, SPEED);
			}
		}

		@Override
		public void resetTask() {
			if (getHeldItem() != null) {
				dropFood();
				nextStart = ticksExisted + (rand.nextInt(getVariant() == Gene.LAZY ? 50 : 150) + 10) * 20;
			}
			setSitting(false);
		}
	}

	private class LieOnBackTask extends RandomTask {

		private int nextStart;

		@Override
		public boolean shouldExecute() {
			return nextStart < ticksExisted && getVariant() == Gene.LAZY && canPerformAction() && isTimeToStart(400);
		}

		@Override
		public boolean continueExecuting() {
			return isOnBack() && !isInWater() && rand.nextInt(2000) != 0;
		}

		@Override
		public void startExecuting() {
			setMobFlag(FLAG_ON_BACK, true);
		}

		@Override
		public void resetTask() {
			setMobFlag(FLAG_ON_BACK, false);
			nextStart = ticksExisted + 200;
		}
	}

	private class SneezeTask extends RandomTask {

		@Override
		public boolean shouldExecute() {
			return isChild() && canPerformAction() && isTimeToStart(getVariant() == Gene.WEAK ? 500 : 6000);
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			setMobFlag(FLAG_SNEEZING, true);
		}
	}

	private class WatchPlayerTask extends EntityAIWatchClosest {

		private WatchPlayerTask() {
			super(EntityPanda.this, EntityPlayer.class, 6);
		}

		@Override
		public boolean shouldExecute() {
			return canPerformAction() && super.shouldExecute();
		}
	}

	private class RollTask extends RandomTask {

		private RollTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			if (!isChild() && getVariant() != Gene.PLAYFUL || !onGround || !canPerformAction()) {
				return false;
			}
			float yaw = rotationYaw * (float) Math.PI / 180F;
			int x = Math.round(-MathHelper.sin(yaw));
			int z = Math.round(MathHelper.cos(yaw));
			if (worldObj.isAirBlock(MathHelper.floor_double(posX) + x, MathHelper.floor_double(boundingBox.minY) - 1, MathHelper.floor_double(posZ) + z)) {
				return true;
			}
			return getVariant() == Gene.PLAYFUL && isTimeToStart(60) || isTimeToStart(500);
		}

		@Override
		public boolean continueExecuting() {
			return false;
		}

		@Override
		public void startExecuting() {
			setMobFlag(FLAG_ROLLING, true);
		}
	}
}
