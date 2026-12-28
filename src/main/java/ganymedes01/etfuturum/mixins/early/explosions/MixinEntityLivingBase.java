package ganymedes01.etfuturum.mixins.early.explosions;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	/** The explosion pushes by itself, so who caused it doesn't push as well. */
	@WrapWithCondition(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;knockBack(Lnet/minecraft/entity/Entity;FDD)V"), require = 0)
	private boolean etfuturum$pushOnce(EntityLivingBase hurt, Entity attacker, float damage, double x, double z, @Local(argsOnly = true) DamageSource source) {
		return !source.isExplosion();
	}
}
