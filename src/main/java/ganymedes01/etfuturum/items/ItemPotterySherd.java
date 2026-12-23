package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.Arrays;

/**
 * Used to craft decorated pots. The metadata is the index of the pattern.
 */
public class ItemPotterySherd extends BaseSubtypesItem {

	/** The name of a side that has no pattern. */
	public static final String BRICK = "brick";
	public static final String[] PATTERNS = {"angler", "archer", "arms_up", "blade", "brewer", "burn", "danger", "explorer", "flow", "friend", "guster",
			"heart", "heartbreak", "howl", "miner", "mourner", "plenty", "prize", "scrape", "sheaf", "shelter", "skull", "snort"};

	public ItemPotterySherd() {
		super(Arrays.stream(PATTERNS).map(pattern -> pattern + "_pottery_sherd").toArray(String[]::new));
	}

	/**
	 * @return The pattern this item makes on a pot, {@link #BRICK} for a brick or null if it can't be used
	 */
	public static String getPattern(ItemStack stack) {
		if (stack == null) {
			return null;
		}
		if (stack.getItem() == Items.brick) {
			return BRICK;
		}
		return stack.getItem() instanceof ItemPotterySherd && stack.getItemDamage() < PATTERNS.length ? PATTERNS[stack.getItemDamage()] : null;
	}

	/**
	 * @return The item that makes this pattern
	 */
	public static ItemStack getItem(String pattern) {
		int index = Arrays.asList(PATTERNS).indexOf(pattern);
		return index < 0 ? new ItemStack(Items.brick) : ModItems.POTTERY_SHERD.newItemStack(1, index);
	}
}
