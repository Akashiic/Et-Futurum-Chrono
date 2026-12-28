package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.advancement.OverworldAdvancementHandler;
import ganymedes01.etfuturum.client.JukeboxMusic;
import ganymedes01.etfuturum.ducks.IModernJukebox;
import ganymedes01.etfuturum.core.utils.Utils;
import ganymedes01.etfuturum.core.utils.helpers.BlockPos;
import ganymedes01.etfuturum.entities.ai.AirPositions;
import ganymedes01.etfuturum.entities.ai.AquaticMovement;
import ganymedes01.etfuturum.entities.ai.AquaticPathNavigator;
import ganymedes01.etfuturum.entities.ai.FlyMoveHelper;
import ganymedes01.etfuturum.entities.ai.SlowMotion;
import ganymedes01.etfuturum.entities.ai.WalkLimit;
import ganymedes01.etfuturum.entities.attributes.EtFuturumEntityAttributes;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationListener;
import ganymedes01.etfuturum.vibration.VibrationManager;
import ganymedes01.etfuturum.vibration.VibrationReceiver;
import net.minecraft.block.Block;
import net.minecraft.block.BlockJukebox;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * Collects more of the item that a player gave it, and brings it to that player, or to a note block that it has heard.
 */
public class EntityAllay extends EntityCreature implements INoGravityEntity, VibrationListener {

	private static final int FLAGS = 16;
	private static final int DANCING = 1;
	private static final int CAN_DUPLICATE = 2;
	private static final byte DUPLICATED_EVENT = 18;

	private static final double PANIC_SPEED = 2.5D;
	private static final double DELIVER_SPEED = 2.25D;
	private static final double COLLECT_SPEED = 1.75D;

	private static final double AIR_DRAG = 0.91D;
	private static final double WATER_DRAG = 0.8D;
	private static final double LAVA_DRAG = 0.5D;
	private static final float LIQUID_ACCELERATION = 0.02F;

	private static final int HEAL_INTERVAL = 10;
	private static final int DUPLICATION_COOLDOWN = 6000;
	private static final int PICKUP_COOLDOWN = 60;
	private static final int NOTE_BLOCK_TICKS = 600;
	private static final int NOTE_BLOCK_RANGE = 1024;
	private static final double PLAYER_RANGE = 64;
	private static final int ITEM_RANGE = 32;
	private static final double JUKEBOX_RANGE = 10;
	private static final int JUKEBOX_CHECK_INTERVAL = 20;

	private static final int HOLD_TICKS = 5;
	private static final int DANCE_TICKS = 55;
	private static final int SPIN_TICKS = 15;
	private static final float[] THROW_PITCHES = {0.5625F, 0.625F, 0.75F, 0.9375F, 1, 1, 1.125F, 1.25F, 1.5F, 1.875F, 2, 2.25F, 2.5F, 3, 3.75F, 4};

	private final VibrationReceiver receiver = new VibrationReceiver(this);
	private final SlowMotion slowMotion = new SlowMotion();
	private boolean registered;
	private float moveVertical;

	/** What it has collected, the item it was given is in its hand. */
	private ItemStack collected;
	private UUID likedPlayer;
	private BlockPos noteBlock;
	private int noteBlockDimension;
	private int noteBlockTicks;
	private int pickupCooldown;
	private int duplicationCooldown;

	private int holdTicks, prevHoldTicks;
	private int danceTicks;
	private int spinTicks, prevSpinTicks;
	private boolean hearsMusic;

