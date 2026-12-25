package ganymedes01.etfuturum.mixins.early.leads.client;

import ganymedes01.etfuturum.client.renderer.entity.LeashRenderer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderLiving.class)
public class MixinRenderLiving {

	@Inject(method = "func_110827_b", at = @At("HEAD"), cancellable = true)
	private void drawLeadToMob(EntityLiving entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
		Entity holder = entity.getLeashedToEntity();
		if (holder != null && !(holder instanceof EntityPlayer) && !(holder instanceof EntityHanging)) {
			LeashRenderer.render(entity, holder, x, y, z, entity.getEyeHeight(), entity.width * 0.4D, partialTicks);
			ci.cancel();
		}
	}
}
