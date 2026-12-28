package ganymedes01.etfuturum.mixins.early.goldenapple;

import net.minecraft.init.Items;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The golden apple made of blocks has a name of its own in newer versions.
 */
@Mixin(ItemAppleGold.class)
public abstract class MixinItemAppleGold extends ItemFood {

	private MixinItemAppleGold(int hunger, float saturation, boolean isWolfFood) {
		super(hunger, saturation, isWolfFood);
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		String key = "item.etfuturum.enchanted_golden_apple.name";
		if ((ItemFood) this == Items.golden_apple && stack.getItemDamage() > 0 && StatCollector.canTranslate(key)) {
			return StatCollector.translateToLocal(key);
		}
		return super.getItemStackDisplayName(stack);
	}
}
