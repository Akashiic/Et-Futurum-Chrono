package ganymedes01.etfuturum.mixins.early.trident.client;

import ganymedes01.etfuturum.client.renderer.entity.SpinAttackRenderer;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public class MixinRenderPlayer {

	@Inject(method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V", at = @At("TAIL"))
	private void spin(AbstractClientPlayer player, float age, float yaw, float partialTicks, CallbackInfo ci) {
		SpinAttackRenderer.rotate(player, partialTicks);
	}
}
