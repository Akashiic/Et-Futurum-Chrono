package ganymedes01.etfuturum.core.utils.helpers;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.common.util.Constants;

import java.util.Set;
import java.util.UUID;

/**
 * Saves the unique IDs of players and other entities.
 */
public final class EntityIds {

	private EntityIds() {
	}

	public static void write(NBTTagCompound nbt, String key, Set<UUID> ids) {
		NBTTagList list = new NBTTagList();
		for (UUID id : ids) {
			list.appendTag(new NBTTagString(id.toString()));
		}
		nbt.setTag(key, list);
	}

	public static void read(NBTTagCompound nbt, String key, Set<UUID> ids) {
		ids.clear();
		NBTTagList list = nbt.getTagList(key, Constants.NBT.TAG_STRING);
		for (int i = 0; i < list.tagCount(); i++) {
			try {
				ids.add(UUID.fromString(list.getStringTagAt(i)));
			} catch (IllegalArgumentException ignored) {
				//Not written by this class, so nobody is meant by it
			}
		}
	}
}
