package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.EntityAIBreed;
import ganymedes01.etfuturum.entities.ai.EntityAIIdleWalk;
import ganymedes01.etfuturum.entities.ai.EntityAITemptWith;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.entities.ai.walking.RandomPlaces;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class EntitySniffer extends EntityAnimal implements IHeadTurnLimit {

	/** Sniffers take twice as long as other animals to grow up. */
	public static final int BABY_AGE = -48000;

	private static final int STATE = 16;
	private static final float WIDTH = 1.9F;
	private static final float HEIGHT = 1.75F;
	private static final float DIGGING_HEIGHT = HEIGHT - 0.4F;
	private static final float DIGGING_EYE_HEIGHT = 0.81F;
	private static final int MAX_EXPLORED_POSITIONS = 20;
	private static final double HEAD_DISTANCE = 2.25D;
	private static final float PARTICLES_START_SECONDS = 1.7F;
	private static final float PARTICLES_END_SECONDS = 6;
	private static final int PARTICLES = 30;

	public final AnimationTimer happyAnimation = new AnimationTimer();
	public final AnimationTimer scentAnimation = new AnimationTimer();
	public final AnimationTimer sniffAnimation = new AnimationTimer();
	public final AnimationTimer digAnimation = new AnimationTimer();
	public final AnimationTimer riseAnimation = new AnimationTimer();

	private final List<BlockPos> exploredPositions = new ArrayList<>();
	private int digCooldown;

	public EntitySniffer(World world) {
		super(world);
		setSize(WIDTH, HEIGHT);
		getNavigator().setAvoidsWater(true);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new EntityAIPanic(this, 2));
		tasks.addTask(2, new EntityAIBreed(this, 1, mate -> layEgg()));
		tasks.addTask(3, new EntityAITemptWith(this, 1.25D, this::isBreedingItem) {
			@Override
			protected double getStopDistance() {
				return isChild() ? super.getStopDistance() : 3.5D;
			}
		});
		tasks.addTask(4, new DigTask());
		tasks.addTask(5, new ScentTask());
		tasks.addTask(6, new EntityAIIdleWalk(this, 1, 1, 2, 2, EntityPlayer.class, 6, new WalkLimit(500, 700)));
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(8, new EntityAILookIdle(this));
	}

	@Override
	public float getMaxHeadTurn() {
		return 50;
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(14);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1D);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(STATE, (byte) State.IDLING.ordinal());
	}

	private State getState() {
		return State.VALUES[dataWatcher.getWatchableObjectByte(STATE)];
	}

	private void setState(State state) {
		dataWatcher.updateObject(STATE, (byte) state.ordinal());
	}

	public boolean isSearching() {
		return getState() == State.SEARCHING;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		NBTTagList list = new NBTTagList();
		for (BlockPos explored : exploredPositions) {
			list.appendTag(BlockPos.writeToNBT(explored));
		}
		nbt.setTag("ExploredPositions", list);
		nbt.setInteger("DigCooldown", digCooldown);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		exploredPositions.clear();
		NBTTagList list = nbt.getTagList("ExploredPositions", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < list.tagCount(); i++) {
			exploredPositions.add(BlockPos.readFromNBT(list.getCompoundTagAt(i)));
		}
		digCooldown = nbt.getInteger("DigCooldown");
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	public void onLivingUpdate() {
		super.onLivingUpdate();
		State state = getState();
		updateSize();
		if (worldObj.isRemote) {
			happyAnimation.animateWhen(state == State.FEELING_HAPPY, ticksExisted);
			scentAnimation.animateWhen(state == State.SCENTING, ticksExisted);
			sniffAnimation.animateWhen(state == State.SNIFFING, ticksExisted);
			digAnimation.animateWhen(state == State.DIGGING, ticksExisted);
			riseAnimation.animateWhen(state == State.RISING, ticksExisted);
			if (state == State.DIGGING) {
				spawnDigParticles();
			}
			return;
		}
		if (state == State.DIGGING && ticksExisted % 10 == 0) {
			VibrationManager.emit(VibrationEvent.ENTITY_ACTION, this);
		}
		if (digCooldown > 0) {
			digCooldown--;
		}
		if (state == State.SEARCHING && ticksExisted % 20 == 0) {
			playSound(getSound("searching"), 1, 1);
		}
	}

	private void updateSize() {
		if (!isChild()) {
			float newHeight = getState() == State.DIGGING ? DIGGING_HEIGHT : HEIGHT;
			if (height != newHeight) {
				setSize(WIDTH, newHeight);
				setScale(1);
			}
		}
	}

	@Override
	public float getEyeHeight() {
		return getState() == State.DIGGING ? DIGGING_EYE_HEIGHT : super.getEyeHeight();
	}

	private void spawnDigParticles() {
		float seconds = digAnimation.getSeconds(ticksExisted);
		if (seconds < PARTICLES_START_SECONDS || seconds > PARTICLES_END_SECONDS) {
			return;
		}
		BlockPos head = getHeadBlock();
		Block ground = worldObj.getBlock(head.getX(), head.getY() - 1, head.getZ());
		if (ground.getMaterial() == Material.air) {
			return;
		}
		String particle = "blockcrack_" + Block.getIdFromBlock(ground) + "_" + worldObj.getBlockMetadata(head.getX(), head.getY() - 1, head.getZ());
		for (int i = 0; i < PARTICLES; i++) {
			worldObj.spawnParticle(particle, head.getX() + 0.5D, head.getY() - 0.15D, head.getZ() + 0.5D, 0, 0, 0);
		}
		if (ticksExisted % 10 == 0) {
			worldObj.playSound(posX, posY, posZ, ground.stepSound.getStepResourcePath(), 0.5F, 0.5F, false);
		}
	}

	private BlockPos getHeadBlock() {
		float yaw = rotationYaw * (float) Math.PI / 180F;
		return new BlockPos(posX - MathHelper.sin(yaw) * HEAD_DISTANCE, boundingBox.minY + 0.2D, posZ + MathHelper.cos(yaw) * HEAD_DISTANCE);
	}

	private boolean canSniff() {
		return !isInWater() && !isInLove() && onGround && !isRiding() && !getLeashed() && !isBurning();
	}

	private boolean canDig(int x, int y, int z) {
		Block block = worldObj.getBlock(x, y, z);
		boolean diggable = block == Blocks.dirt || block == Blocks.grass || block == ModBlocks.COARSE_DIRT.get() || block == ModBlocks.ROOTED_DIRT.get() || block == ModBlocks.MUD.get()
				|| block == ModBlocks.MOSS_BLOCK.get() || block == ModBlocks.PALE_MOSS_BLOCK.get() || block == ModBlocks.MUDDY_MANGROVE_ROOTS.get();
		return diggable && !exploredPositions.contains(new BlockPos(x, y, z));
	}

	private void explore() {
		exploredPositions.add(0, new BlockPos(posX, boundingBox.minY - 0.2D, posZ));
		while (exploredPositions.size() > MAX_EXPLORED_POSITIONS) {
			exploredPositions.remove(exploredPositions.size() - 1);
		}
	}

	private void dropSeed() {
		List<ItemStack> seeds = new ArrayList<>();
		if (ModItems.TORCHFLOWER_SEEDS.isEnabled()) {
			seeds.add(ModItems.TORCHFLOWER_SEEDS.newItemStack());
		}
		if (ModItems.PITCHER_POD.isEnabled()) {
			seeds.add(ModItems.PITCHER_POD.newItemStack());
		}
		if (seeds.isEmpty()) {
			return;
		}
		BlockPos head = getHeadBlock();
		dropAt(head.getX(), head.getY(), head.getZ(), seeds.get(rand.nextInt(seeds.size())));
		playSound(getSound("drop_seed"), 1, 1);
	}

	private void dropAt(double x, double y, double z, ItemStack stack) {
		EntityItem item = new EntityItem(worldObj, x, y, z, stack);
		item.delayBeforeCanPickup = 10;
		worldObj.spawnEntityInWorld(item);
	}

	private void layEgg() {
		if (ModBlocks.SNIFFER_EGG.isEnabled()) {
			dropAt(posX, posY, posZ, ModBlocks.SNIFFER_EGG.newItemStack());
			playSound(Reference.MCAssetVer + ":block.sniffer_egg.plop", 1, (rand.nextFloat() - rand.nextFloat()) * 0.2F + 0.5F);
		}
	}

	@Override
	protected void jump() {
		super.jump();
		// Sniffers are so slow that they would not get up the block otherwise
		if (getMoveHelper().getSpeed() > 0 && motionX * motionX + motionZ * motionZ < 0.01D) {
			moveFlying(0, 1, 0.1F);
		}
	}

	@Override
	public boolean isBreedingItem(ItemStack stack) {
		return ModItems.TORCHFLOWER_SEEDS.isEnabled() && stack.getItem() == ModItems.TORCHFLOWER_SEEDS.get();
	}

	@Override
	public boolean canMateWith(EntityAnimal other) {
		return super.canMateWith(other) && State.CALM.contains(getState()) && State.CALM.contains(((EntitySniffer) other).getState());
	}

	@Override
	public EntityAgeable createChild(EntityAgeable parent) {
		return new EntitySniffer(worldObj);
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack stack = player.getHeldItem();
		boolean food = stack != null && isBreedingItem(stack);
		boolean used = super.interact(player);
		if (used && food && !worldObj.isRemote) {
			playSound(getSound("eat"), 1, 0.8F + rand.nextFloat() * 0.4F);
		}
		return used;
	}

	@Override
	protected Item getDropItem() {
		return null;
	}

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.sniffer." + name;
	}

	@Override
	protected String getLivingSound() {
		State state = getState();
		return state == State.DIGGING || state == State.SEARCHING ? null : getSound("idle");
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

	private enum State {
		IDLING,
		FEELING_HAPPY,
		SCENTING,
		SNIFFING,
		SEARCHING,
		DIGGING,
		RISING;

		private static final State[] VALUES = values();
		private static final Set<State> CALM = EnumSet.of(IDLING, SCENTING, FEELING_HAPPY);
	}

	/**
	 * Sniffs, walks to where it smelled something, digs for a seed and is happy about it.
	 */
	private class DigTask extends EntityAIBase {

		private static final int CHANCE = 15;
		private static final int SEARCH_TIMEOUT = 600;
		private static final int SEED_TICK = 120;
		private static final int RISE_TICKS = 40;
		private static final int COOLDOWN = 9600;
		private static final double SEARCH_SPEED = 1.25D;
		private static final int TARGET_TRIES = 5;

		private int ticks;
		private int endTick;

		private DigTask() {
			setMutexBits(7);
		}

		@Override
		public boolean shouldExecute() {
			return digCooldown == 0 && !isChild() && canSniff() && rand.nextInt(CHANCE) == 0;
		}

		@Override
		public void startExecuting() {
			getNavigator().clearPathEntity();
			playSound(getSound("sniffing"), 1, 1);
			begin(State.SNIFFING, 40 + rand.nextInt(41));
		}

		private void begin(State state, int duration) {
			setState(state);
			ticks = 0;
			endTick = duration;
		}

		@Override
		public boolean continueExecuting() {
			return getState() != State.IDLING && canSniff();
		}

		@Override
		public void resetTask() {
			setState(State.IDLING);
			getNavigator().clearPathEntity();
		}

		@Override
		public void updateTask() {
			ticks++;
			switch (getState()) {
				case SNIFFING -> {
					if (ticks >= endTick) {
						begin(startSearching() ? State.SEARCHING : State.IDLING, SEARCH_TIMEOUT);
					}
				}
				case SEARCHING -> {
					if (getNavigator().noPath()) {
						BlockPos head = getHeadBlock();
						if (canDig(head.getX(), head.getY() - 1, head.getZ())) {
							begin(State.DIGGING, 160 + rand.nextInt(21));
						} else {
							begin(State.IDLING, 0);
						}
					} else if (ticks >= endTick) {
						begin(State.IDLING, 0);
					}
				}
				case DIGGING -> dig();
				case RISING -> {
					if (ticks >= endTick) {
						explore();
						playSound(getSound("happy"), 1, 1);
						begin(State.FEELING_HAPPY, 40 + rand.nextInt(61));
					}
				}
				default -> {
					if (ticks >= endTick) {
						begin(State.IDLING, 0);
					}
				}
			}
		}

		private boolean startSearching() {
			for (int i = 0; i < TARGET_TRIES; i++) {
				Vec3 target = RandomPlaces.onLand(EntitySniffer.this, 10 + 2 * i, 3);
				if (target == null) {
					continue;
				}
				int x = MathHelper.floor_double(target.xCoord);
				int y = MathHelper.floor_double(target.yCoord);
				int z = MathHelper.floor_double(target.zCoord);
				int minY = CompatBelowCore.getMinY(worldObj) + 1;
				while (y > minY && worldObj.isAirBlock(x, y - 1, z)) {
					y--;
				}
				if (canDig(x, y - 1, z)) {
					PathEntity path = getNavigator().getPathToXYZ(x + 0.5D, y, z + 0.5D);
					if (path != null && getNavigator().setPath(path, SEARCH_SPEED)) {
						return true;
					}
				}
			}
			return false;
		}

		private void dig() {
			if (ticks == 1) {
				playSound(getSound("digging"), 1, 1);
			}
			if (ticks == SEED_TICK) {
				dropSeed();
			}
			BlockPos head = getHeadBlock();
			if (!canDig(head.getX(), head.getY() - 1, head.getZ())) {
				begin(State.IDLING, 0);
				return;
			}
			if (ticks >= endTick) {
				digCooldown = COOLDOWN;
				playSound(getSound("digging_stop"), 1, 1);
				begin(State.RISING, RISE_TICKS);
			}
		}
	}

	private class ScentTask extends EntityAIBase {

		private static final int CHANCE = 20;

		private int ticks;

		private ScentTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			return onGround && getNavigator().noPath() && rand.nextInt(CHANCE) == 0;
		}

		@Override
		public void startExecuting() {
			ticks = 40 + rand.nextInt(41);
			playSound(getSound("scenting"), 1, isChild() ? 1.3F : 1);
			setState(State.SCENTING);
		}

		@Override
		public boolean continueExecuting() {
			return ticks > 0;
		}

		@Override
		public void updateTask() {
			ticks--;
		}

		@Override
		public void resetTask() {
			setState(State.IDLING);
		}
	}
}
