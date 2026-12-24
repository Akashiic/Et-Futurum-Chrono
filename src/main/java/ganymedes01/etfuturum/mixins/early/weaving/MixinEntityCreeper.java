package ganymedes01.etfuturum.mixins.early.weaving;

import ganymedes01.etfuturum.core.handlers.EffectHandler;
import net.minecraft.entity.monster.EntityCreeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Creepers that explode don't die like others, but their effects count too.
 */
@Mixin(EntityCreeper.class)
public class MixinEntityCreeper {

	@Inject(method = "func_146077_cc", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityCreeper;setDead()V"))
	private void useEffects(CallbackInfo ci) {
		EffectHandler.onRemoved((EntityCreeper) (Object) this);
	}
}
