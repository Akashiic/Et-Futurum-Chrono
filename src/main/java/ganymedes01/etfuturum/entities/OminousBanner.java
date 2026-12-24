package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.lib.EnumColor;
import ganymedes01.etfuturum.tileentities.TileEntityBanner.EnumBannerPattern;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * The banner on the head of illager captains, a white banner with certain patterns.
 */
public final class OminousBanner {

	private static final String TAG = "BlockEntityTag";
	private static final String PATTERNS = "Patterns";

	private static final Object[] LAYERS = {
			EnumBannerPattern.RHOMBUS_MIDDLE, EnumColor.CYAN,
			EnumBannerPattern.STRIPE_BOTTOM, EnumColor.LIGHT_GREY,
			EnumBannerPattern.STRIPE_CENTER, EnumColor.GREY,
			EnumBannerPattern.BORDER, EnumColor.LIGHT_GREY,
			EnumBannerPattern.STRIPE_MIDDLE, EnumColor.BLACK,
			EnumBannerPattern.HALF_HORIZONTAL, EnumColor.LIGHT_GREY,
			EnumBannerPattern.CIRCLE_MIDDLE, EnumColor.LIGHT_GREY,
			EnumBannerPattern.BORDER, EnumColor.BLACK};

	private static NBTTagList patterns;

	private OminousBanner() {
	}

	private static NBTTagList getPatterns() {
		if (patterns == null) {
			NBTTagList list = new NBTTagList();
			for (int i = 0; i < LAYERS.length; i += 2) {
				NBTTagCompound layer = new NBTTagCompound();
				layer.setString("Pattern", ((EnumBannerPattern) LAYERS[i]).getPatternID());
				layer.setInteger("Color", ((EnumColor) LAYERS[i + 1]).getDamage());
				list.appendTag(layer);
			}
			patterns = list;
		}
		return patterns;
	}

	/**
	 * @return A new one, or null if banners are turned off
	 */
	public static ItemStack create() {
		if (!ModBlocks.BANNER.isEnabled()) {
			return null;
		}
		ItemStack stack = ModBlocks.BANNER.newItemStack(1, EnumColor.WHITE.getDamage());
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag(PATTERNS, getPatterns().copy());
		stack.setTagInfo(TAG, tag);
		return stack;
	}

	/**
	 * Also recognizes those that were placed and picked up again.
	 */
	public static boolean isOminous(ItemStack stack) {
		if (stack == null || !stack.hasTagCompound() || !ModBlocks.BANNER.isEnabled() || stack.getItem() != ModBlocks.BANNER.getItem()) {
			return false;
		}
		NBTTagCompound tag = stack.getTagCompound().getCompoundTag(TAG);
		int color = tag.hasKey("Base") ? tag.getInteger("Base") : stack.getItemDamage();
		return color == EnumColor.WHITE.getDamage() && getPatterns().equals(tag.getTagList(PATTERNS, 10));
	}
}
