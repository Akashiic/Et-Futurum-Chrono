package ganymedes01.etfuturum.mixins.early.spear.client;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.combat.AttackIndicator;
import ganymedes01.etfuturum.items.ItemSpear;
import ganymedes01.etfuturum.network.SpearJabMessage;
import ganymedes01.etfuturum.spear.SpearCombat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Spears jab instead of hitting what the player looks at, and they can't break blocks.
 */
@Mixin(Minecraft.class)
public class MixinMinecraft {

	@Shadow
	public EntityClientPlayerMP thePlayer;
	@Shadow
	public PlayerControllerMP playerController;

	@Inject(method = "func_147116_af"/*clickMouse*/, at = @At("HEAD"), cancellable = true)
	private void jab(CallbackInfo ci) {
		if (!ItemSpear.isSpear(thePlayer.getHeldItem())) {
			return;
		}
		if (SpearCombat.canJab(thePlayer, 0)) {
			EtFuturum.networkWrapper.sendToServer(new SpearJabMessage());
			SpearCombat.jab(thePlayer);
			AttackIndicator.restart();
			thePlayer.swingItem();
		}
		ci.cancel();
	}

	@Inject(method = "func_147115_a"/*sendClickBlockToController*/, at = @At("HEAD"), cancellable = true)
	private void leaveBlocksAlone(boolean leftClick, CallbackInfo ci) {
		if (ItemSpear.isSpear(thePlayer.getHeldItem())) {
			playerController.resetBlockRemoving();
			ci.cancel();
		}
	}
}
