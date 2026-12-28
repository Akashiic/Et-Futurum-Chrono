package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer_Head {

	/**
	 * The first call is for a block on the head.
	 */
	@WrapOperation(method = "renderEquippedItems(Lnet/minecraft/client/entity/AbstractClientPlayer;F)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V", ordinal = 0))
	private void etfuturum$wearModernModel(ItemRenderer renderer, EntityLivingBase entity, ItemStack stack, int pass, Operation<Void> original) {
		HeldItemPose.drawBlock(ModernItemModels.Place.HEAD, () -> original.call(renderer, entity, stack, pass));
	}
}
