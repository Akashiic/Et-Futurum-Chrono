package ganymedes01.etfuturum.mixins.early.ridingheights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityChicken;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityChicken.class)
public class MixinEntityChicken {

	/**
	 * Its own height for the rider ignores the seat, which has just been used by the class it extends.
	 */
	@WrapOperation(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;setPosition(DDD)V"))
	private void keepHeight(Entity rider, double x, double y, double z, Operation<Void> original) {
		original.call(rider, x, ModernMobs.isKnown((Entity) (Object) this) ? rider.posY : y, z);
	}
}
