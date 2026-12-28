package ganymedes01.etfuturum.mixins.early.lightning;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernLightning;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	/**
	 * Not being hurt by fire doesn't help against it.
	 */
	@WrapOperation(method = "onStruckByLightning", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;dealFireDamage(I)V"), require = 0)
	private void etfuturum$dealLightningDamage(Entity entity, int amount, Operation<Void> original) {
		entity.attackEntityFrom(ModernLightning.LIGHTNING_BOLT, amount);
	}

	/**
	 * CraftBukkit deals the damage right here.
	 */
	@Dynamic
	@ModifyExpressionValue(method = "onStruckByLightning", at = @At(value = "FIELD", target = "Lnet/minecraft/util/DamageSource;inFire:Lnet/minecraft/util/DamageSource;"), require = 0, expect = 0)
	private DamageSource etfuturum$changeDamageSource(DamageSource source) {
		return ModernLightning.LIGHTNING_BOLT;
	}

	@Dynamic
	@ModifyExpressionValue(method = "onStruckByLightning", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;isImmuneToFire:Z"), require = 0, expect = 0)
	private boolean etfuturum$ignoreFireImmunity(boolean immune) {
		return false;
	}
}
