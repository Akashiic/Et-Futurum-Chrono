package ganymedes01.etfuturum.mixins.early.paintings.client;

import ganymedes01.etfuturum.client.renderer.entity.ModernPaintingRenderer;
import net.minecraft.client.renderer.entity.RenderPainting;
import net.minecraft.entity.item.EntityPainting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Each painting has its own texture in newer versions, the old ones too.
 */
@Mixin(RenderPainting.class)
public abstract class MixinRenderPainting {

	@Shadow
	private void func_77008_a(EntityPainting painting, float x, float y) {
	}

	@Inject(method = "func_77010_a", at = @At("HEAD"), cancellable = true)
	private void renderWithOwnTexture(EntityPainting painting, int width, int height, int textureX, int textureY, CallbackInfo ci) {
		if (ModernPaintingRenderer.render(painting.art, (x, y) -> func_77008_a(painting, x, y))) {
			ci.cancel();
		}
	}
}
