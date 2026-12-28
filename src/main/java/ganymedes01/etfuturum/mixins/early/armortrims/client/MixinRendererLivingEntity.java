package ganymedes01.etfuturum.mixins.early.armortrims.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.model.ModelBabyArmor;
import ganymedes01.etfuturum.client.renderer.ArmorTrimRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Draws the trim after the last layer of the armor and before the glint. The armor of babies has none.
 */
@Mixin(RendererLivingEntity.class)
public class MixinRendererLivingEntity {

	@Unique
	private static final int LAYERS = 240;
	@Unique
	private static final int TWO_LAYERS = 16;

	@Unique
	private int etfuturum$pass;
	@Unique
	private boolean etfuturum$twoLayers;

	@WrapOperation(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I"))
	private int rememberPass(RendererLivingEntity renderer, EntityLivingBase entity, int pass, float partialTicks, Operation<Integer> original) {
		int flags = original.call(renderer, entity, pass, partialTicks);
		etfuturum$pass = pass;
		etfuturum$twoLayers = (flags & LAYERS) == TWO_LAYERS;
		return flags;
	}

	@WrapOperation(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V", ordinal = 0))
	private void renderTrim(ModelBase model, Entity entity, float swing, float swingAmount, float age, float yaw, float pitch, float scale, Operation<Void> original) {
		original.call(model, entity, swing, swingAmount, age, yaw, pitch, scale);
		if (!etfuturum$twoLayers && !(model instanceof ModelBabyArmor) && ArmorTrimRenderer.bindTexture((EntityLivingBase) entity, etfuturum$pass)) {
			original.call(model, entity, swing, swingAmount, age, yaw, pitch, scale);
		}
	}

	@WrapOperation(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V", ordinal = 1))
	private void renderTrimOnSecondLayer(ModelBase model, Entity entity, float swing, float swingAmount, float age, float yaw, float pitch, float scale, Operation<Void> original) {
		original.call(model, entity, swing, swingAmount, age, yaw, pitch, scale);
		if (!(model instanceof ModelBabyArmor) && ArmorTrimRenderer.bindTexture((EntityLivingBase) entity, etfuturum$pass)) {
			original.call(model, entity, swing, swingAmount, age, yaw, pitch, scale);
		}
	}
}
