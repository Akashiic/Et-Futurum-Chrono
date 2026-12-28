package ganymedes01.etfuturum.mixins.early.backlytra.client;

import ganymedes01.etfuturum.client.renderer.entity.elytra.LayerBetterElytra;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.EntityLiving;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderBiped.class)
public class MixinRenderBiped {

	/**
	 * Armor stands and mobs can wear elytra too.
	 */
	@Inject(method = "renderEquippedItems(Lnet/minecraft/entity/EntityLiving;F)V", at = @At("HEAD"))
	private void renderElytra(EntityLiving entity, float partialTicks, CallbackInfo ci) {
		LayerBetterElytra.render(entity, partialTicks);
	}
}
