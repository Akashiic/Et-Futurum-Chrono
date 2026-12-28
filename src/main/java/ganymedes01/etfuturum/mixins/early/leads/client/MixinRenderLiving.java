package ganymedes01.etfuturum.mixins.early.leads.client;

import ganymedes01.etfuturum.client.renderer.entity.LeashRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderLiving.class)
public class MixinRenderLiving {

	@Inject(method = "func_110827_b", at = @At("HEAD"), cancellable = true)
	private void drawLead(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		Entity holder = entity.getLeashedToEntity();
		if (holder != null) {
			LeashRenderer.render(entity, holder, x, y, z, partialTicks);
			ci.cancel();
		}
	}
}
