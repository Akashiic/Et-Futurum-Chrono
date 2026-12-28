package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.item.HeldItemPose;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

	@WrapOperation(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V", remap = true))
	private void etfuturum$holdModernModel(RenderBlocks renderer, Block block, int damage, float brightness, Operation<Void> original) {
		ModernItemModels.Place place = HeldItemPose.getBlockPlace();
		if (place == null) {
			original.call(renderer, block, damage, brightness);
		} else {
			ModernItemModels.renderInWorld(block, damage, place, 1, () -> original.call(renderer, block, damage, brightness));
		}
	}
}
