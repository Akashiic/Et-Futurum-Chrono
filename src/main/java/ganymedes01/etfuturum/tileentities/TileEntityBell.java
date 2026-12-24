package ganymedes01.etfuturum.tileentities;

import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.potion.ModPotions;
import ganymedes01.etfuturum.world.raid.RaidMember;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.List;

public class TileEntityBell extends TileEntitySynced {

	public static final int EVENT_RING = 1;
	private static final int DURATION = 50;
	private static final int TICKS_BEFORE_RESONATION = 5;
	private static final int RESONATION_TICKS = 40;
	private static final int HEARING_RANGE = 32;
	private static final int GLOWING_RANGE = 48;
	private static final int GLOWING_TICKS = 60;

	private boolean powered;
	private int lastProjectile = -1;
	private int ticks = -1;
	/** How long it still sounds because of raiders, they glow after that. */
	private int resonationTicks;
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
		if (worldObj.isRemote) {
			return;
		}
		if (ticks == TICKS_BEFORE_RESONATION && resonationTicks == 0 && ModPotions.glowing != null && !findRaiders(HEARING_RANGE).isEmpty()) {
			resonationTicks = RESONATION_TICKS;
			worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, Reference.MCAssetVer + ":block.bell.resonate", 1, 1);
		} else if (resonationTicks > 0 && --resonationTicks == 0) {
			for (EntityLivingBase raider : findRaiders(GLOWING_RANGE)) {
				raider.addPotionEffect(new PotionEffect(ModPotions.glowing.id, GLOWING_TICKS));
			}
		}
	}

	@SuppressWarnings("unchecked")
	private List<EntityLivingBase> findRaiders(int range) {
		return worldObj.selectEntitiesWithinAABB(EntityLivingBase.class, AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1).expand(range, range, range),
				entity -> entity.isEntityAlive() && RaidMember.canBe(entity));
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
