package ganymedes01.etfuturum.mixins.early.bounce;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.core.utils.BlockBounce;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity {

	@Shadow
	public double motionY;
	@Shadow
	public boolean onGround;

	@Unique
	private double etfuturum$bounce;

	@Inject(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;updateFallState(DZ)V"))
	private void etfuturum$land(double x, double y, double z, CallbackInfo ci, @Local(argsOnly = true, ordinal = 1) double movedY) {
		//The speed of players is only known to their client
		etfuturum$bounce = onGround && motionY < 0 && !((Object) this instanceof EntityPlayerMP) ? BlockBounce.getSpeedAfterLanding((Entity) (Object) this, movedY) : 0;
	}

	/** After the speed was stopped. Servers with Bukkit tell blocks about touching entities before they move, so that is no place for it. */
	@Inject(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;canTriggerWalking()Z"))
	private void etfuturum$bounce(double x, double y, double z, CallbackInfo ci) {
		if (etfuturum$bounce > 0) {
			motionY = etfuturum$bounce;
			etfuturum$bounce = 0;
			if (!((Object) this instanceof EntityLivingBase)) {
				//Items and others turn their speed around as long as they are on the ground
				onGround = false;
			}
		} else if (onGround) {
			BlockBounce.stepOn((Entity) (Object) this);
		}
	}
}
