package ganymedes01.etfuturum.mixins.early.lightning;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ModernLightning;
import net.minecraft.entity.Entity;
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
}
