package ganymedes01.etfuturum.recipebook;

import net.minecraft.nbt.NBTTagCompound;

/**
 * What is saved in a player: the known items and which books are open.
 */
public final class PlayerRecipeBook {

	private static final String TAG_ITEMS = "Items";
	private static final String TAG_SETTINGS = "Settings";

	public final KnownItems items = new KnownItems();
	/** The flags of RecipeBookType. */
	public int settings;

	public boolean isEmpty() {
		return settings == 0 && items.isEmpty();
	}

	public NBTTagCompound write() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag(TAG_ITEMS, items.write());
		tag.setInteger(TAG_SETTINGS, settings);
		return tag;
	}

	public void read(NBTTagCompound tag) {
		items.read(tag.getCompoundTag(TAG_ITEMS));
		settings = tag.getInteger(TAG_SETTINGS);
	}
}
