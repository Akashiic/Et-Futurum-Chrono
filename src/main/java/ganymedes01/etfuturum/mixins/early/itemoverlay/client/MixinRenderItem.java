package ganymedes01.etfuturum.mixins.early.itemoverlay.client;

import ganymedes01.etfuturum.client.renderer.item.ItemOverlays;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public class MixinRenderItem {

	@Inject(method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At("RETURN"))
	private void renderOverlays(FontRenderer font, TextureManager textureManager, ItemStack stack, int x, int y, String count, CallbackInfo ci) {
		ItemOverlays.render(stack, x, y);
	}
}
