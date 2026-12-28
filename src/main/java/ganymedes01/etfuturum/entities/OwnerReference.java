package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.core.utils.Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Remembers which mob summoned an entity, also after the world was loaded again. Only for the server.
 */
public class OwnerReference {

	private static final String TAG = "Owner";
	private static final int SEARCH_INTERVAL = 40;

	private UUID id;
	private EntityLivingBase owner;
	private long nextSearch;

	public void set(@Nullable EntityLivingBase owner) {
		this.owner = owner;
		id = owner == null ? null : owner.getUniqueID();
	}

	public void copyFrom(OwnerReference other) {
		owner = other.owner;
		id = other.id;
	}

	@Nullable
	public UUID getId() {
		return id;
	}

	public boolean isEmpty() {
		return id == null;
	}

	public boolean isOwner(Entity entity) {
		return id != null && id.equals(entity.getUniqueID());
	}

	/**
	 * @return The owner, or null if there is none or it is not loaded
	 */
	@Nullable
	public EntityLivingBase get(World world) {
		if (owner != null && owner.isDead) {
			owner = null;
		}
		if (owner == null && id != null && world.getTotalWorldTime() >= nextSearch) {
			nextSearch = world.getTotalWorldTime() + SEARCH_INTERVAL;
			for (Object entity : world.loadedEntityList) {
				if (entity instanceof EntityLivingBase living && !living.isDead && id.equals(((Entity) entity).getUniqueID())) {
					owner = living;
					break;
				}
			}
		}
		return owner;
	}

	public void writeToNBT(NBTTagCompound nbt) {
		if (id != null) {
			nbt.setTag(TAG, Utils.createUUIDTag(id));
		}
	}

	public void readFromNBT(NBTTagCompound nbt) {
		owner = null;
		nextSearch = 0;
		id = nbt.hasKey(TAG) ? Utils.getUUIDFromTag(nbt.getCompoundTag(TAG)) : null;
	}
}
