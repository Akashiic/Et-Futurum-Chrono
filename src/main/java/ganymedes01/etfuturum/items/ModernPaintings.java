package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.entity.item.EntityPainting.EnumArt;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.EnumHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The paintings that were added by newer versions, and the items that always place the same painting.
 */
public final class ModernPaintings {

	/** The names in the newer version, for all paintings that it has. */
	private static final Map<EnumArt, String> NAMES = new HashMap<>();
	private static final List<EnumArt> NOT_PLACEABLE = new ArrayList<>();

	/** The tags of an item that has data for the entity it places, like in the versions after this one. */
	private static final String ENTITY_TAG = "EntityTag";
	private static final String ART_TAG = "Motive";
	private static final int PIXELS_PER_BLOCK = 16;

	private ModernPaintings() {
	}

	/**
	 * Has to be called on both sides before there is a world.
	 */
	public static void register() {
		for (EnumArt art : EnumArt.values()) {
			if (art.ordinal() <= EnumArt.DonkeyKong.ordinal()) {
				NAMES.put(art, getModernName(art.title));
			}
		}
		add("Baroque", 2, 2);
		add("Humble", 2, 2);
		add("Meditative", 1, 1);
		add("PrairieRide", 1, 2);
		add("Unpacked", 4, 4);
		add("Backyard", 3, 4);
		add("Bouquet", 3, 3);
		add("Cavebird", 3, 3);
		add("Changing", 4, 2);
		add("Cotan", 3, 3);
		add("Endboss", 3, 3);
		add("Fern", 3, 3);
		add("Finding", 4, 2);
		add("Lowmist", 4, 2);
		add("Orb", 4, 4);
		add("Owlemons", 3, 3);
		add("Passage", 4, 2);
		add("Pond", 3, 4);
		add("Sunflowers", 3, 3);
		add("Tides", 3, 3);
		add("Dennis", 3, 3);
		//These can only be placed with an item that has the painting in its NBT
		NOT_PLACEABLE.add(add("Earth", 2, 2));
		NOT_PLACEABLE.add(add("Wind", 2, 2));
		NOT_PLACEABLE.add(add("Water", 2, 2));
		NOT_PLACEABLE.add(add("Fire", 2, 2));
	}

	/**
	 * @param title The packet that sends a painting only allows 13 letters
	 */
	private static EnumArt add(String title, int width, int height) {
		EnumArt art = getByTitle(title);
		if (art == null) {
			art = EnumHelper.addArt(title, title, width * PIXELS_PER_BLOCK, height * PIXELS_PER_BLOCK, 0, 0);
			NAMES.put(art, getModernName(title));
		}
		return art;
	}

	private static String getModernName(String title) {
		return title.replaceAll("(?<=[a-z])(?=[A-Z])", "_").toLowerCase(Locale.ROOT);
	}

	private static EnumArt getByTitle(String title) {
		for (EnumArt art : EnumArt.values()) {
			if (art.title.equals(title)) {
				return art;
			}
		}
		return null;
	}

	/**
	 * @return The name of the painting in the newer version, or null if it is from another mod
	 */
	public static String getName(EnumArt art) {
		return NAMES.get(art);
	}

	/**
	 * Only the biggest of the paintings that fit are chosen, unlike in older versions.
	 */
	public static void keepChoices(List<EnumArt> fitting) {
		fitting.removeAll(NOT_PLACEABLE);
		int biggest = fitting.stream().mapToInt(ModernPaintings::getArea).max().orElse(0);
		fitting.removeIf(art -> getArea(art) < biggest);
	}

	private static int getArea(EnumArt art) {
		return art.sizeX * art.sizeY;
	}

	/**
	 * @return The painting that this item always places, or null if it is a random one
	 */
	public static EnumArt getArt(ItemStack stack) {
		if (stack.getItem() != Items.painting || !stack.hasTagCompound() || !stack.getTagCompound().hasKey(ENTITY_TAG)) {
			return null;
		}
		return getByTitle(stack.getTagCompound().getCompoundTag(ENTITY_TAG).getString(ART_TAG));
	}

	private static ItemStack createItem(EnumArt art) {
		NBTTagCompound entity = new NBTTagCompound();
		entity.setString(ART_TAG, art.title);
		ItemStack stack = new ItemStack(Items.painting);
		stack.setTagCompound(new NBTTagCompound());
		stack.getTagCompound().setTag(ENTITY_TAG, entity);
		return stack;
	}

	/**
	 * The items for the creative inventory, from the smallest to the biggest painting.
	 */
	public static List<ItemStack> createItems() {
		List<EnumArt> arts = new ArrayList<>(NAMES.keySet());
		arts.removeAll(NOT_PLACEABLE);
		return createItems(arts);
	}

	/**
	 * The paintings that are never chosen at random, for the tab of the operators.
	 */
	public static List<ItemStack> createOperatorItems() {
		return createItems(new ArrayList<>(NOT_PLACEABLE));
	}

	private static List<ItemStack> createItems(List<EnumArt> arts) {
		arts.sort(Comparator.comparingInt(ModernPaintings::getArea).thenComparingInt(art -> art.sizeX).thenComparing(NAMES::get));
		List<ItemStack> items = new ArrayList<>();
		for (EnumArt art : arts) {
			items.add(createItem(art));
		}
		return items;
	}

	public static void addInformation(ItemStack stack, boolean creative, List<String> lines) {
		EnumArt art = getArt(stack);
		if (art == null) {
			if (creative) {
				lines.add(StatCollector.translateToLocal("painting.random"));
			}
			return;
		}
		String name = NAMES.get(art);
		if (name != null) {
			String key = "painting.minecraft." + name;
			lines.add(EnumChatFormatting.YELLOW + StatCollector.translateToLocal(key + ".title"));
			if (StatCollector.canTranslate(key + ".author")) {
				lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(key + ".author"));
			}
		}
		lines.add(EnumChatFormatting.WHITE + StatCollector.translateToLocalFormatted("painting.dimensions", art.sizeX / PIXELS_PER_BLOCK, art.sizeY / PIXELS_PER_BLOCK));
	}
}
