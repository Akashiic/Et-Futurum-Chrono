package ganymedes01.etfuturum.mixins.early.lightning;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernLightning;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * CraftBukkit damages directly instead of calling dealFireDamage, and skips those who are immune to fire before that.
 */
@Mixin(Entity.class)
public class MixinEntity_CraftBukkit {

	@Dynamic("Changed by CraftBukkit")
	@ModifyExpressionValue(method = "onStruckByLightning", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;isImmuneToFire:Z"), require = 0, expect = 0)
	private boolean etfuturum$hurtThoseImmuneToFire(boolean immune) {
		return false;
	}

	@Dynamic("Changed by CraftBukkit")
	@ModifyArg(method = "onStruckByLightning", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"), index = 0, require = 0, expect = 0)
	private DamageSource etfuturum$dealLightningDamage(DamageSource source) {
		return ModernLightning.LIGHTNING_BOLT;
	}
}
