package ganymedes01.etfuturum.mixins.early.moderngui.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.awt.Color;

/**
 * The bar is brighter in newer versions, and black where it is empty.
 */
@Mixin(RenderItem.class)
public class MixinRenderItem_DurabilityBar {

	private static final String OVERLAY = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V";
	private static final String QUAD = "Lnet/minecraft/client/renderer/entity/RenderItem;renderQuad(Lnet/minecraft/client/renderer/Tessellator;IIIII)V";

	@WrapOperation(method = OVERLAY, at = @At(value = "INVOKE", target = QUAD, ordinal = 1), require = 0)
	private void removeDarkBar(RenderItem renderer, Tessellator tessellator, int x, int y, int width, int height, int color, Operation<Void> original) {
	}

	@WrapOperation(method = OVERLAY, at = @At(value = "INVOKE", target = QUAD, ordinal = 2), require = 0)
	private void brightenBar(RenderItem renderer, Tessellator tessellator, int x, int y, int width, int height, int color, Operation<Void> original) {
		original.call(renderer, tessellator, x, y, width, height, Color.HSBtoRGB((color >> 8 & 0xFF) / 255F / 3F, 1F, 1F) & 0xFFFFFF);
	}
}
