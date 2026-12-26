package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.UUID;

/**
 * The one that a mob is angry at. It is known by its UUID, so a mob still finds it after the world was loaded again or after a player has respawned.
 */
public final class AngerTarget {

	private static final int SEARCH_INTERVAL = 20;

	private EntityLivingBase target;
	private UUID id;
	private long nextSearch;

	public void set(EntityLivingBase target) {
		this.target = target;
		id = target.getUniqueID();
		nextSearch = 0;
	}

	public void clear() {
		target = null;
		id = null;
	}

	public boolean isSet() {
		return id != null;
	}

	public boolean matches(Entity entity) {
		return id != null && id.equals(entity.getUniqueID());
	}

	/**
	 * @return Null if there is none, or if it is not in this world. It can be dead.
	 */
	public EntityLivingBase get(World world) {
		if (id == null) {
			return null;
		}
		boolean isGone = target == null || target.worldObj != world || target instanceof EntityPlayer && target.isDead;
		if (isGone && world.getTotalWorldTime() >= nextSearch) {
			nextSearch = world.getTotalWorldTime() + SEARCH_INTERVAL;
			EntityLivingBase found = find(world);
			if (found != null) {
				target = found;
			}
		}
		return target != null && target.worldObj == world ? target : null;
	}

	private EntityLivingBase find(World world) {
		EntityPlayer player = world.func_152378_a/*getPlayerByUUID*/(id);
		if (player != null) {
			return player;
		}
		for (Object entity : world.loadedEntityList) {
			if (entity instanceof EntityLivingBase living && id.equals(living.getUniqueID())) {
				return living;
			}
		}
		return null;
	}

	public void write(NBTTagCompound nbt, String name) {
		if (id != null) {
			nbt.setLong(name + "Most", id.getMostSignificantBits());
			nbt.setLong(name + "Least", id.getLeastSignificantBits());
		}
	}

	public void read(NBTTagCompound nbt, String name) {
		clear();
		nextSearch = 0;
		if (nbt.hasKey(name + "Most") && nbt.hasKey(name + "Least")) {
			id = new UUID(nbt.getLong(name + "Most"), nbt.getLong(name + "Least"));
		}
	}
}
