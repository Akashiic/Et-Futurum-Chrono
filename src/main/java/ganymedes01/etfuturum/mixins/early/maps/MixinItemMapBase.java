package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Exploration maps have their own names.
 */
@Mixin(ItemMapBase.class)
public abstract class MixinItemMapBase extends Item {

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		String name = ExplorationMaps.getDisplayName(stack);
		return name == null ? super.getItemStackDisplayName(stack) : name;
	}
}
