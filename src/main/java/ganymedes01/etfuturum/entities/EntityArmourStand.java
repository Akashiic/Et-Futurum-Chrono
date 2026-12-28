package ganymedes01.etfuturum.entities;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.core.utils.EquipmentSlots;
import ganymedes01.etfuturum.enchantment.Curse;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

public class EntityArmourStand extends EntityLiving {

	private static final Rotations DEFAULT_HEAD_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
	private static final Rotations DEFAULT_BODY_ROTATION = new Rotations(0.0F, 0.0F, 0.0F);
	private static final Rotations DEFAULT_LEFTARM_ROTATION = new Rotations(-10.0F, 0.0F, -10.0F);
	private static final Rotations DEFAULT_RIGHTARM_ROTATION = new Rotations(-15.0F, 0.0F, 10.0F);
	private static final Rotations DEFAULT_LEFTLEG_ROTATION = new Rotations(-1.0F, 0.0F, -1.0F);
	private static final Rotations DEFAULT_RIGHTLEG_ROTATION = new Rotations(1.0F, 0.0F, 1.0F);
	private static final int WATCHER_FLAGS = 30;
	private static final int FLAG_SMALL = 1;
	private static final int FLAG_NO_GRAVITY = 2;
	private static final int FLAG_ARMS = 4;
	private static final int FLAG_NO_BASE_PLATE = 8;
	private static final int FLAG_MARKER = 16;
	private static final int DISABLE_TAKING_OFFSET = 8;
	private static final int DISABLE_PUTTING_OFFSET = 16;
	private static final byte STATE_HIT = 32;
	private static final int MAX_HIT_INTERVAL = 5;
	private static final float WIDTH = 0.5F;
	private static final float HEIGHT = 1.975F;
	private static final float SMALL_EYE_HEIGHT = 0.9875F;
	private static final double MAX_CART_DISTANCE_SQ = 0.2D;
	private static final double MIN_RENDER_SIZE = 4;

	private int disabledSlots;
	private long lastHit;
	private Rotations headRotation;
	private Rotations bodyRotation;
	private Rotations leftArmRotation;
	private Rotations rightArmRotation;
	private Rotations leftLegRotation;
	private Rotations rightLegRotation;

	public EntityArmourStand(World world) {
		super(world);
		headRotation = DEFAULT_HEAD_ROTATION;
		bodyRotation = DEFAULT_BODY_ROTATION;
		leftArmRotation = DEFAULT_LEFTARM_ROTATION;
		rightArmRotation = DEFAULT_RIGHTARM_ROTATION;
		leftLegRotation = DEFAULT_LEFTLEG_ROTATION;
		rightLegRotation = DEFAULT_RIGHTLEG_ROTATION;
		stepHeight = 0;
		setSize(WIDTH, HEIGHT);
	}

	public EntityArmourStand(World world, double posX, double posY, double posZ) {
		this(world);
		setPosition(posX, posY, posZ);
	}

	@Override
	protected void entityInit() {
		super.entityInit();
		addRotationsToDataWatcher(12, DEFAULT_HEAD_ROTATION);
		addRotationsToDataWatcher(15, DEFAULT_BODY_ROTATION);
		addRotationsToDataWatcher(18, DEFAULT_LEFTARM_ROTATION);
		addRotationsToDataWatcher(21, DEFAULT_RIGHTARM_ROTATION);
		addRotationsToDataWatcher(24, DEFAULT_LEFTLEG_ROTATION);
		addRotationsToDataWatcher(27, DEFAULT_RIGHTLEG_ROTATION);
		dataWatcher.addObject(WATCHER_FLAGS, (byte) 0);
		func_110163_bv(); // enablePersistence
	}

	private void addRotationsToDataWatcher(int index, Rotations rotations) {
		dataWatcher.addObject(index, rotations.getX());
		dataWatcher.addObject(index + 1, rotations.getY());
		dataWatcher.addObject(index + 2, rotations.getZ());
	}

	@Override
	protected void updateEntityActionState() {
	}

