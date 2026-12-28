package ganymedes01.etfuturum.mixins.early.effectstacking.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * What the server says replaces what the client knew, or else a weaker effect that comes back would not be seen.
 */
@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient {

	@WrapOperation(method = "handleEntityEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V"))
	private void etfuturum$replaceEffect(EntityLivingBase entity, PotionEffect effect, Operation<Void> original) {
		entity.removePotionEffectClient(effect.getPotionID());
		original.call(entity, effect);
	}
}
