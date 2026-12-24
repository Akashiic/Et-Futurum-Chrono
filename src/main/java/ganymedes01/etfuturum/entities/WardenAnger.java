package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * How angry a warden is at each mob and player. It calms down by one every second.
 */
class WardenAnger {

	static final int AGITATED = 40;
	static final int ANGRY = 80;
	static final int MAX = 150;

	private static final int SEARCH_INTERVAL = 2;

	private final Predicate<Entity> filter;
	private final Map<EntityLivingBase, Integer> suspects = new HashMap<>();
	/** Those who are not in the world at the moment, or were not found yet after the warden was loaded. */
	private final Map<UUID, Integer> missing = new HashMap<>();
	private int searchDelay;

	WardenAnger(Predicate<Entity> filter) {
		this.filter = filter;
	}

	/**
	 * Has to be called once per second.
	 */
	void update(World world) {
		if (!missing.isEmpty() && --searchDelay <= 0) {
			searchDelay = SEARCH_INTERVAL;
			findMissing(world);
		}
		missing.values().removeIf(anger -> anger <= 1);
		missing.replaceAll((id, anger) -> anger - 1);
		for (Iterator<Map.Entry<EntityLivingBase, Integer>> iterator = suspects.entrySet().iterator(); iterator.hasNext(); ) {
			Map.Entry<EntityLivingBase, Integer> entry = iterator.next();
			EntityLivingBase entity = entry.getKey();
			int anger = entry.getValue() - 1;
			boolean isGone = world.getEntityByID(entity.getEntityId()) != entity;
			if (anger > 0 && !isGone && filter.test(entity)) {
				entry.setValue(anger);
				continue;
			}
			iterator.remove();
			if (anger > 0 && isGone && entity.getHealth() > 0) {
				missing.put(entity.getUniqueID(), anger);
			}
		}
	}

	private void findMissing(World world) {
		for (Object object : world.loadedEntityList) {
			if (object instanceof EntityLivingBase entity && missing.containsKey(entity.getUniqueID())) {
				suspects.put(entity, missing.remove(entity.getUniqueID()));
			}
		}
	}

	/**
	 * @return The new anger
	 */
	int increase(EntityLivingBase entity, int amount) {
		Integer known = suspects.get(entity);
		if (known == null) {
			known = missing.remove(entity.getUniqueID());
		}
		int anger = Math.min(MAX, (known == null ? 0 : known) + amount);
		suspects.put(entity, anger);
		return anger;
	}

	void clear(EntityLivingBase entity) {
		suspects.remove(entity);
	}

	int get(EntityLivingBase entity) {
		return suspects.getOrDefault(entity, 0);
	}

	int getHighest() {
		int highest = 0;
		for (int anger : suspects.values()) {
			highest = Math.max(highest, anger);
		}
		return highest;
	}

	/**
	 * @return Whom it suspects the most. The ones it is angry at come first, and players come before mobs.
	 */
	EntityLivingBase getMainSuspect() {
		EntityLivingBase main = null;
		for (EntityLivingBase entity : suspects.keySet()) {
			if (filter.test(entity) && (main == null || getPriority(entity) > getPriority(main))) {
				main = entity;
			}
		}
		return main;
	}

	private int getPriority(EntityLivingBase entity) {
		int anger = get(entity);
		return anger + (entity instanceof EntityPlayer ? MAX * 2 : 0) + (anger >= ANGRY ? MAX * 4 : 0);
	}

	NBTTagList write() {
		NBTTagList list = new NBTTagList();
		suspects.forEach((entity, anger) -> list.appendTag(write(entity.getUniqueID(), anger)));
		missing.forEach((id, anger) -> list.appendTag(write(id, anger)));
		return list;
	}

	private static NBTTagCompound write(UUID id, int anger) {
		NBTTagCompound nbt = new NBTTagCompound();
		nbt.setString("uuid", id.toString());
		nbt.setInteger("anger", anger);
		return nbt;
	}

	void read(NBTTagList list) {
		suspects.clear();
		missing.clear();
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound nbt = list.getCompoundTagAt(i);
			if (nbt.hasKey("uuid", Constants.NBT.TAG_STRING)) {
				try {
					missing.put(UUID.fromString(nbt.getString("uuid")), Math.min(MAX, nbt.getInteger("anger")));
				} catch (IllegalArgumentException e) {
					//Written by hand and not valid
				}
			}
		}
	}
}
