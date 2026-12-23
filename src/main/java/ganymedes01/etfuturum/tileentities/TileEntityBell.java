package ganymedes01.etfuturum.tileentities;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityBell extends TileEntitySynced {

	public static final int EVENT_RING = 1;
	private static final int DURATION = 50;

	private boolean powered;
	private int lastProjectile = -1;
	private int ticks = -1;
	private ForgeDirection hitSide = ForgeDirection.NORTH;

	/**
	 * @return If it has changed
	 */
	public boolean setPowered(boolean powered) {
		boolean changed = this.powered != powered;
		this.powered = powered;
		if (changed) {
			markDirty();
		}
		return changed;
	}

	public boolean wasHitBy(Entity projectile) {
		return lastProjectile == projectile.getEntityId();
	}

	public void setHitBy(Entity projectile) {
		lastProjectile = projectile.getEntityId();
	}

	/**
	 * @return The time since it was rung, or a negative number if it doesn't swing
	 */
	public float getTime(float partialTicks) {
		return ticks < 0 ? -1 : ticks + partialTicks;
	}

	/**
	 * @return The side it was hit from the last time
	 */
	public ForgeDirection getHitSide() {
		return hitSide;
	}

	@Override
	public boolean receiveClientEvent(int id, int value) {
		if (id != EVENT_RING) {
			return false;
		}
		ticks = 0;
		hitSide = ForgeDirection.getOrientation(value);
		return true;
	}

	@Override
	public boolean canUpdate() {
		return true;
	}

	@Override
	public void updateEntity() {
		if (ticks >= 0 && ++ticks >= DURATION) {
			ticks = -1;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound nbt) {
		super.writeToNBT(nbt);
		nbt.setBoolean("powered", powered);
	}

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		super.readFromNBT(nbt);
		powered = nbt.getBoolean("powered");
	}
}
