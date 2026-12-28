package ganymedes01.etfuturum.mixins.early.blockmodels.client;

import ganymedes01.etfuturum.client.renderer.item.ItemLight;
import net.minecraft.client.renderer.RenderHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderHelper.class)
public class MixinRenderHelper {

	@Inject(method = "enableGUIStandardItemLighting", at = @At("RETURN"))
	private static void etfuturum$moveLights(CallbackInfo ci) {
		ItemLight.BLOCK.moveLights();
	}
}
