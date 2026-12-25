package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.trim.TrimPattern;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.List;

/**
 * The metadata 0 is the netherite upgrade, the others are the patterns of {@link TrimPattern}.
 */
public class ItemSmithingTemplate extends BaseSubtypesItem {

	private static final String TEXT = "item.etfuturum.smithing_template.";

	public ItemSmithingTemplate() {
		super(getNames());
		setNames("smithing_template");
	}

	private static String[] getNames() {
		String[] names = new String[TrimPattern.VALUES.length + 1];
		names[0] = "netherite_upgrade_smithing_template";
		for (TrimPattern pattern : TrimPattern.VALUES) {
			names[pattern.ordinal() + 1] = pattern.name + "_armor_trim_smithing_template";
		}
		return names;
	}

	public static boolean isTemplate(ItemStack stack) {
		return stack != null && ModItems.SMITHING_TEMPLATE.isEnabled() && stack.getItem() == ModItems.SMITHING_TEMPLATE.get();
	}

	public static boolean isNetheriteUpgrade(ItemStack stack) {
		return isTemplate(stack) && getPattern(stack) == null;
	}

	public static ItemStack newStack(TrimPattern pattern, int count) {
		return ModItems.SMITHING_TEMPLATE.newItemStack(count, pattern.ordinal() + 1);
	}

	/**
	 * @param stack A smithing template
	 * @return The pattern, or null for the netherite upgrade
	 */
	public static TrimPattern getPattern(ItemStack stack) {
		int meta = stack.getItemDamage();
		return meta > 0 && meta <= TrimPattern.VALUES.length ? TrimPattern.VALUES[meta - 1] : null;
	}

	/**
	 * @return The start of the keys of the texts about what the template is used with
	 */
	public static String getTextKey(ItemStack stack) {
		return TEXT + (getPattern(stack) == null ? "netherite_upgrade." : "armor_trim.");
	}

	@Override
	public EnumRarity getRarity(ItemStack stack) {
		TrimPattern pattern = getPattern(stack);
		return pattern == null ? EnumRarity.uncommon : pattern.rarity;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
		String key = getTextKey(stack);
		tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(TEXT + "name"));
		tooltip.add("");
		tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(TEXT + "applies_to"));
		tooltip.add(" " + EnumChatFormatting.BLUE + StatCollector.translateToLocal(key + "applies_to"));
		tooltip.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal(TEXT + "ingredients"));
		tooltip.add(" " + EnumChatFormatting.BLUE + StatCollector.translateToLocal(key + "ingredients"));
	}
}
