package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * Carries one of the riders behind the first one. It only exists as long as somebody sits on it.
 */
public class EntityMobSeat extends Entity {

	private static final int MOUNT = 16;
	private static final int SLOT = 17;

	private static final int MOVE_DELAY = 3;

	private EntityLiving mount;
	private int freeTicks;

	public EntityMobSeat(World world) {
		super(world);
		setSize(0, 0);
		noClip = true;
	}

	/**
	 * @param mount Has to be a {@link SeatedMount}
	 */
	EntityMobSeat(World world, EntityLiving mount, int slot) {
		this(world);
		this.mount = mount;
		dataWatcher.updateObject(MOUNT, mount.getEntityId());
		dataWatcher.updateObject(SLOT, slot);
		follow();
	}

	@Override
	protected void entityInit() {
		dataWatcher.addObject(MOUNT, 0);
		dataWatcher.addObject(SLOT, 0);
	}

	public EntityLiving getMount() {
		if (mount == null && worldObj.isRemote && worldObj.getEntityByID(dataWatcher.getWatchableObjectInt(MOUNT)) instanceof EntityLiving entity && entity instanceof SeatedMount) {
			mount = entity;
		}
		return mount;
	}

	/**
	 * Clients have to know first that the last rider left, else they would throw off the new one as well.
	 *
	 * @return If the rider can take the free place on the mob itself
	 */
	public boolean canMoveToFront() {
		return freeTicks >= MOVE_DELAY;
	}

	private void follow() {
		prevPosX = lastTickPosX = posX;
		prevPosY = lastTickPosY = posY;
		prevPosZ = lastTickPosZ = posZ;
		setPosition(mount.posX, mount.boundingBox.maxY, mount.posZ);
		prevRotationYaw = rotationYaw = mount.rotationYaw;
	}

	@Override
	public void onUpdate() {
		if (getMount() != null && !mount.isDead) {
			follow();
		} else if (!worldObj.isRemote) {
			setDead();
		}
		freeTicks = mount != null && mount.riddenByEntity == null ? freeTicks + 1 : 0;
		if (!worldObj.isRemote && riddenByEntity == null) {
			setDead();
		}
	}

	@Override
	public void updateRiderPosition() {
		if (riddenByEntity != null && getMount() != null) {
			((SeatedMount) mount).placeRider(riddenByEntity, dataWatcher.getWatchableObjectInt(SLOT));
		}
	}

	/**
	 * The client moves it with the mob instead.
	 */
	@Override
	public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int increments) {
		if (getMount() == null) {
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
