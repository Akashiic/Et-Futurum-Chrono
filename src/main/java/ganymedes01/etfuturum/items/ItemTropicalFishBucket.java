package ganymedes01.etfuturum.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.entities.EntityTropicalFish;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import java.util.List;
import java.util.Locale;

public class ItemTropicalFishBucket extends ItemMobBucket {

	private static final String PREFIX = "entity.etfuturum.tropical_fish.";
	private static final String STYLE = EnumChatFormatting.ITALIC.toString() + EnumChatFormatting.GRAY;

	public ItemTropicalFishBucket(boolean enabled) {
		super(enabled, "tropical_fish_bucket", "fish", EntityTropicalFish::new);
	}

	@Override
	@SideOnly(Side.CLIENT)
	@SuppressWarnings({"unchecked", "rawtypes"})
	public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
		if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey(EntityTropicalFish.VARIANT_TAG)) {
			return;
		}
		int variant = stack.getTagCompound().getInteger(EntityTropicalFish.VARIANT_TAG);
		int common = EntityTropicalFish.getCommonIndex(variant);
		if (common >= 0) {
			lines.add(STYLE + StatCollector.translateToLocal(PREFIX + "predefined." + common));
			return;
		}
		lines.add(STYLE + StatCollector.translateToLocal(PREFIX + "type." + EntityTropicalFish.getPattern(variant).name().toLowerCase(Locale.ROOT)));
		String base = getColorName(EntityTropicalFish.getBaseColor(variant));
		String pattern = getColorName(EntityTropicalFish.getPatternColor(variant));
		lines.add(STYLE + (base.equals(pattern) ? base : base + ", " + pattern));
	}

	private static String getColorName(int color) {
		return StatCollector.translateToLocal("item.fireworksCharge." + ItemDye.field_150923_a[15 - color]);
	}
}
