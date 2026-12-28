package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.tileentities.TileEntityBanner.EnumBannerPattern;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;

/**
 * Lets the loom use a pattern that isn't in its list. It isn't used up.
 */
public class ItemBannerPattern extends BaseSubtypesItem {

	public ItemBannerPattern() {
		super(Type.getNames());
		setNames("banner_pattern");
		setMaxStackSize(1);
	}

	public static EnumBannerPattern getPattern(ItemStack stack) {
		return Type.VALUES[stack.getItemDamage() % Type.VALUES.length].pattern;
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		return Type.VALUES[stack.getItemDamage() % Type.VALUES.length].rarity;
	}

	/**
	 * The metadata is the ordinal, so new ones go to the end.
	 */
	public enum Type {
		FLOWER("flower", EnumBannerPattern.FLOWER, EnumRarity.common),
		CREEPER("creeper", EnumBannerPattern.CREEPER, EnumRarity.uncommon),
		SKULL("skull", EnumBannerPattern.SKULL, EnumRarity.rare),
		MOJANG("mojang", EnumBannerPattern.MOJANG, EnumRarity.rare),
		GLOBE("globe", EnumBannerPattern.GLOBE, EnumRarity.common),
		PIGLIN("piglin", EnumBannerPattern.PIGLIN, EnumRarity.uncommon),
		FLOW("flow", EnumBannerPattern.FLOW, EnumRarity.rare),
		GUSTER("guster", EnumBannerPattern.GUSTER, EnumRarity.rare),
		FIELD_MASONED("field_masoned", EnumBannerPattern.BRICKS, EnumRarity.common),
		BORDURE_INDENTED("bordure_indented", EnumBannerPattern.CURLY_BORDER, EnumRarity.common);

		private static final Type[] VALUES = values();

		private final String name;
		private final EnumBannerPattern pattern;
		private final EnumRarity rarity;

		Type(String name, EnumBannerPattern pattern, EnumRarity rarity) {
			this.name = name;
			this.pattern = pattern;
			this.rarity = rarity;
		}

		private static String[] getNames() {
			String[] names = new String[VALUES.length];
			for (int i = 0; i < names.length; i++) {
				names[i] = VALUES[i].name + "_banner_pattern";
			}
			return names;
		}
	}
}
