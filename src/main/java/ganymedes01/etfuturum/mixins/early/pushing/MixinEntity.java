package ganymedes01.etfuturum.mixins.early.pushing;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class MixinEntity {

	@Shadow
	public boolean noClip;

	/**
	 * Those that go through blocks also go through others.
	 */
	@Inject(method = "applyEntityCollision", at = @At("HEAD"), cancellable = true)
	private void passThrough(Entity other, CallbackInfo ci) {
		if (noClip && ModernMobs.isKnown((Entity) (Object) this) || other.noClip && ModernMobs.isKnown(other)) {
			ci.cancel();
		}
	}

	/**
	 * Nobody moves who carries a rider or holds on to a ladder.
	 */
	@WrapOperation(method = "applyEntityCollision", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
	private void stayInPlace(Entity pushed, double x, double y, double z, Operation<Void> original) {
		if (pushed instanceof EntityLivingBase living && ModernMobs.isKnown(living) && (living.riddenByEntity != null || living.isOnLadder())) {
			return;
		}
		original.call(pushed, x, y, z);
	}
}
