package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.TintedTextures;
import net.minecraft.client.renderer.entity.RenderBiped;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Leather armor gets light like armor that is not dyed.
 */
@Mixin(RenderBiped.class)
public class MixinRenderBiped {

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/EntityLiving;IF)I", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V", remap = false))
	private void etfuturum$dyeTexture(float red, float green, float blue, Operation<Void> original) {
		TintedTextures.dye(red, green, blue);
	}
}
