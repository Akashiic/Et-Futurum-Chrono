package ganymedes01.etfuturum.leash;

import ganymedes01.etfuturum.entities.EntityNewBoat;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

import java.util.UUID;

/**
 * The lead of a boat, which pulls it like a spring.
 */
public class BoatLeash {

	private static final String TAG = "Leash";
	private static final int DATA_HOLDER = 26;
	/** The lead doesn't pull up to this distance. */
	private static final double SLACK = 6;
	private static final int MAX_WAIT_TICKS = 100;
	private static final double DAMPENING = 0.11D;
	private static final float SLOWDOWN_WITH_PULL = 0.3F;
	private static final float TORQUE = 10;
	private static final float WATER_FRICTION = 0.8F;
	private static final float AIR_FRICTION = 0.91F;

	private final EntityNewBoat boat;
	private Entity holder;
	/** Set until the holder is found after loading. */
	private NBTTagCompound savedHolder;
	private double angularMomentum;

	public BoatLeash(EntityNewBoat boat) {
		this.boat = boat;
	}

	public void init() {
		boat.getDataWatcher().addObject(DATA_HOLDER, 0);
	}

	public Entity getHolder() {
		if (boat.worldObj.isRemote) {
			int id = boat.getDataWatcher().getWatchableObjectInt(DATA_HOLDER);
			if (id == 0) {
				holder = null;
			} else if (holder == null || holder.isDead || holder.getEntityId() != id) {
				holder = boat.worldObj.getEntityByID(id);
			}
		}
		return holder;
	}

	void setHolder(Entity entity) {
		holder = entity;
		savedHolder = null;
		boat.getDataWatcher().updateObject(DATA_HOLDER, entity.getEntityId());
	}

	void clear(boolean dropLead) {
		if (holder == null && savedHolder == null) {
			return;
		}
		holder = null;
		savedHolder = null;
		angularMomentum = 0;
		boat.getDataWatcher().updateObject(DATA_HOLDER, 0);
		if (dropLead) {
			boat.dropItem(Items.lead, 1);
		}
	}

	/**
	 * Called once the boat is gone.
	 */
	public void onDeath() {
		if (!boat.worldObj.isRemote) {
			clear(true);
		}
	}

	public void update() {
		if (boat.worldObj.isRemote) {
			return;
		}
		if (savedHolder != null) {
			restoreHolder();
		}
		if (holder == null) {
			return;
		}
		if (holder.isDead || holder.worldObj != boat.worldObj) {
			clear(true);
			return;
		}
		double distance = Leashes.getDistance(boat, holder);
		if (distance > Leashes.MAX_DISTANCE) {
			Leashes.playSound(holder, "item.lead.break");
			Leashes.untie(boat, true);
			return;
		}
		if (distance > SLACK - holder.width - boat.width) {
			pull();
		}
		boat.rotationYaw = MathHelper.wrapAngleTo180_float((float) (boat.rotationYaw - angularMomentum));
		angularMomentum *= boat.isInWater() ? WATER_FRICTION : AIR_FRICTION;
	}

	private void restoreHolder() {
		if (savedHolder.hasKey("UUIDMost")) {
			Entity found = Leashes.findHolder(boat, new UUID(savedHolder.getLong("UUIDMost"), savedHolder.getLong("UUIDLeast")));
			if (found != null) {
				setHolder(found);
			} else if (boat.ticksExisted > MAX_WAIT_TICKS) {
				clear(true);
			}
			return;
		}
		int x = savedHolder.getInteger("X");
		int y = savedHolder.getInteger("Y");
		int z = savedHolder.getInteger("Z");
		EntityLeashKnot knot = EntityLeashKnot.getKnotForBlock(boat.worldObj, x, y, z);
		setHolder(knot != null ? knot : EntityLeashKnot.func_110129_a/*createKnot*/(boat.worldObj, x, y, z));
	}

	private void pull() {
		float yaw = boat.rotationYaw * (float) Math.PI / 180;
		double leverX = -MathHelper.sin(yaw) * boat.width / 2;
		double leverZ = MathHelper.cos(yaw) * boat.width / 2;
		Vec3 force = Vec3.createVectorHelper(holder.posX - boat.posX - leverX, holder.boundingBox.minY + holder.height / 2 - boat.boundingBox.minY - boat.height / 2, holder.posZ - boat.posZ - leverZ);
		double distance = force.lengthVector();
		if (distance < SLACK) {
			return;
		}
		double scale = (distance - SLACK) / distance;
		if (boat.motionX * force.xCoord + boat.motionY * force.yCoord + boat.motionZ * force.zCoord >= 0) {
			scale *= SLOWDOWN_WITH_PULL;
		}
		double x = force.xCoord * scale;
		double y = force.yCoord * scale;
		double z = force.zCoord * scale;
		angularMomentum += TORQUE * (leverZ * x - leverX * z);
		boat.motionX += x * 0.8D + (holder.posX - holder.prevPosX - boat.motionX) * DAMPENING;
		boat.motionY += y * 0.2D + (holder.posY - holder.prevPosY - boat.motionY) * DAMPENING;
		boat.motionZ += z * 0.8D + (holder.posZ - holder.prevPosZ - boat.motionZ) * DAMPENING;
	}

	public void writeToNBT(NBTTagCompound nbt) {
		if (savedHolder != null) {
			nbt.setTag(TAG, savedHolder);
		} else if (holder != null) {
			NBTTagCompound tag = new NBTTagCompound();
			if (holder instanceof EntityLeashKnot knot) {
				tag.setInteger("X", knot.field_146063_b/*x*/);
				tag.setInteger("Y", knot.field_146064_c/*y*/);
				tag.setInteger("Z", knot.field_146062_d/*z*/);
			} else {
				tag.setLong("UUIDMost", holder.getUniqueID().getMostSignificantBits());
				tag.setLong("UUIDLeast", holder.getUniqueID().getLeastSignificantBits());
			}
			nbt.setTag(TAG, tag);
		}
	}

	public void readFromNBT(NBTTagCompound nbt) {
		if (nbt.hasKey(TAG)) {
			savedHolder = nbt.getCompoundTag(TAG);
		}
	}
}
