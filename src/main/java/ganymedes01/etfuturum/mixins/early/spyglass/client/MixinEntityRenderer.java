package ganymedes01.etfuturum.mixins.early.spyglass.client;

import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	/**
	 * The mouse turns the player more slowly, except with the smooth camera, as in newer versions.
	 */
	@ModifyConstant(method = "updateCameraAndRender", constant = @Constant(floatValue = 8.0F, ordinal = 0))
	private float slowMouse(float factor) {
		return SpyglassView.isActive() ? 1 : factor;
	}
}
