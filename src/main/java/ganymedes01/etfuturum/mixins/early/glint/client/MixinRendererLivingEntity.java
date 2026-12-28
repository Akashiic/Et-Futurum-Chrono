package ganymedes01.etfuturum.mixins.early.glint.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.renderer.ModernGlint;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Draws the glint of newer versions, once.
 */
@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity {

	@Unique
	private static final String etfuturum$METHOD = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V";
	@Unique
	private static final String etfuturum$GLINT = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;RES_ITEM_GLINT:Lnet/minecraft/util/ResourceLocation;";
	@Unique
	private static final String etfuturum$DEPTH_FUNC = "Lorg/lwjgl/opengl/GL11;glDepthFunc(I)V";

	@Unique
	private int etfuturum$glintLayer;

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0, remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$bindGlint(float red, float green, float blue, float alpha, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(red, green, blue, alpha);
			return;
		}
		etfuturum$glintLayer = 0;
		ModernGlint.startFog();
		ModernGlint.ARMOR.bind();
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1, remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$keepGlintColor(float red, float green, float blue, float alpha, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(red, green, blue, alpha);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$moveGlint(float x, float y, float z, Operation<Void> original) {
		if (ModernGlint.isEnabled()) {
			ModernGlint.ARMOR.move();
		} else {
			original.call(x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$dontTranslateGlint(float x, float y, float z, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", remap = false),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$dontRotateGlint(float angle, float x, float y, float z, Operation<Void> original) {
		if (!ModernGlint.isEnabled()) {
			original.call(angle, x, y, z);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"),
			slice = @Slice(from = @At(value = "FIELD", target = etfuturum$GLINT), to = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false)))
	private void etfuturum$drawGlintOnce(ModelBase model, Entity entity, float swing, float swingAmount, float age, float yaw, float pitch, float scale, Operation<Void> original) {
		if (!ModernGlint.isEnabled() || etfuturum$glintLayer++ == 0) {
			original.call(model, entity, swing, swingAmount, age, yaw, pitch, scale);
		}
	}

	@WrapOperation(method = etfuturum$METHOD, at = @At(value = "INVOKE", target = etfuturum$DEPTH_FUNC, ordinal = 1, remap = false))
	private void etfuturum$endGlint(int function, Operation<Void> original) {
		original.call(function);
		ModernGlint.endFog();
	}
}
