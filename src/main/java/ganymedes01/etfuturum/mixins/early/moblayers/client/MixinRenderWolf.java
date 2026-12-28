package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import net.minecraft.client.renderer.entity.RenderWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The collar gets light like the parts that are not dyed.
 */
@Mixin(RenderWolf.class)
public class MixinRenderWolf {

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/passive/EntityWolf;IF)I", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V", remap = false))
	private void etfuturum$dyeTexture(float red, float green, float blue, Operation<Void> original) {
		TintedTextures.dye(red, green, blue);
	}
}
