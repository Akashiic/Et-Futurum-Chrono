package ganymedes01.etfuturum.mixins.early.hand.client;

import ganymedes01.etfuturum.client.hand.UseSwing;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerControllerMP.class)
public class MixinPlayerControllerMP {

	@Inject(method = "sendUseItem", at = @At("RETURN"))
	private void swingAfterUse(EntityPlayer player, World world, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		UseSwing.onItemUsed(player, stack, cir.getReturnValueZ());
	}

	@Inject(method = "interactWithEntitySendPacket", at = @At("RETURN"))
	private void swingAfterInteraction(EntityPlayer player, Entity target, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) {
			UseSwing.swing(player);
		}
	}
}
