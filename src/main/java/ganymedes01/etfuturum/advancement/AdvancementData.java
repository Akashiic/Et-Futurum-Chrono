package ganymedes01.etfuturum.advancement;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * What players have done for their advancements. They keep it when they die.
 */
final class AdvancementData {

	private AdvancementData() {
	}

	/**
	 * @return The one of the player, changes to it are saved
	 */
	static NBTTagCompound get(EntityPlayer player, String... path) {
		NBTTagCompound tag = getOrCreate(player.getEntityData(), EntityPlayer.PERSISTED_NBT_TAG);
		for (String name : path) {
			tag = getOrCreate(tag, name);
		}
		return tag;
	}

	private static NBTTagCompound getOrCreate(NBTTagCompound parent, String name) {
		NBTTagCompound tag = parent.getCompoundTag(name);
		parent.setTag(name, tag);
		return tag;
	}
}
