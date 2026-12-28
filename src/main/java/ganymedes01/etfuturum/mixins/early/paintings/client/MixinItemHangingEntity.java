package ganymedes01.etfuturum.mixins.early.paintings.client;

import ganymedes01.etfuturum.items.ModernPaintings;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHangingEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(ItemHangingEntity.class)
public class MixinItemHangingEntity extends Item {

	@Override
	@SuppressWarnings("unchecked")
	public void getSubItems(Item item, CreativeTabs tab, List list) {
		super.getSubItems(item, tab, list);
		if (item == Items.painting) {
			list.addAll(ModernPaintings.createItems());
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
		super.addInformation(stack, player, list, advanced);
		if (this == (Object) Items.painting) {
			ModernPaintings.addInformation(stack, player != null && player.capabilities.isCreativeMode, list);
		}
	}
}
