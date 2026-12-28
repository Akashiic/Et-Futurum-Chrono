package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.renderer.entity.ModernShadow;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Render.class, priority = 1100) // After mods that don't draw it at all, for example in the shadow pass of shaders
public class MixinRender_Shadow {

	@Shadow
	@Final
	private static ResourceLocation shadowTextures;
	@Shadow
	protected RenderManager renderManager;
	@Shadow
	protected float shadowSize;

	@Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
	private void drawModernShadow(Entity entity, double x, double y, double z, float strength, float partialTicks, CallbackInfo ci) {
		renderManager.renderEngine.bindTexture(shadowTextures);
		ModernShadow.render(entity, x, y, z, shadowSize, strength, partialTicks);
		ci.cancel();
	}
}
