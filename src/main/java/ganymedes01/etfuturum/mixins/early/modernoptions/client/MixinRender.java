package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.renderer.entity.Render;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Render.class)
public class MixinRender {

	/**
	 * The shadows don't depend on the graphics.
	 */
	@ModifyExpressionValue(method = "doRenderShadowAndFire", at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/GameSettings;fancyGraphics:Z"), require = 0)
	private boolean hasShadows(boolean isFancy) {
		return ModernOption.ENTITY_SHADOWS.isOn();
	}

	/**
	 * MCP name: {@code renderLivingLabel}
	 */
	@ModifyExpressionValue(method = "func_147906_a", at = @At(value = "CONSTANT", args = "floatValue=0.25F"), require = 0)
	private float getNameBackground(float opacity) {
		return TextBackground.getOpacity(opacity);
	}
}
