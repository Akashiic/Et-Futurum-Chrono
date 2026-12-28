package ganymedes01.etfuturum.mixins.early.maps.client;

import ganymedes01.etfuturum.client.map.ExplorationMapRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Exploration maps have their own icons.
 */
@Mixin(ItemMapBase.class)
public abstract class MixinItemMapBase extends Item {

	@Override
	public void registerIcons(IIconRegister register) {
		super.registerIcons(register);
		if ((Object) this == Items.filled_map) {
			ExplorationMapRenderer.registerIcons(register);
		}
	}

	@Override
	public IIcon getIconIndex(ItemStack stack) {
		IIcon icon = ExplorationMapRenderer.getIcon(stack);
		return icon == null ? super.getIconIndex(stack) : icon;
	}
}
