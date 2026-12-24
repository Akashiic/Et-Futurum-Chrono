package ganymedes01.etfuturum.mixins.early.combat;

import ganymedes01.etfuturum.core.handlers.SweepAttackHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;setLastAttacker(Lnet/minecraft/entity/Entity;)V"))
	private void sweep(Entity target, CallbackInfo ci) {
		SweepAttackHandler.INSTANCE.afterAttack((EntityPlayer) (Object) this, target);
	}
}
