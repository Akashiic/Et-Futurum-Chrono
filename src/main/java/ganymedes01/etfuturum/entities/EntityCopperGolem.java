package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.blocks.BlockCopperChest;
import ganymedes01.etfuturum.blocks.BlockCopperGolemStatue;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.client.particle.CustomParticles;
import ganymedes01.etfuturum.entities.ai.EntityAIOpenCustomDoor;
import ganymedes01.etfuturum.entities.ai.EntityAITransportItems;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIOpenDoor;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * Brings items from copper chests to other chests. It oxidizes until it is a statue, unless it is waxed.
 */
public class EntityCopperGolem extends EntityGolem {

	public static final int UNAFFECTED = 0;
	public static final int OXIDIZED = 3;

	public static final int IDLE = 0;
	public static final int GETTING_ITEM = 1;
	public static final int GETTING_NO_ITEM = 2;
	public static final int DROPPING_ITEM = 3;
	public static final int DROPPING_NO_ITEM = 4;

	/** The equipment slot of the flower on its antenna. */
	public static final int ANTENNA_SLOT = 3;
	private static final float ALWAYS_DROPPED = 2;

	private static final int STAGE = 16;
	private static final int STATE = 17;

	private static final String[] STAGE_NAMES = {"unaffected", "exposed", "weathered", "oxidized"};
	private static final String[] STAGE_SOUNDS = {"copper_golem", "copper_golem", "copper_golem_weathered", "copper_golem_oxidized"};
	private static final String STAGE_TAG = "weather_state";
	private static final String TIME_TAG = "next_weather_age";

	private static final long NOT_SET = -1;
	private static final long WAXED = -2;
	private static final int MIN_STAGE_TICKS = 504000;
	private static final int MAX_STAGE_TICKS = 552000;
	private static final float STATUE_CHANCE = 0.0058F;

	private static final byte WAX_ON_EVENT = 60;
	private static final byte WAX_OFF_EVENT = 61;
	private static final byte SCRAPE_EVENT = 62;

	private static final int COPPER_WAXED_META = 8;
	private static final int BLOCK_BREAK_EFFECT = 2001;

	private static final double PANIC_SPEED = 1.5D;
	private static final int MIN_IDLE_ANIMATION_DELAY = 200;
	private static final int MAX_IDLE_ANIMATION_DELAY = 240;
	private static final int SPIN_SOUND_DELAY = 10;

	public final AnimationTimer idleAnimation = new AnimationTimer();
	public final AnimationTimer getItemAnimation = new AnimationTimer();
	public final AnimationTimer getNoItemAnimation = new AnimationTimer();
	public final AnimationTimer dropItemAnimation = new AnimationTimer();
	public final AnimationTimer dropNoItemAnimation = new AnimationTimer();
	private int idleAnimationTick;

	private final EntityAITransportItems transportTask;
	private long nextStageTime = NOT_SET;
	private UUID lastLightning;

