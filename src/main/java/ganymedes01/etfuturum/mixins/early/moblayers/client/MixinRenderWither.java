package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.model.ModelWitherAura;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderWither;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The aura of a wither with little health has its own texture, which 1.7.10 has as well but doesn't use.
 */
@Mixin(RenderWither.class)
public class MixinRenderWither {

	@Unique
	private static final ResourceLocation etfuturum$AURA_TEXTURE = new ResourceLocation("textures/entity/wither/wither_armor.png");
	@Unique
	private final ModelBase etfuturum$auraModel = new ModelWitherAura();

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/boss/EntityWither;IF)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderWither;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"))
	private void etfuturum$bindAuraTexture(RenderWither renderer, ResourceLocation texture, Operation<Void> original) {
		original.call(renderer, etfuturum$AURA_TEXTURE);
	}

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/boss/EntityWither;IF)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderWither;setRenderPassModel(Lnet/minecraft/client/model/ModelBase;)V"))
	private void etfuturum$useAuraModel(RenderWither renderer, ModelBase model, Operation<Void> original) {
		original.call(renderer, etfuturum$auraModel);
	}

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/boss/EntityWither;IF)I", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V", remap = false))
	private void etfuturum$keepScale(float x, float y, float z, Operation<Void> original) {
	}

	@WrapOperation(method = "shouldRenderPass(Lnet/minecraft/entity/boss/EntityWither;IF)I", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 1, remap = false))
	private void etfuturum$keepPosition(float x, float y, float z, Operation<Void> original) {
	}
}
