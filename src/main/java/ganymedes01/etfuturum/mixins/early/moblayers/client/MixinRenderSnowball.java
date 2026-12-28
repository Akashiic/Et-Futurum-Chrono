package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.renderer.entity.RenderSnowball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Thrown items are lit from the front, like dropped ones.
 */
@Mixin(RenderSnowball.class)
public class MixinRenderSnowball {

	@ModifyArg(method = "func_77026_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setNormal(FFF)V"), index = 1)
	private float etfuturum$getNormalY(float y) {
		return 0;
	}

	@ModifyArg(method = "func_77026_a", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;setNormal(FFF)V"), index = 2)
	private float etfuturum$getNormalZ(float z) {
		return 1;
	}
}
