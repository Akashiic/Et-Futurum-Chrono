package ganymedes01.etfuturum.mixins.early.attackcooldown.client;

import ganymedes01.etfuturum.client.combat.AttackIndicator;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerControllerMP.class)
public class MixinPlayerControllerMP {

	@Shadow
	private boolean isHittingBlock;

	@Inject(method = "attackEntity", at = @At("RETURN"))
	private void restartOnAttack(EntityPlayer player, Entity target, CallbackInfo ci) {
		AttackIndicator.restart();
	}

	/**
	 * Letting go of a block before it breaks counts as a miss.
	 */
	@Inject(method = "resetBlockRemoving", at = @At("HEAD"))
	private void restartOnStop(CallbackInfo ci) {
		if (isHittingBlock) {
			AttackIndicator.restart();
		}
	}
}
