package ganymedes01.etfuturum.mixins.early.spyglass.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	/**
	 * The mouse turns the player more slowly, except with the smooth camera, as in newer versions.
	 * Not a ModifyConstant, because the zoom of Angelica has one here and only one of them would work.
	 */
	@ModifyExpressionValue(method = "updateCameraAndRender", at = @At(value = "CONSTANT", args = "floatValue=8.0F", ordinal = 0))
	private float slowMouse(float factor) {
		return SpyglassView.isActive() ? 1 : factor;
	}
}
