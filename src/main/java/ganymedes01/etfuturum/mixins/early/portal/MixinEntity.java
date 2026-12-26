package ganymedes01.etfuturum.mixins.early.portal;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;
import ganymedes01.etfuturum.world.portal.NetherPortals;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinEntity {

	@Shadow
	public Entity riddenByEntity;

	@WrapMethod(method = "travelToDimension")
	private void rememberTravel(int dimension, Operation<Void> original) {
		NetherPortals.travel((Entity) (Object) this, dimension, () -> original.call(dimension));
	}

	/**
	 * Whoever carries a player has to wait as long as the player.
	 */
	@Inject(method = "getPortalCooldown", at = @At("HEAD"), cancellable = true)
	private void useCooldownOfRider(CallbackInfoReturnable<Integer> cir) {
		if (ConfigMechanics.portalsTakeRiders && riddenByEntity instanceof EntityPlayer) {
			cir.setReturnValue(riddenByEntity.getPortalCooldown());
		}
	}
}