	@Override
	public ItemStack getPickedResult(MovingObjectPosition target) {
		return new ItemStack(ModItems.WOODEN_ARMORSTAND.get());
	}

	public ItemStack getCurrentArmor(int slotIn) {
		return getEquipmentInSlot(slotIn + 1);
	}

	@Override
	public void writeEntityToNBT(NBTTagCompound nbt) {
		super.writeEntityToNBT(nbt);

		nbt.setBoolean("Invisible", isInvisible());
		nbt.setBoolean("Small", isSmall());
		nbt.setBoolean("ShowArms", getShowArms());
		nbt.setBoolean("NoGravity", hasNoGravity());
		nbt.setBoolean("NoBasePlate", hasNoBasePlate());
		nbt.setInteger("DisabledSlots", disabledSlots);
		if (isMarker()) {
			nbt.setBoolean("Marker", true);
		}
		nbt.setTag("Pose", readPoseFromNBT());
	}

	@Override
	public void readEntityFromNBT(NBTTagCompound nbt) {
		super.readEntityFromNBT(nbt);

		setInvisible(nbt.getBoolean("Invisible"));
		setSmall(nbt.getBoolean("Small"));
		setShowArms(nbt.getBoolean("ShowArms"));
		setNoGravity(nbt.getBoolean("NoGravity"));
		setNoBasePlate(nbt.getBoolean("NoBasePlate"));
		setStandFlag(FLAG_MARKER, nbt.getBoolean("Marker"));
		disabledSlots = nbt.getInteger("DisabledSlots");
		updateShape();
		NBTTagCompound nbttagcompound1 = nbt.getCompoundTag("Pose");
		writePoseToNBT(nbttagcompound1);
	}

	private void writePoseToNBT(NBTTagCompound tagCompound) {
		NBTTagList nbttaglist = tagCompound.getTagList("Head", 5);

		if (nbttaglist.tagCount() > 0)
			setHeadRotation(new Rotations(nbttaglist));
		else
			setHeadRotation(DEFAULT_HEAD_ROTATION);

		NBTTagList nbttaglist1 = tagCompound.getTagList("Body", 5);

		if (nbttaglist1.tagCount() > 0)
			setBodyRotation(new Rotations(nbttaglist1));
		else
			setBodyRotation(DEFAULT_BODY_ROTATION);

		NBTTagList nbttaglist2 = tagCompound.getTagList("LeftArm", 5);

		if (nbttaglist2.tagCount() > 0)
			setLeftArmRotation(new Rotations(nbttaglist2));
		else
			setLeftArmRotation(DEFAULT_LEFTARM_ROTATION);

		NBTTagList nbttaglist3 = tagCompound.getTagList("RightArm", 5);

		if (nbttaglist3.tagCount() > 0)
			setRightArmRotation(new Rotations(nbttaglist3));
		else
			setRightArmRotation(DEFAULT_RIGHTARM_ROTATION);

		NBTTagList nbttaglist4 = tagCompound.getTagList("LeftLeg", 5);

		if (nbttaglist4.tagCount() > 0)
			setLeftLegRotation(new Rotations(nbttaglist4));
		else
			setLeftLegRotation(DEFAULT_LEFTLEG_ROTATION);

		NBTTagList nbttaglist5 = tagCompound.getTagList("RightLeg", 5);

		if (nbttaglist5.tagCount() > 0)
			setRightLegRotation(new Rotations(nbttaglist5));
		else
			setRightLegRotation(DEFAULT_RIGHTLEG_ROTATION);
	}

