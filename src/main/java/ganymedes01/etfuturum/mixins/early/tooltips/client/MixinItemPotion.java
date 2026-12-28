package ganymedes01.etfuturum.mixins.early.tooltips.client;

import ganymedes01.etfuturum.client.tooltip.PotionTooltip;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ItemPotion.class)
public class MixinItemPotion {

	@Inject(method = "addInformation", at = @At("HEAD"), cancellable = true)
	private void useModernLines(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced, CallbackInfo ci) {
		if (stack.getItem() == Items.potionitem) {
			PotionTooltip.add(Items.potionitem.getEffects(stack), lines);
			ci.cancel();
		}
	}
}
