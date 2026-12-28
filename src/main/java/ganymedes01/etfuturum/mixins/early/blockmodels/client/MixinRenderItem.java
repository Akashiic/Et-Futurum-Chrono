package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.blocks.itemblocks.ItemBlockAmethystCluster;
import ganymedes01.etfuturum.client.renderer.item.ModernItemModels;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(RenderItem.class)
public class MixinRenderItem {

	/**
	 * The newer version does not use the smaller textures for items in inventories.
	 */
	@WrapOperation(method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderBlocks;renderBlockAsItem(Lnet/minecraft/block/Block;IF)V", remap = true))
	private void etfuturum$renderModernModel(RenderBlocks renderer, Block block, int damage, float brightness, Operation<Void> original) {
		TextureUtil.func_152777_a(false, false, 1);
		if (!ModernItemModels.render(block, damage, renderer.useInventoryTint)) {
			original.call(renderer, block, damage, brightness);
		}
		//Chests have their own texture
		Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
		TextureUtil.func_147945_b();
	}

	/**
	 * The buds are drawn higher than in their texture.
	 */
	@ModifyArg(method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V", remap = false,
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderItem;renderIcon(IILnet/minecraft/util/IIcon;II)V", remap = true), index = 1)
	private int etfuturum$raiseBud(int y, @Local(argsOnly = true) ItemStack stack) {
		return stack.getItem() instanceof ItemBlockAmethystCluster item && item.isBud(stack) ? y - 2 : y;
	}
}
