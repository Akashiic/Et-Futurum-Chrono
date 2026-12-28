package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.renderer.entity.GlowingEyes;
import net.minecraft.client.renderer.entity.RenderDragon;
import net.minecraft.client.renderer.entity.RenderEnderman;
import net.minecraft.client.renderer.entity.RenderSpider;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The light of the world made these eyes darker or gave them another color.
 */
@Mixin({RenderDragon.class, RenderEnderman.class, RenderSpider.class})
public class MixinGlowingEyes {

	@Unique
	private static final int etfuturum$EYES_PASS = 0;

	@Inject(method = "shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I", at = @At("RETURN"))
	private void etfuturum$glow(EntityLivingBase entity, int pass, float partialTicks, CallbackInfoReturnable<Integer> cir) {
		if (pass == etfuturum$EYES_PASS) {
			GlowingEyes.begin();
		} else if (pass == etfuturum$EYES_PASS + 1) {
			GlowingEyes.end(entity, partialTicks);
		}
	}
}
