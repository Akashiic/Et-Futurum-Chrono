package ganymedes01.etfuturum.client.gui.modern;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;

import java.util.List;

/**
 * Where newer versions show each key binding.
 */
public final class KeyCategories {

	public static final String MOVEMENT = "key.categories.movement";
	public static final String INVENTORY = "key.categories.inventory";
	public static final String MISC = "key.categories.misc";
	public static final String CREATIVE = "key.categories.etfuturum.creative";
	private static final String STREAM = "key.categories.stream";
	/** The ones of other mods are after them */
	private static final List<String> ORDER = ImmutableList.of(MOVEMENT, MISC, "key.categories.multiplayer", "key.categories.gameplay", INVENTORY, CREATIVE);

	private KeyCategories() {
	}

	public static String get(String keyName, String category) {
		if (keyName.equals("key.sprint")) {
			return MOVEMENT;
		}
		return keyName.equals("key.drop") ? INVENTORY : category;
	}

	/**
	 * @return If it is only for the streams, which don't exist anymore
	 */
	public static boolean isHidden(KeyBinding key) {
		return key.getKeyCategory().equals(STREAM);
	}

	public static int compare(KeyBinding first, KeyBinding second) {
		String category = first.getKeyCategory();
		String otherCategory = second.getKeyCategory();
		if (category.equals(otherCategory)) {
			return I18n.format(first.getKeyDescription()).compareTo(I18n.format(second.getKeyDescription()));
		}
		int place = getPlace(category);
		int otherPlace = getPlace(otherCategory);
		if (place != otherPlace) {
			return Integer.compare(place, otherPlace);
		}
		int order = I18n.format(category).compareTo(I18n.format(otherCategory));
		return order == 0 ? category.compareTo(otherCategory) : order;
	}

	private static int getPlace(String category) {
		int index = ORDER.indexOf(category);
		return index < 0 ? ORDER.size() : index;
	}
}
