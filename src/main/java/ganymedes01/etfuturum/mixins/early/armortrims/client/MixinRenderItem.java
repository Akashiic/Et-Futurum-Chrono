package ganymedes01.etfuturum.mixins.early.armortrims.client;

import ganymedes01.etfuturum.client.renderer.ArmorTrimRenderer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public class MixinRenderItem {

	@Shadow
	public float zLevel;

	@Inject(method = "renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V", at = @At("RETURN"), remap = false)
	private void renderTrim(FontRenderer font, TextureManager textureManager, ItemStack stack, int x, int y, boolean renderEffect, CallbackInfo ci) {
		ArmorTrimRenderer.renderIcon(stack, x, y, zLevel);
	}
}
