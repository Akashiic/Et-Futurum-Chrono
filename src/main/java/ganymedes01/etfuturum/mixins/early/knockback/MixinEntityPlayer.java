package ganymedes01.etfuturum.mixins.early.knockback;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.combat.ExtraKnockback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Sprinting and the knockback enchantment push like another hit.
 */
@Mixin(EntityPlayer.class)
public class MixinEntityPlayer {

	@WrapOperation(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"))
	private void pushFurther(Entity target, double x, double y, double z, Operation<Void> original) {
		ExtraKnockback.push((Entity) (Object) this, target, x, y, z);
	}
}
