package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.renderer.item.SpyglassView;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.ScreenDistortion;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.EntityRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Other mods replace some of these parts, so they are not all required.
 */
@Mixin(EntityRenderer.class)
public class MixinEntityRenderer {

	private static final String ROTATE = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V";

	/* Mouse */

	@ModifyExpressionValue(method = "updateCameraAndRender", at = @At(value = "FIELD", target = "Lnet/minecraft/util/MouseHelper;deltaX:I"), require = 0)
	private int invertMouse(int movement) {
		return ModernOption.INVERT_MOUSE_X.isOn() ? -movement : movement;
	}

	/* Damage */

	@ModifyExpressionValue(method = "hurtCameraEffect", at = @At(value = "CONSTANT", args = "floatValue=14.0F"), require = 0)
	private float getDamageTilt(float angle) {
		return angle * ModernOption.DAMAGE_TILT.getScale();
	}

	/* Field of view */

	@WrapOperation(method = "updateFovModifierHand", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/EntityRenderer;fovMultiplierTemp:F", opcode = Opcodes.PUTFIELD), require = 0)
	private void scaleSpeedEffect(EntityRenderer renderer, float factor, Operation<Void> original) {
		original.call(renderer, SpyglassView.isActive() ? factor : 1 + (factor - 1) * ModernOption.FOV_EFFECTS.getScale());
	}

	/** The rest of the division for the zoom of a death. */
	@ModifyExpressionValue(method = "getFOVModifier", at = @At(value = "CONSTANT", args = "floatValue=2.0F"), require = 0)
	private float scaleDeathEffect(float factor) {
		return factor * ModernOption.FOV_EFFECTS.getScale();
	}

	/** Lava has the same effect as water. */
	@ModifyExpressionValue(method = "getFOVModifier", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"), require = 0)
	private Material showLava(Material material) {
		return material == Material.lava ? Material.water : material;
	}

	@ModifyExpressionValue(method = "getFOVModifier", at = @At(value = "CONSTANT", args = "floatValue=60.0F"), require = 0)
	private float scaleWaterEffect(float factor) {
		return 70 - (70 - factor) * ModernOption.FOV_EFFECTS.getScale();
	}

	/* Portals and nausea */

	@ModifyExpressionValue(method = "setupCameraTransform", at = {@At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;timeInPortal:F"), @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;prevTimeInPortal:F")}, require = 0)
	private float getDistortion(float strength, @Local(argsOnly = true) float partialTicks) {
		return ScreenDistortion.getStrength(partialTicks);
	}

	@WrapOperation(method = "setupCameraTransform", at = {@At(value = "INVOKE", target = ROTATE, ordinal = 0, remap = false), @At(value = "INVOKE", target = ROTATE, ordinal = 1, remap = false)}, require = 0)
	private void turnDistortion(float angle, float x, float y, float z, Operation<Void> original, @Local(argsOnly = true) float partialTicks) {
		original.call(Math.copySign(ScreenDistortion.getAngle(partialTicks), angle), x, y, z);
	}

	/* Rain */

	/** Both quality levels, after the table of the angles that uses the same numbers. */
	@ModifyExpressionValue(method = "renderRainSnow", at = {@At(value = "CONSTANT", args = "intValue=5"), @At(value = "CONSTANT", args = "intValue=10")}, require = 0,
			slice = @Slice(from = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glAlphaFunc(IF)V", ordinal = 0, remap = false), to = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0, remap = false)))
	private int getWeatherRadius(int radius) {
		return ModernOption.WEATHER_RADIUS.get();
	}
}
