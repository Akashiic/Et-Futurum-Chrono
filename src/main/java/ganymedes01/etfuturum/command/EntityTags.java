package ganymedes01.etfuturum.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;

import java.util.ArrayList;
import java.util.List;

/**
 * The names the tag command gives to entities. Players keep them when they die.
 */
public class EntityTags {

	public static final int MAX_TAGS = 1024;
	private static final String KEY = "etfuturumTags";
	private static final int STRING_TYPE = 8;

	private EntityTags() {
	}

	private static NBTTagCompound getData(Entity entity) {
		NBTTagCompound data = entity.getEntityData();
		if (!(entity instanceof EntityPlayer)) {
			return data;
		}
		if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
			data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
		}
		return data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
	}

	/**
	 * @return A copy
	 */
	public static List<String> get(Entity entity) {
		List<String> tags = new ArrayList<>();
		if (entity.getEntityData().hasNoTags()) {
			return tags;
		}
		NBTTagList list = getData(entity).getTagList(KEY, STRING_TYPE);
		for (int i = 0; i < list.tagCount(); i++) {
			tags.add(list.getStringTagAt(i));
		}
		return tags;
	}

	public static boolean add(Entity entity, String tag) {
		List<String> tags = get(entity);
		return !tags.contains(tag) && tags.size() < MAX_TAGS && tags.add(tag) && set(entity, tags);
	}

	public static boolean remove(Entity entity, String tag) {
		List<String> tags = get(entity);
		return tags.remove(tag) && set(entity, tags);
	}

	private static boolean set(Entity entity, List<String> tags) {
		NBTTagList list = new NBTTagList();
		for (String tag : tags) {
			list.appendTag(new NBTTagString(tag));
		}
		getData(entity).setTag(KEY, list);
		return true;
	}
}
