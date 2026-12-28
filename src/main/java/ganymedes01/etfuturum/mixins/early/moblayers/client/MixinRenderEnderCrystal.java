package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.OpenGLHelper;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.entity.item.EntityEnderCrystal;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The far side of the glass is seen through its holes and lit from the inside. The model is drawn at twice its size.
 */
@Mixin(RenderEnderCrystal.class)
public class MixinRenderEnderCrystal {

	@Inject(method = "doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V", at = @At("HEAD"))
	private void etfuturum$lightBothSides(EntityEnderCrystal crystal, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_TRUE);
		OpenGLHelper.enableRescaleNormal();
		OpenGLHelper.disableCull();
	}

	@Inject(method = "doRender(Lnet/minecraft/entity/item/EntityEnderCrystal;DDDFF)V", at = @At("RETURN"))
	private void etfuturum$lightOneSide(EntityEnderCrystal crystal, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		OpenGLHelper.enableCull();
		OpenGLHelper.disableRescaleNormal();
		GL11.glLightModeli(GL11.GL_LIGHT_MODEL_TWO_SIDE, GL11.GL_FALSE);
	}
}