	public EntityAllay(World world) {
		super(world);
		setSize(0.35F, 0.6F);
		moveHelper = new FlyMoveHelper(this, 20, true);
		navigator = new AquaticPathNavigator(this, world, AquaticPathNavigator.Movement.FLY);
		tasks.addTask(0, new EntityAISwimming(this));
		tasks.addTask(1, new PanicTask());
		tasks.addTask(2, new CollectTask());
		tasks.addTask(3, new DeliverTask());
		tasks.addTask(4, new StayCloseTask());
		tasks.addTask(5, new FlyAroundTask());
		tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, 6));
		tasks.addTask(7, new EntityAIWatchClosest(this, EntityLiving.class, 6));
	}

	@Override
	protected void applyEntityAttributes() {
		super.applyEntityAttributes();
		getAttributeMap().registerAttribute(EtFuturumEntityAttributes.flyingSpeed).setBaseValue(0.1D);
		getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20);
		getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1D);
		getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(48);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		dataWatcher.addObject(FLAGS, (byte) CAN_DUPLICATE);
	}

	private boolean hasState(int flag) {
		return (dataWatcher.getWatchableObjectByte(FLAGS) & flag) != 0;
	}

	private void setState(int flag, boolean value) {
		int flags = dataWatcher.getWatchableObjectByte(FLAGS);
		dataWatcher.updateObject(FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	/**
	 * The server only knows that a record is in the jukebox, the client also knows if its music is over.
	 */
	public boolean isDancing() {
		return hasState(DANCING) && (!worldObj.isRemote || hearsMusic);
	}

	private void setDuplicationCooldown(int ticks) {
		duplicationCooldown = ticks;
		setState(CAN_DUPLICATE, ticks == 0);
	}

	@Nullable
	public ItemStack getCollectedItems() {
		return collected;
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);
		if (collected != null) {
			nbt.setTag("Inventory", collected.writeToNBT(new NBTTagCompound()));
		}
		if (likedPlayer != null) {
			nbt.setTag("LikedPlayer", Utils.createUUIDTag(likedPlayer));
		}
		if (noteBlock != null) {
			nbt.setIntArray("LikedNoteBlock", new int[]{noteBlock.getX(), noteBlock.getY(), noteBlock.getZ(), noteBlockDimension});
			nbt.setInteger("LikedNoteBlockTicks", noteBlockTicks);
		}
		nbt.setInteger("PickupCooldown", pickupCooldown);
		nbt.setInteger("DuplicationCooldown", duplicationCooldown);
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);
		collected = nbt.hasKey("Inventory") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("Inventory")) : null;
		likedPlayer = nbt.hasKey("LikedPlayer") ? Utils.getUUIDFromTag(nbt.getCompoundTag("LikedPlayer")) : null;
		int[] position = nbt.getIntArray("LikedNoteBlock");
		noteBlock = null;
		if (position.length == 4) {
			noteBlock = new BlockPos(position[0], position[1], position[2]);
			noteBlockDimension = position[3];
			noteBlockTicks = nbt.getInteger("LikedNoteBlockTicks");
		}
		pickupCooldown = nbt.getInteger("PickupCooldown");
		setDuplicationCooldown(nbt.getInteger("DuplicationCooldown"));
	}

	@Override
	public boolean isAIEnabled() {
		return true;
	}

	@Override
	protected boolean canDespawn() {
		return false;
	}

	@Override
	public float getEyeHeight() {
		return 0.36F;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int getBrightnessForRender(float partialTicks) {
		return super.getBrightnessForRender(partialTicks) & 0xF00000 | 0xF0;
	}

	/* Movement */

	@Override
	public void setMoveVertical(float vertical) {
		moveVertical = vertical;
	}

	@Override
	public void setNoGravity(boolean value) {
	}

	@Override
	public boolean hasNoGravity() {
		return true;
	}

	@Override
	public void moveEntityWithHeading(float strafe, float forward) {
		if (worldObj.isRemote) {
			// The server says where it is
			motionX = motionY = motionZ = 0;
		} else {
			boolean inWater = isInWater();
			boolean inLava = !inWater && handleLavaMovement();
			float acceleration = inWater || inLava ? LIQUID_ACCELERATION : getAIMoveSpeed();
			moveFlying(strafe, forward, acceleration);
			motionY += moveVertical * acceleration;
			moveEntity(motionX, motionY, motionZ);
			double drag = inWater ? WATER_DRAG : inLava ? LAVA_DRAG : AIR_DRAG;
			motionX *= drag;
			motionY *= drag;
			motionZ *= drag;
			slowMotion.remember(this);
		}
		AquaticMovement.updateLimbs(this, 4);
	}

	@Override
	public boolean isOnLadder() {
		return false;
	}

	@Override
	protected void fall(float distance) {
	}

	@Override
	protected void updateFallState(double distance, boolean onGround) {
	}

	@Override
	protected void func_145780_a/*playStepSound*/(int x, int y, int z, Block block) {
	}

	/* Behaviour */

	@Override
	protected void updateAITick() {
		super.updateAITick();
		slowMotion.restore(this);
		if (!registered) {
			registered = true;
			VibrationManager.addListener(worldObj, this);
		}
		receiver.update(worldObj);
		if (ticksExisted % HEAL_INTERVAL == 0) {
			heal(1);
		}
		if (duplicationCooldown > 0) {
			setDuplicationCooldown(duplicationCooldown - 1);
		}
		if (noteBlockTicks > 0) {
			noteBlockTicks--;
		}
		if ((ticksExisted + getEntityId()) % JUKEBOX_CHECK_INTERVAL == 0) {
			setState(DANCING, getAITarget() == null && !PanicCauses.isAlarmed(this) && isJukeboxNear());
		}
		if (pickupCooldown > 0) {
			pickupCooldown--;
		} else if (getHeldItem() != null) {
			pickUpItems();
		}
	}

	private boolean isJukeboxNear() {
		int minX = MathHelper.floor_double(posX - JUKEBOX_RANGE) >> 4;
		int maxX = MathHelper.floor_double(posX + JUKEBOX_RANGE) >> 4;
		int minZ = MathHelper.floor_double(posZ - JUKEBOX_RANGE) >> 4;
		int maxZ = MathHelper.floor_double(posZ + JUKEBOX_RANGE) >> 4;
		for (int x = minX; x <= maxX; x++) {
			for (int z = minZ; z <= maxZ; z++) {
				if (!worldObj.getChunkProvider().chunkExists(x, z)) {
					continue;
				}
				for (Object tile : worldObj.getChunkFromChunkCoords(x, z).chunkTileEntityMap.values()) {
					if (tile instanceof BlockJukebox.TileEntityJukebox jukebox && jukebox.func_145856_a/*getRecord*/() != null
							&& (!(jukebox instanceof IModernJukebox modern) || modern.etfuturum$isPlaying()) && isNear(jukebox)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	private boolean isNear(TileEntity tile) {
		return !tile.isInvalid() && getDistanceSq(tile.xCoord + 0.5D, tile.yCoord + 0.5D, tile.zCoord + 0.5D) < JUKEBOX_RANGE * JUKEBOX_RANGE;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		if (!worldObj.isRemote) {
			return;
		}
		if (ticksExisted % 5 == 0) {
			hearsMusic = hasState(DANCING) && JukeboxMusic.isPlayingNear(posX, posY, posZ, JUKEBOX_RANGE);
		}
		prevHoldTicks = holdTicks;
		holdTicks = MathHelper.clamp_int(holdTicks + (getHeldItem() == null ? -1 : 1), 0, HOLD_TICKS);
		prevSpinTicks = spinTicks;
		if (isDancing()) {
			danceTicks++;
			spinTicks = MathHelper.clamp_int(spinTicks + (isSpinning() ? 1 : -1), 0, SPIN_TICKS);
		} else {
			danceTicks = spinTicks = prevSpinTicks = 0;
		}
	}

	public boolean isSpinning() {
		return danceTicks % DANCE_TICKS < SPIN_TICKS;
	}

	public float getSpinProgress(float partialTicks) {
		return (prevSpinTicks + (spinTicks - prevSpinTicks) * partialTicks) / SPIN_TICKS;
	}

	public float getHoldProgress(float partialTicks) {
		return (prevHoldTicks + (holdTicks - prevHoldTicks) * partialTicks) / HOLD_TICKS;
	}

	/* Items */

	/**
	 * Damaged tools and items with another name are the same item, but another potion is not.
	 */
	private boolean wants(ItemStack stack) {
		ItemStack held = getHeldItem();
		if (held == null || stack.getItem() != held.getItem() || stack.getHasSubtypes() && stack.getItemDamage() != held.getItemDamage()) {
			return false;
		}
		return collected == null || canStack(collected, stack);
	}

	private static boolean canStack(ItemStack stack, ItemStack other) {
		return stack.stackSize < stack.getMaxStackSize() && stack.isItemEqual(other) && ItemStack.areItemStackTagsEqual(stack, other);
	}

	private boolean canPickUp(EntityItem item) {
		return item.isEntityAlive() && item.getEntityItem() != null && wants(item.getEntityItem());
	}

	private boolean isAllowedToCollect() {
		return pickupCooldown == 0 && getHeldItem() != null && isEntityAlive() && worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")
				&& (collected == null || collected.stackSize < collected.getMaxStackSize());
	}

	@SuppressWarnings("unchecked")
	private void pickUpItems() {
		if (!isAllowedToCollect()) {
			return;
		}
		for (EntityItem item : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(1, 1, 1))) {
			if (item.delayBeforeCanPickup > 0 || !canPickUp(item)) {
				continue;
			}
			ItemStack stack = item.getEntityItem();
			int count = Math.min(stack.stackSize, stack.getMaxStackSize() - (collected == null ? 0 : collected.stackSize));
			if (collected == null) {
				collected = stack.copy();
				collected.stackSize = count;
			} else {
				collected.stackSize += count;
			}
			onItemPickup(item, count);
			if (count == stack.stackSize) {
				item.setDead();
			} else {
				ItemStack rest = stack.copy();
				rest.stackSize -= count;
				item.setEntityItemStack(rest);
			}
		}
	}

	private void throwItemTo(Vec3 target) {
		ItemStack stack = collected.splitStack(1);
		if (collected.stackSize <= 0) {
			collected = null;
		}
		Vec3 direction = Vec3.createVectorHelper(target.xCoord - posX, target.yCoord + 1 - posY, target.zCoord - posZ).normalize();
		EntityItem item = new EntityItem(worldObj, posX, posY + getEyeHeight() - 0.2D, posZ, stack);
		item.motionX = direction.xCoord * 0.2D;
		item.motionY = direction.yCoord * 0.3D;
		item.motionZ = direction.zCoord * 0.2D;
		item.delayBeforeCanPickup = 10;
		OverworldAdvancementHandler.onAllayGives(item, stack, isNoteBlockLiked() ? getLikedPlayer() : null);
		worldObj.spawnEntityInWorld(item);
		if (worldObj.getTotalWorldTime() % 7 == 0 && rand.nextFloat() < 0.9F) {
			playSound(getSound("item_thrown"), 1, THROW_PITCHES[rand.nextInt(THROW_PITCHES.length)]);
		}
	}

	private void dropCollectedItems() {
		if (collected != null) {
			entityDropItem(collected, 0);
			collected = null;
		}
	}

	private void dropAllItems() {
		dropCollectedItems();
		if (getHeldItem() != null) {
			entityDropItem(getHeldItem(), 0);
			setCurrentItemOrArmor(0, null);
		}
	}

	@Override
	protected void dropEquipment(boolean hitByPlayer, int looting) {
		dropAllItems();
		super.dropEquipment(hitByPlayer, looting);
	}

	@Override
	public void onDeath(DamageSource source) {
		super.onDeath(source);
		if (!worldObj.isRemote) {
			// The items belong to someone, they also drop if mobs have no loot
			dropAllItems();
		}
	}

	@Override
	protected boolean interact(EntityPlayer player) {
		ItemStack given = player.getHeldItem();
		ItemStack held = getHeldItem();
		if (given != null && given.getItem() == ModItems.AMETHYST_SHARD.get() && isDancing() && hasState(CAN_DUPLICATE)) {
			if (!worldObj.isRemote) {
				duplicate();
				consume(player, given);
			}
			return true;
		}
		if (held == null && given != null && !(given.getItem() == Items.name_tag && given.hasDisplayName())) {
			if (!worldObj.isRemote) {
				ItemStack item = given.copy();
				item.stackSize = 1;
				setCurrentItemOrArmor(0, item);
				consume(player, given);
				likedPlayer = player.getUniqueID();
				playSound(getSound("item_given"), 2, 1);
			}
			return true;
		}
		if (held != null && given == null) {
			if (!worldObj.isRemote) {
				setCurrentItemOrArmor(0, null);
				playSound(getSound("item_taken"), 2, 1);
				dropCollectedItems();
				likedPlayer = null;
				if (!player.inventory.addItemStackToInventory(held)) {
					player.dropPlayerItemWithRandomChoice(held, false);
				}
				player.inventoryContainer.detectAndSendChanges();
			}
			return true;
		}
		return super.interact(player);
	}

	private static void consume(EntityPlayer player, ItemStack stack) {
		if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
			player.destroyCurrentEquippedItem();
		}
	}

	private void duplicate() {
		EntityAllay allay = new EntityAllay(worldObj);
		allay.setLocationAndAngles(posX, posY, posZ, rotationYaw, 0);
		allay.setDuplicationCooldown(DUPLICATION_COOLDOWN);
		setDuplicationCooldown(DUPLICATION_COOLDOWN);
		worldObj.spawnEntityInWorld(allay);
		worldObj.setEntityState(this, DUPLICATED_EVENT);
		playSound(Reference.MCAssetVer + ":block.amethyst_block.chime", 2, 1);
	}

	@Override
	public void handleHealthUpdate(byte event) {
		if (event == DUPLICATED_EVENT) {
			for (int i = 0; i < 3; i++) {
				worldObj.spawnParticle("heart", posX + (rand.nextFloat() * 2 - 1) * width, posY + 0.5D + rand.nextFloat() * height, posZ + (rand.nextFloat() * 2 - 1) * width,
						rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
			}
		} else {
			super.handleHealthUpdate(event);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		Entity attacker = source.getEntity();
		if (attacker instanceof EntityPlayer && attacker.getUniqueID().equals(likedPlayer)) {
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}

	/* Where to bring the items */

	private EntityPlayer getLikedPlayer() {
		EntityPlayer player = likedPlayer == null ? null : worldObj.func_152378_a/*getPlayerEntityByUUID*/(likedPlayer);
		return player != null && player.isEntityAlive() && !SpectatorMode.isSpectator(player) && getDistanceSqToEntity(player) < PLAYER_RANGE * PLAYER_RANGE ? player : null;
	}

	private boolean isNoteBlockLiked() {
		if (noteBlock == null) {
			return false;
		}
		int x = noteBlock.getX();
		int y = noteBlock.getY();
		int z = noteBlock.getZ();
		if (noteBlockTicks > 0 && noteBlockDimension == worldObj.provider.dimensionId && getDistanceSq(x, y, z) < NOTE_BLOCK_RANGE * NOTE_BLOCK_RANGE
				&& (!worldObj.blockExists(x, y, z) || worldObj.getBlock(x, y, z) == Blocks.noteblock)) {
			return true;
		}
		noteBlock = null;
		return false;
	}

	/**
	 * @return null if nobody wants its items
	 */
	private Vec3 getDeliveryPosition() {
		if (isNoteBlockLiked()) {
			return Vec3.createVectorHelper(noteBlock.getX() + 0.5D, noteBlock.getY() + 1.5D, noteBlock.getZ() + 0.5D);
		}
		EntityPlayer player = getLikedPlayer();
		return player == null ? null : Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
	}

	/* Vibrations */

	@Override
	public double getListenerX() {
		return posX;
	}

	@Override
	public double getListenerY() {
		return posY + getEyeHeight();
	}

	@Override
	public double getListenerZ() {
		return posZ;
	}

	@Override
	public int getListenerRadius() {
		return 16;
	}

	@Override
	public boolean isListening() {
		return !isDead && worldObj.getEntityByID(getEntityId()) == this;
	}

	@Override
	public boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source) {
		return event == VibrationEvent.NOTE_BLOCK_PLAY && isEntityAlive() && (!isNoteBlockLiked() || noteBlock.equals(new BlockPos(x, y, z)));
	}

	@Override
	public void scheduleVibration(VibrationEvent event, double x, double y, double z, Entity source) {
		receiver.schedule(worldObj, event, x, y, z, source);
	}

	@Override
	public void onVibrationArrived(VibrationEvent event, int x, int y, int z, Entity source) {
		BlockPos position = new BlockPos(x, y, z);
		if (!isNoteBlockLiked() || noteBlock.equals(position)) {
			noteBlock = position;
			noteBlockDimension = worldObj.provider.dimensionId;
			noteBlockTicks = NOTE_BLOCK_TICKS;
		}
	}

	/* Sounds */

	private static String getSound(String name) {
		return Reference.MCAssetVer + ":entity.allay." + name;
	}

	@Override
	protected String getLivingSound() {
		return getSound(getHeldItem() == null ? "ambient_without_item" : "ambient_with_item");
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
	protected float getSoundVolume() {
		return 0.4F;
	}

	private class PanicTask extends EntityAIPanic {

		private PanicTask() {
			super(EntityAllay.this, PANIC_SPEED);
		}

		@Override
		public void startExecuting() {
			super.startExecuting();
			setState(DANCING, false);
		}
	}

	private class CollectTask extends EntityAIBase {

		private static final int SEARCH_INTERVAL = 20;
		private static final int PATH_INTERVAL = 10;
		private static final int SEARCH_HEIGHT = 16;
		/** So it doesn't forget about its player because of an item that it can't reach. */
		private static final int GIVE_UP_TICKS = 200;
		private static final int GIVEN_UP_COOLDOWN = 100;

		private EntityItem item;
		private int nextSearch;
		private int nextPath;
		private int ticks;

		private CollectTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			if (ticksExisted < nextSearch || !isAllowedToCollect()) {
				return false;
			}
			nextSearch = ticksExisted + SEARCH_INTERVAL;
			item = findItem();
			return item != null;
		}

		@SuppressWarnings("unchecked")
		private EntityItem findItem() {
			EntityItem nearest = null;
			double nearestDistance = ITEM_RANGE * ITEM_RANGE;
			for (EntityItem other : (List<EntityItem>) worldObj.getEntitiesWithinAABB(EntityItem.class, boundingBox.expand(ITEM_RANGE, SEARCH_HEIGHT, ITEM_RANGE))) {
				double distance = getDistanceSqToEntity(other);
				if (distance < nearestDistance && canPickUp(other) && canEntityBeSeen(other)) {
					nearest = other;
					nearestDistance = distance;
				}
			}
			return nearest;
		}

		@Override
		public void startExecuting() {
			ticks = 0;
			nextPath = 0;
		}

		@Override
		public boolean continueExecuting() {
			if (ticks > GIVE_UP_TICKS) {
				nextSearch = ticksExisted + GIVEN_UP_COOLDOWN;
				return false;
			}
			if (isAllowedToCollect() && !canPickUp(item)) {
				item = findItem();
				ticks = nextPath = 0;
			}
			return item != null && isAllowedToCollect() && getDistanceSqToEntity(item) < ITEM_RANGE * ITEM_RANGE;
		}

		@Override
		public void updateTask() {
			ticks++;
			getLookHelper().setLookPositionWithEntity(item, 30, 30);
			if (--nextPath <= 0) {
				nextPath = PATH_INTERVAL;
				getNavigator().tryMoveToXYZ(item.posX, item.boundingBox.minY, item.posZ, COLLECT_SPEED);
			}
		}

		@Override
		public void resetTask() {
			item = null;
			getNavigator().clearPathEntity();
		}
	}

	private class DeliverTask extends EntityAIBase {

		private static final double THROW_DISTANCE = 3;
		private static final int PATH_INTERVAL = 10;

		private int nextPath;

		private DeliverTask() {
			setMutexBits(3);
		}

		@Override
		public boolean shouldExecute() {
			return collected != null && getDeliveryPosition() != null;
		}

		@Override
		public void startExecuting() {
			nextPath = 0;
		}

		@Override
		public void updateTask() {
			Vec3 target = getDeliveryPosition();
			if (target == null || collected == null) {
				return;
			}
			getLookHelper().setLookPosition(target.xCoord, target.yCoord, target.zCoord, 30, 30);
			if (target.distanceTo(Vec3.createVectorHelper(posX, posY + getEyeHeight(), posZ)) < THROW_DISTANCE) {
				getNavigator().clearPathEntity();
				throwItemTo(target);
				pickupCooldown = PICKUP_COOLDOWN;
			} else if (--nextPath <= 0) {
				nextPath = PATH_INTERVAL;
				getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, DELIVER_SPEED);
			}
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}
	}

	private class StayCloseTask extends EntityAIBase {

		private static final double START_DISTANCE = 16;
		private static final double STOP_DISTANCE = 4;
		private static final int PATH_INTERVAL = 10;

		private int nextPath;

		private StayCloseTask() {
			setMutexBits(3);
		}

		private boolean isFartherThan(double distance) {
			Vec3 target = getDeliveryPosition();
			return target != null && getDistanceSq(target.xCoord, target.yCoord, target.zCoord) > distance * distance;
		}

		@Override
		public boolean shouldExecute() {
			return !getLeashed() && isFartherThan(START_DISTANCE);
		}

		@Override
		public boolean continueExecuting() {
			return !getLeashed() && isFartherThan(STOP_DISTANCE);
		}

		@Override
		public void startExecuting() {
			nextPath = 0;
		}

		@Override
		public void updateTask() {
			Vec3 target = getDeliveryPosition();
			if (target == null) {
				return;
			}
			getLookHelper().setLookPosition(target.xCoord, target.yCoord, target.zCoord, 30, 30);
			if (--nextPath <= 0) {
				nextPath = PATH_INTERVAL;
				getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, DELIVER_SPEED);
			}
		}

		@Override
		public void resetTask() {
			getNavigator().clearPathEntity();
		}
	}

	private class FlyAroundTask extends EntityAIBase {

		private final WalkLimit limit = new WalkLimit();
		private static final int RANGE = 10;
		private static final int HEIGHT = 7;
		private static final int OFFSET = -2;
		private static final int MIN_REST = 30;

		private Vec3 target;
		private int restUntil;

		private FlyAroundTask() {
			setMutexBits(1);
		}

		@Override
		public boolean shouldExecute() {
			if (ticksExisted < restUntil) {
				return false;
			}
			if (rand.nextInt(5) < 2) {
				restUntil = ticksExisted + MIN_REST + rand.nextInt(MIN_REST);
				return false;
			}
			Vec3 look = getLookVec();
			target = AirPositions.findAnywhere(EntityAllay.this, RANGE, HEIGHT, OFFSET, look.xCoord, look.zCoord, Math.PI / 2);
			return target != null;
		}

		@Override
		public void startExecuting() {
			limit.start(EntityAllay.this);
			getNavigator().tryMoveToXYZ(target.xCoord, target.yCoord, target.zCoord, 1);
		}

		@Override
		public boolean continueExecuting() {
			return limit.isWalking(EntityAllay.this);
		}

		@Override
		public void resetTask() {
			limit.stop(EntityAllay.this);
		}
	}
}
