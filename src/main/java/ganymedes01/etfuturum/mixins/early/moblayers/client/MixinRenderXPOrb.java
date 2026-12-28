package ganymedes01.etfuturum.mixins.early.moblayers.client;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.OpenGLHelper;
import net.minecraft.client.renderer.entity.RenderXPOrb;
import net.minecraft.entity.item.EntityXPOrb;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Experience orbs are half transparent, and closer to the ground. The game already sets their opacity, but never uses it.
 */
@Mixin(RenderXPOrb.class)
public class MixinRenderXPOrb {

	@ModifyArg(method = "doRender(Lnet/minecraft/entity/item/EntityXPOrb;DDDFF)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 0, remap = false), index = 1)
	private float etfuturum$lowerOrb(float y, @Local(argsOnly = true) EntityXPOrb orb) {
		return y - orb.yOffset + 0.1F;
	}

	@Inject(method = "doRender(Lnet/minecraft/entity/item/EntityXPOrb;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Tessellator;startDrawingQuads()V"))
	private void etfuturum$blendOrb(EntityXPOrb orb, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		OpenGLHelper.enableBlend();
		OpenGLHelper.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		OpenGLHelper.enableRescaleNormal();
	}
}
