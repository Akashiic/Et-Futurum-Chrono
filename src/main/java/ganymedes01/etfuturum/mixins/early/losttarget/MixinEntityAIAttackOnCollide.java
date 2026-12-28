package ganymedes01.etfuturum.mixins.early.losttarget;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIAttackOnCollide.class)
public class MixinEntityAIAttackOnCollide {

	@Shadow
	EntityCreature attacker;

	/**
	 * Tasks that start or run before this one can take the target away after this one was allowed to go on.
	 */
	@Inject(method = "updateTask", at = @At("HEAD"), cancellable = true)
	private void etfuturum$checkTarget(CallbackInfo ci) {
		if (attacker.getAttackTarget() == null) {
			ci.cancel();
		}
	}
}
