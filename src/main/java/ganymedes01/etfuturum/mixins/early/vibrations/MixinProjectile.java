package ganymedes01.etfuturum.mixins.early.vibrations;

import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityThrowable.class, EntityFireball.class})
public abstract class MixinProjectile extends Entity {

	public MixinProjectile(World world) {
		super(world);
	}

	@Inject(method = "onUpdate", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityThrowable;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"),
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityFireball;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V")})
	private void etfuturum$emitLand(CallbackInfo ci) {
		if (!worldObj.isRemote) {
			VibrationManager.emit(VibrationEvent.PROJECTILE_LAND, this);
		}
	}
}
