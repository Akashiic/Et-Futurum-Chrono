package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(RendererLivingEntity.class)
public class MixinRendererLivingEntity {

	/**
	 * Of the name of someone who sneaks.
	 */
	@ModifyExpressionValue(method = "passSpecialRender(Lnet/minecraft/entity/EntityLivingBase;DDD)V", at = @At(value = "CONSTANT", args = "floatValue=0.25F"),
			slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;startDrawingQuads()V")), require = 0)
	private float getNameBackground(float opacity) {
		return TextBackground.getOpacity(opacity);
	}
}