	private NBTTagCompound readPoseFromNBT() {
		NBTTagCompound nbt = new NBTTagCompound();

		if (!DEFAULT_HEAD_ROTATION.equals(headRotation))
			nbt.setTag("Head", headRotation.writeToNBT());
		if (!DEFAULT_BODY_ROTATION.equals(bodyRotation))
			nbt.setTag("Body", bodyRotation.writeToNBT());
		if (!DEFAULT_LEFTARM_ROTATION.equals(leftArmRotation))
			nbt.setTag("LeftArm", leftArmRotation.writeToNBT());
		if (!DEFAULT_RIGHTARM_ROTATION.equals(rightArmRotation))
			nbt.setTag("RightArm", rightArmRotation.writeToNBT());
		if (!DEFAULT_LEFTLEG_ROTATION.equals(leftLegRotation))
			nbt.setTag("LeftLeg", leftLegRotation.writeToNBT());
		if (!DEFAULT_RIGHTLEG_ROTATION.equals(rightLegRotation))
			nbt.setTag("RightLeg", rightLegRotation.writeToNBT());

		return nbt;
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	protected void collideWithEntity(Entity entity) {
	}

	@Override
	protected void collideWithNearbyEntities() {
		List<Entity> list = worldObj.getEntitiesWithinAABBExcludingEntity(this, boundingBox);
		for (Entity entity : list) {
			if (entity instanceof EntityMinecart && ((EntityMinecart) entity).getMinecartType() == 0 && getDistanceSqToEntity(entity) <= MAX_CART_DISTANCE_SQ) {
				entity.applyEntityCollision(this);
			}
		}
	}

	@Override
	public boolean allowLeashing() {
		return false;
	}

	@Override
	public boolean canBeCollidedWith() {
		return super.canBeCollidedWith() && !isMarker();
	}

	@Override
	public void onStruckByLightning(EntityLightningBolt lightning) {
	}

	@Override
	public boolean isPotionApplicable(PotionEffect effect) {
		return false;
	}

	@Override
	public boolean interact(EntityPlayer player) {
		ItemStack held = player.getHeldItem();
		if (isMarker() || held != null && held.getItem() == Items.name_tag) {
			return super.interact(player);
		}
		return worldObj.isRemote || interact(player, getHeightLookedAt(player));
	}

	/**
	 * The server works it out by itself, so that clients can't pretend to click somewhere else, or as someone else.
	 */
	private double getHeightLookedAt(EntityPlayer player) {
		Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
		Vec3 look = player.getLookVec();
		double distance = eyes.distanceTo(Vec3.createVectorHelper(posX, posY + height / 2, posZ)) + width + height;
		Vec3 end = eyes.addVector(look.xCoord * distance, look.yCoord * distance, look.zCoord * distance);
		float border = EntityReach.getBorder(getCollisionBorderSize());
		MovingObjectPosition hit = boundingBox.expand(border, border, border).calculateIntercept(eyes, end);
		double y;
		if (hit != null) {
			y = hit.hitVec.yCoord;
		} else {
			//The player has turned since the click
			double horizontal = Math.sqrt(look.xCoord * look.xCoord + look.zCoord * look.zCoord);
			double away = Math.sqrt((posX - eyes.xCoord) * (posX - eyes.xCoord) + (posZ - eyes.zCoord) * (posZ - eyes.zCoord));
			y = horizontal < 0.01D ? eyes.yCoord : eyes.yCoord + look.yCoord / horizontal * away;
		}
		return MathHelper.clamp_double(y - posY, 0, height);
	}

	private boolean interact(EntityPlayer player, double clickedHeight) {
		if (!worldObj.isRemote) {
			int b0 = EquipmentSlots.HAND;
			ItemStack itemstack = player.getCurrentEquippedItem();
			if (itemstack != null) {
				b0 = Math.max(EquipmentSlots.getArmorSlot(itemstack, this), EquipmentSlots.HAND);
			}


			byte b1 = 0;
			boolean isSmall = isSmall();
			double d3 = isSmall ? clickedHeight * 2.0D : clickedHeight;

			if (d3 >= 0.1D && d3 < 0.1D + (isSmall ? 0.8D : 0.45D) && getEquipmentInSlot(1) != null)
				b1 = 1;
			else if (d3 >= 0.9D + (isSmall ? 0.3D : 0.0D) && d3 < 0.9D + (isSmall ? 1.0D : 0.7D) && getEquipmentInSlot(3) != null)
				b1 = 3;
			else if (d3 >= 0.4D && d3 < 0.4D + (isSmall ? 1.0D : 0.8D) && getEquipmentInSlot(2) != null)
				b1 = 2;
			else if (d3 >= 1.6D && getEquipmentInSlot(4) != null)
				b1 = 4;

			boolean flag2 = getEquipmentInSlot(b1) != null;

			if (isDisabled(b1)) {
				b1 = 0;
				flag2 = getEquipmentInSlot(b1) != null;
			}
			if (itemstack != null && isDisabled(b0))
				return true;
			if (itemstack != null)
				func_175422_a(player, b0);
			else if (flag2)
				func_175422_a(player, b1);

			return true;
		}
		return true;
	}

	private boolean isDisabled(int slot) {
		return (disabledSlots & 1 << slot) != 0 || slot == EquipmentSlots.HAND && !getShowArms();
	}

	private void func_175422_a(EntityPlayer player, int slot) {
		ItemStack itemstack = getEquipmentInSlot(slot);
		if ((disabledSlots & 1 << slot + (itemstack == null ? DISABLE_PUTTING_OFFSET : DISABLE_TAKING_OFFSET)) != 0) {
			return;
		}

		int j = player.inventory.currentItem;
		ItemStack itemstack1 = player.inventory.getStackInSlot(j);
		ItemStack itemstack2;

		if (player.capabilities.isCreativeMode && (itemstack == null || itemstack.getItem() == Item.getItemFromBlock(Blocks.air)) && itemstack1 != null) {
			itemstack2 = itemstack1.copy();
			itemstack2.stackSize = 1;
			setCurrentItemOrArmor(slot, itemstack2);
		} else if (itemstack1 != null && itemstack1.stackSize > 1) {
			if (itemstack == null) {
				itemstack2 = itemstack1.copy();
				itemstack2.stackSize = 1;
				setCurrentItemOrArmor(slot, itemstack2);
				itemstack1.stackSize--;
			}
		} else {
			setCurrentItemOrArmor(slot, itemstack1);
			player.inventory.setInventorySlotContents(j, itemstack);
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (isDead || worldObj.isRemote) {
			return false;
		}
		Entity attacker = source.getEntity();
		if (attacker instanceof EntityLiving && !worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
			return false;
		}
		if (source == DamageSource.outOfWorld) {
			destroy();
			return false;
		}
		if (isEntityInvulnerable() || isInvisible() || isMarker()) {
			return false;
		}
		if (source.isExplosion()) {
			breakApart();
			return false;
		}
		if (source == DamageSource.inFire) {
			if (isBurning()) {
				burn(0.15F);
			} else {
				setFire(5);
			}
			return false;
		}
		if (source == DamageSource.onFire && getHealth() > 0.5F) {
			burn(4);
			return false;
		}
		Entity direct = source.getSourceOfDamage();
		boolean breaksAtOnce = direct instanceof EntityArrow || direct instanceof EntityFireball || direct instanceof EntityAbstractWindCharge;
		EntityPlayer player = attacker instanceof EntityPlayer ? (EntityPlayer) attacker : null;
		if (!breaksAtOnce && (player == null || direct != player) || player != null && !player.capabilities.allowEdit) {
			return false;
		}
		if (player != null && player.capabilities.isCreativeMode) {
			playStandSound("break");
			spawnBreakParticles();
			destroy();
			return true;
		}
		long time = worldObj.getTotalWorldTime();
		if (time - lastHit > MAX_HIT_INTERVAL && !breaksAtOnce) {
			worldObj.setEntityState(this, STATE_HIT);
			VibrationManager.emit(VibrationEvent.ENTITY_DAMAGE, player);
			lastHit = time;
		} else {
			ItemStack stand = new ItemStack(ModItems.WOODEN_ARMORSTAND.get());
			if (hasCustomNameTag()) {
				stand.setStackDisplayName(getCustomNameTag());
			}
			entityDropItem(stand, 0);
			spawnBreakParticles();
			breakApart();
		}
		return true;
	}

	/**
	 * What nobody may change can't be broken there either.
	 */
	@Override
	public boolean hitByEntity(Entity entity) {
		return entity instanceof EntityPlayer && !worldObj.canMineBlock((EntityPlayer) entity, MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ));
	}

	private void burn(float damage) {
		float health = getHealth() - damage;
		if (health <= 0.5F) {
			breakApart();
		} else {
			setHealth(health);
			VibrationManager.emit(VibrationEvent.ENTITY_DAMAGE, this);
		}
	}

	private void breakApart() {
		playStandSound("break");
		for (int slot = 0; slot <= EquipmentSlots.HEAD; slot++) {
			ItemStack stack = getEquipmentInSlot(slot);
			setCurrentItemOrArmor(slot, null);
			if (stack != null && !Curse.vanishes(stack)) {
				entityDropItem(stack, 1);
			}
		}
		destroy();
	}

	private void destroy() {
		setDead();
		VibrationManager.emit(VibrationEvent.ENTITY_DIE, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handleHealthUpdate(byte state) {
		if (state == STATE_HIT) {
			worldObj.playSound(posX, posY, posZ, Reference.MCAssetVer + ":entity.armor_stand.hit", 0.3F, 1, false);
			lastHit = worldObj.getTotalWorldTime();
		} else {
			super.handleHealthUpdate(state);
		}
	}

	/**
	 * @return The ticks since the last hit
	 */
	@SideOnly(Side.CLIENT)
	public float getTimeSinceHit(float partialTicks) {
		return worldObj.getTotalWorldTime() - lastHit + partialTicks;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean isInRangeToRenderDist(double distanceSq) {
		double size = boundingBox.getAverageEdgeLength() * 4;
		size = (size == 0 ? MIN_RENDER_SIZE : size) * 64;
		return distanceSq < size * size;
	}

	private void playStandSound(String sound) {
		worldObj.playSoundEffect(posX, posY, posZ, Reference.MCAssetVer + ":entity.armor_stand." + sound, 1, 1);
	}

	/**
	 * MCP name: {@code getFallSoundString}
	 */
	@Override
	protected String func_146067_o(int damage) {
		return Reference.MCAssetVer + ":entity.armor_stand.fall";
	}

	private void spawnBreakParticles() {
		((WorldServer) worldObj).func_147487_a/*spawnParticle*/("blockcrack_" + Block.getIdFromBlock(Blocks.planks) + "_0", posX, posY + height * 2 / 3, posZ, 10,
				width / 4, height / 4, width / 4, 0.05D);
	}

	@Override
	protected float func_110146_f(float p_110146_1_, float p_110146_2_) {
		prevRenderYawOffset = prevRotationYaw;
		renderYawOffset = rotationYaw;
		return 0.0F;
	}

	@Override
	public float getEyeHeight() {
		return isMarker() ? 0 : isSmall() ? SMALL_EYE_HEIGHT : HEIGHT * 0.9F;
	}

	@Override
	public void moveEntityWithHeading(float p_70612_1_, float p_70612_2_) {
		if (hasPhysics())
			super.moveEntityWithHeading(p_70612_1_, p_70612_2_);
	}

	@Override
	public void onUpdate() {
		updateShape();
		super.onUpdate();
		Rotations rotations = getRotations(12);
		if (!headRotation.equals(rotations))
			setHeadRotation(rotations);

		Rotations rotations1 = getRotations(15);
		if (!bodyRotation.equals(rotations1))
			setBodyRotation(rotations1);

		Rotations rotations2 = getRotations(18);
		if (!leftArmRotation.equals(rotations2))
			setLeftArmRotation(rotations2);

		Rotations rotations3 = getRotations(21);
		if (!rightArmRotation.equals(rotations3))
			setRightArmRotation(rotations3);

		Rotations rotations4 = getRotations(24);
		if (!leftLegRotation.equals(rotations4))
			setLeftLegRotation(rotations4);

		Rotations rotations5 = getRotations(27);
		if (!rightLegRotation.equals(rotations5))
			setRightLegRotation(rotations5);
	}

	private Rotations getRotations(int index) {
		return new Rotations(dataWatcher.getWatchableObjectFloat(index), dataWatcher.getWatchableObjectFloat(index + 1), dataWatcher.getWatchableObjectFloat(index + 2));
	}

	private boolean hasPhysics() {
		return !isMarker() && !hasNoGravity();
	}

	private void updateShape() {
		noClip = !hasPhysics();
		float scale = isMarker() ? 0 : isSmall() ? 0.5F : 1;
		if (width != WIDTH * scale) {
			double x = posX;
			double y = posY;
			double z = posZ;
			setSize(WIDTH * scale, HEIGHT * scale);
			setPosition(x, y, z);
		}
	}

	@Override
	public boolean isChild() {
		return isSmall();
	}

	private boolean hasFlag(int flag) {
		return (dataWatcher.getWatchableObjectByte(WATCHER_FLAGS) & flag) != 0;
	}

	private void setStandFlag(int flag, boolean value) {
		byte flags = dataWatcher.getWatchableObjectByte(WATCHER_FLAGS);
		dataWatcher.updateObject(WATCHER_FLAGS, (byte) (value ? flags | flag : flags & ~flag));
	}

	private void setSmall(boolean isSmall) {
		setStandFlag(FLAG_SMALL, isSmall);
	}

	public boolean isSmall() {
		return hasFlag(FLAG_SMALL);
	}

	private void setNoGravity(boolean hasNoGravity) {
		setStandFlag(FLAG_NO_GRAVITY, hasNoGravity);
	}

	public boolean hasNoGravity() {
		return hasFlag(FLAG_NO_GRAVITY);
	}

	public void setShowArms(boolean showsArms) {
		setStandFlag(FLAG_ARMS, showsArms);
	}

	public boolean getShowArms() {
		return hasFlag(FLAG_ARMS);
	}

	public void setNoBasePlate(boolean hasNoBasePlate) {
		setStandFlag(FLAG_NO_BASE_PLATE, hasNoBasePlate);
	}

	public boolean hasNoBasePlate() {
		return hasFlag(FLAG_NO_BASE_PLATE);
	}

	/**
	 * Markers have no size, nothing can touch them.
	 */
	public boolean isMarker() {
		return hasFlag(FLAG_MARKER);
	}

	public void setHeadRotation(Rotations p_175415_1_) {
		headRotation = p_175415_1_;
		updateRotations(12, p_175415_1_);
	}

	public void setBodyRotation(Rotations p_175424_1_) {
		bodyRotation = p_175424_1_;
		updateRotations(15, p_175424_1_);
	}

	public void setLeftArmRotation(Rotations p_175405_1_) {
		leftArmRotation = p_175405_1_;
		updateRotations(18, p_175405_1_);
	}

	public void setRightArmRotation(Rotations p_175428_1_) {
		rightArmRotation = p_175428_1_;
		updateRotations(21, p_175428_1_);
	}

	public void setLeftLegRotation(Rotations p_175417_1_) {
		leftLegRotation = p_175417_1_;
		updateRotations(24, p_175417_1_);
	}

	public void setRightLegRotation(Rotations p_175427_1_) {
		rightLegRotation = p_175427_1_;
		updateRotations(27, p_175427_1_);
	}

	private void updateRotations(int index, Rotations rotations) {
		dataWatcher.updateObject(index, rotations.getX());
		dataWatcher.updateObject(index + 1, rotations.getY());
		dataWatcher.updateObject(index + 2, rotations.getZ());
	}

	public Rotations getHeadRotation() {
		return headRotation;
	}

	public Rotations getBodyRotation() {
		return bodyRotation;
	}

	public Rotations getLeftArmRotation() {
		return leftArmRotation;
	}

	public Rotations getRightArmRotation() {
		return rightArmRotation;
	}

	public Rotations getLeftLegRotation() {
		return leftLegRotation;
	}

	public Rotations getRightLegRotation() {
		return rightLegRotation;
	}

	@Override
	protected void updatePotionEffects() {
	}
}