	public EntityCopperGolem(World world) {
		super(world);
		setSize(0.49F, 0.98F);
		stepHeight = 1;
		equipmentDropChances[0] = equipmentDropChances[ANTENNA_SLOT] = ALWAYS_DROPPED;
		getNavigator().setBreakDoors(true);
		getNavigator().setEnterDoors(true);
		transportTask = new EntityAITransportItems(this);
		tasks.addTask(0, new EntityAIPanic(this, PANIC_SPEED));
		tasks.addTask(1, transportTask);
		tasks.addTask(2, new EntityAIOpenDoor(this, true));
		tasks.addTask(2, new EntityAIOpenCustomDoor(this, true));
		tasks.addTask(3, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(4, new StrollTask());
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(12);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(48);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(STAGE, (byte) UNAFFECTED);
		dataWatcher.addObject(STATE, (byte) IDLE);
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public float getEyeHeight() {
		return 0.8125F;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	/**
	 * @return How much it is oxidized, from 0 to 3
	 */
	public int getStage() {
		return dataWatcher.getWatchableObjectByte(STAGE);
	}

	public void setStage(int stage) {
		dataWatcher.updateObject(STAGE, (byte) stage);
	}

	public int getState() {
		return dataWatcher.getWatchableObjectByte(STATE);
	}

	public void setState(int state) {
		dataWatcher.updateObject(STATE, (byte) state);
	}

	public boolean isWaxed() {
		return nextStageTime == WAXED;
	}

	/**
	 * @return If it has opened that chest
	 */
	public boolean isUsing(TileEntity chest) {
		return transportTask.isUsing(chest);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		nbt.setLong(TIME_TAG, nextStageTime);
		nbt.setString(STAGE_TAG, STAGE_NAMES[getStage()]);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		equipmentDropChances[0] = equipmentDropChances[ANTENNA_SLOT] = ALWAYS_DROPPED;
		nextStageTime = nbt.hasKey(TIME_TAG) ? nbt.getLong(TIME_TAG) : NOT_SET;
		int stage = UNAFFECTED;
		for (int i = 0; i < STAGE_NAMES.length; i++) {
			if (STAGE_NAMES[i].equals(nbt.getString(STAGE_TAG))) {
				stage = i;
			}
		}
		setStage(stage);
	}

	/* Building */

	/**
	 * Turns a carved pumpkin on a copper block into a golem on a copper chest.
	 */
	public static void tryBuild(World world, int x, int y, int z) {
		int copperY = y - 1;
		if (world.isRemote || !ModBlocks.COPPER_BLOCK.isEnabled() || world.getBlock(x, copperY, z) != ModBlocks.COPPER_BLOCK.get()) {
			return;
		}
		int stage = world.getBlockMetadata(x, copperY, z) % COPPER_WAXED_META;
		if (stage > OXIDIZED || !BlockCopperChest.hasRoom(world, x, copperY, z)) {
			return;
		}
		Block pumpkin = world.getBlock(x, y, z);
		int meta = world.getBlockMetadata(x, y, z);
		int front = pumpkin instanceof BlockPumpkin ? Direction.directionToFacing[meta & 3] : 3;
		world.setBlockToAir(x, y, z);
		world.playAuxSFX(BLOCK_BREAK_EFFECT, x, y, z, Block.getIdFromBlock(pumpkin) + (meta << 12));
		world.playAuxSFX(BLOCK_BREAK_EFFECT, x, copperY, z, Block.getIdFromBlock(ModBlocks.COPPER_BLOCK.get()) + (stage << 12));
		BlockCopperChest.place(world, x, copperY, z, stage, front);
		EntityCopperGolem golem = new EntityCopperGolem(world);
		golem.setStage(stage);
		golem.setLocationAndAngles(x + 0.5D, y + 0.05D, z + 0.5D, 0, 0);
		world.spawnEntityInWorld(golem);
		golem.playSpawnSound();
	}

	public void playSpawnSound() {
		playSound(getSound("copper_golem", "spawn"), 1, 1);
	}

	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		playSpawnSound();
		return super.onSpawnWithEgg(data);
	}

	/* Oxidation */

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (worldObj.isRemote) {
			updateAnimations();
		} else if (isEntityAlive()) {
			updateOxidation();
		}
	}

	private void updateOxidation() {
		if (isWaxed()) {
			return;
		}
		long time = worldObj.getTotalWorldTime();
		int stage = getStage();
		if (nextStageTime == NOT_SET) {
			nextStageTime = time + getStageTicks();
		} else if (stage == OXIDIZED) {
			if (rand.nextFloat() <= STATUE_CHANCE) {
				turnToStatue();
			}
		} else if (time >= nextStageTime) {
			setStage(stage + 1);
			nextStageTime = stage + 1 == OXIDIZED ? 0 : nextStageTime + getStageTicks();
		}
	}

	private long getStageTicks() {
		return MathHelper.getRandomIntegerInRange(rand, MIN_STAGE_TICKS, MAX_STAGE_TICKS);
	}

	private void turnToStatue() {
		int x = MathHelper.floor_double(posX);
		int y = MathHelper.floor_double(boundingBox.minY + 0.01D);
		int z = MathHelper.floor_double(posZ);
		if (!ModBlocks.OXIDIZED_COPPER_GOLEM_STATUE.isEnabled() || !worldObj.isAirBlock(x, y, z) || !BlockCopperGolemStatue.placeStatue(this, x, y, z)) {
			return;
		}
		dropItems();
		if (getLeashed()) {
			clearLeashed(true, true);
		}
		playSound(Reference.MCAssetVer + ":entity.copper_golem_become_statue", 1, 1);
		setDead();
	}

	private void scrape() {
		nextStageTime = NOT_SET;
		setStage(getStage() - 1);
	}

	@Override
	public void onStruckByLightning(EntityLightningBolt lightning) {
		super.onStruckByLightning(lightning);
		if (!worldObj.isRemote && !lightning.getUniqueID().equals(lastLightning)) {
			lastLightning = lightning.getUniqueID();
			if (getStage() != UNAFFECTED && !isWaxed()) {
				scrape();
			}
		}
	}

	/* Items */

	private void dropItems() {
		for (int slot : new int[]{0, ANTENNA_SLOT}) {
			ItemStack stack = getEquipmentInSlot(slot);
			if (stack != null) {
				setCurrentItemOrArmor(slot, null);
				entityDropItem(stack, 0);
			}
		}
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		dropItems();
		super.dropEquipment(hitByPlayer, looting);
	}

	@Override
	protected void dropFewItems(boolean hitByPlayer, int looting) {
		if (ModItems.COPPER_INGOT.isEnabled()) {
			entityDropItem(ModItems.COPPER_INGOT.newItemStack(1 + rand.nextInt(3) + Math.round(rand.nextFloat() * looting)), 0);
		}
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (!worldObj.isRemote) {
			transportTask.closeChest();
			// They belong to someone, so they also drop if mobs have no loot
			dropItems();
		}
	}

	@Override
	public void setDead() {
		super.setDead();
		if (!worldObj.isRemote) {
			transportTask.closeChest();
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		boolean isHurt = super.attackEntityFrom(source, amount);
		if (isHurt && !worldObj.isRemote) {
			setState(IDLE);
		}
		return isHurt;
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (held == null) {
			ItemStack stack = getHeldItem();
			if (stack == null) {
				return super.interact(player);
			}
			if (!worldObj.isRemote) {
				setCurrentItemOrArmor(0, null);
				throwItemTo(player, stack);
			}
			return true;
		}
		if (held.getItem() instanceof ItemShears && getEquipmentInSlot(ANTENNA_SLOT) != null) {
			if (!worldObj.isRemote) {
				playSound(getSound("copper_golem", "shear"), 1, 1);
				entityDropItem(getEquipmentInSlot(ANTENNA_SLOT), 1.5F);
				setCurrentItemOrArmor(ANTENNA_SLOT, null);
				held.damageItem(1, player);
			}
			return true;
		}
		boolean isAxe = held.getItem().getToolClasses(held).contains("axe");
		if (worldObj.isRemote) {
			// Only the server knows if it is waxed
			return super.interact(player);
		}
		if (!isWaxed() && IDegradable.isWaxableMaterial(held)) {
			nextStageTime = WAXED;
			playSound(Reference.MCAssetVer + ":item.honeycomb.wax_on", 1, 1);
			worldObj.setEntityState(this, WAX_ON_EVENT);
			if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
				player.destroyCurrentEquippedItem();
			}
			return true;
		}
		if (isAxe && (isWaxed() || getStage() != UNAFFECTED)) {
			boolean wasWaxed = isWaxed();
			if (wasWaxed) {
				nextStageTime = NOT_SET;
			} else {
				scrape();
			}
			playSound(Reference.MCAssetVer + ":item.axe.scrape", 1, 1);
			worldObj.setEntityState(this, wasWaxed ? WAX_OFF_EVENT : SCRAPE_EVENT);
			held.damageItem(1, player);
			return true;
		}
		return super.interact(player);
	}

	private void throwItemTo(EntityPlayer player, ItemStack stack) {
		EntityItem item = new EntityItem(worldObj, posX, posY + getEyeHeight() - 0.3D, posZ, stack);
		Vec3 direction = Vec3.createVectorHelper(player.posX - posX, player.boundingBox.minY - posY, player.posZ - posZ).normalize();
		item.motionX = direction.xCoord * 0.3D;
		item.motionY = direction.yCoord * 0.3D;
		item.motionZ = direction.zCoord * 0.3D;
		item.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(item);
	}

	/* Client */

	private void updateAnimations() {
		int state = getState();
		getItemAnimation.animateWhen(state == GETTING_ITEM, ticksExisted);
		getNoItemAnimation.animateWhen(state == GETTING_NO_ITEM, ticksExisted);
		dropItemAnimation.animateWhen(state == DROPPING_ITEM, ticksExisted);
		dropNoItemAnimation.animateWhen(state == DROPPING_NO_ITEM, ticksExisted);
		if (state != IDLE) {
			idleAnimation.stop();
			idleAnimationTick = 0;
		} else if (idleAnimationTick == 0) {
			idleAnimationTick = ticksExisted + MathHelper.getRandomIntegerInRange(rand, MIN_IDLE_ANIMATION_DELAY, MAX_IDLE_ANIMATION_DELAY);
		} else if (ticksExisted == idleAnimationTick) {
			idleAnimation.start(ticksExisted);
		} else if (ticksExisted == idleAnimationTick + SPIN_SOUND_DELAY) {
			worldObj.playSound(posX, posY, posZ, getStageSound("spin"), 1, 1, false);
			idleAnimationTick = 0;
		}
	}

	@Override
	public void handleHealthUpdate(byte event) {
		if (event < WAX_ON_EVENT || event > SCRAPE_EVENT) {
			super.handleHealthUpdate(event);
			return;
		}
		CustomParticles.spawnOnBlockFaces(worldObj, MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ), switch (event) {
			case WAX_ON_EVENT -> CustomParticles.BlockParticle.WAX_ON;
			case WAX_OFF_EVENT -> CustomParticles.BlockParticle.WAX_OFF;
			default -> CustomParticles.BlockParticle.SCRAPE;
		});
	}

