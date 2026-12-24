package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Carries one of the players behind the first one. It only exists as long as somebody sits on it.
 */
public class EntityHappyGhastSeat extends Entity {

	private static final int GHAST = 16;
	private static final int SLOT = 17;

	private EntityHappyGhast ghast;

	public EntityHappyGhastSeat(World world) {
		super(world);
		setSize(0, 0);
		noClip = true;
	}

	EntityHappyGhastSeat(World world, EntityHappyGhast ghast, int slot) {
		this(world);
		this.ghast = ghast;
		dataWatcher.updateObject(GHAST, ghast.getEntityId());
		dataWatcher.updateObject(SLOT, slot);
		follow();
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(GHAST, 0);
		dataWatcher.addObject(SLOT, 0);
	}

	public EntityHappyGhast getGhast() {
		if (ghast == null && worldObj.isRemote && worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(GHAST)) instanceof EntityHappyGhast entity) {
			ghast = entity;
		}
		return ghast;
	}

	private void follow() {
		prevPosX = lastTickPosX = posX;
		prevPosY = lastTickPosY = posY;
		prevPosZ = lastTickPosZ = posZ;
		setPosition(ghast.posX, ghast.boundingBox.maxY, ghast.posZ);
		prevRotationYaw = rotationYaw = ghast.rotationYaw;
	}

	@Override
	public void onUpdate() {
		if (getGhast() != null && !ghast.isDead) {
			follow();
		} else if (!worldObj.isRemote) {
			setDead();
		}
		if (!worldObj.isRemote && riddenByEntity == null) {
			setDead();
		}
	}

	@Override
	public void updateRiderPosition() {
		if (riddenByEntity != null && getGhast() != null) {
			ghast.placeRider(riddenByEntity, dataWatcher.getWatchableObjectInt(SLOT));
		}
	}

	/**
	 * The client moves it with the ghast instead.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
		if (getGhast() == null) {
			super.setPositionAndRotation2(x, y, z, yaw, pitch, increments);
		}
	}

	@Override
	public boolean isEntityInvulnerable() {
		return true;
	}

	@Override
	protected boolean canTriggerWalking() {
		return false;
	}

	/**
	 * Neither the chunk nor the player saves it.
	 */
	@Override
	public boolean writeToNBTOptional(NBTTagCompound nbt) {
		return false;
	}

	@Override
	public boolean writeMountToNBT(NBTTagCompound nbt) {
		return false;
	}

	@Override
	protected void readEntityFromNBT(NBTTagCompound nbt) {
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound nbt) {
	}
}