	/* Sounds */

	private static String getSound(String golem, String name) {
		return Reference.MCAssetVer + ":entity." + golem + "." + name;
	}

	private String getStageSound(String name) {
		return getSound(STAGE_SOUNDS[getStage()], name);
	}

	public void playInteractionSound() {
		String name = switch (getState()) {
			case GETTING_ITEM -> "no_item_get";
			case GETTING_NO_ITEM -> "no_item_no_get";
			case DROPPING_ITEM -> "item_drop";
			case DROPPING_NO_ITEM -> "item_no_drop";
			default -> null;
		};
		if (name != null) {
			playSound(getSound("copper_golem", name), 1, 1);
		}
	}

	@Override
	protected String getLivingSound() {
		return null;
	}

	@Override
	protected String getHurtSound() {
		return getStageSound("hurt");
	}

	@Override
	protected String getDeathSound() {
		return getStageSound("death");
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
		playSound(getStageSound("step"), 1, 1);
	}

	/**
	 * Takes a few steps while there is nothing to do.
	 */
	private class StrollTask extends EntityAIBase {

		private final WalkLimit limit = new WalkLimit();
		private static final int RANGE = 2;
		private static final int MIN_REST = 30;
		private static final int MAX_REST = 60;

		private int restUntil;

		private StrollTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (ticksExisted < restUntil) {
				return false;
			}
			Vec3 target = rand.nextBoolean() ? RandomPlaces.onLand(EntityCopperGolem.this, RANGE, RANGE) : null;
			if (target == null) {
				restUntil = ticksExisted + MathHelper.getRandomIntegerInRange(rand, MIN_REST, MAX_REST);
				return false;
			}
			limit.start(EntityCopperGolem.this);
			return getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
		}

		@Override
		public boolean continueExecuting() {
			return limit.isWalking(EntityCopperGolem.this);
		}

		@Override
		public void resetTask() {
			limit.stop(EntityCopperGolem.this);
		}
	}
}
