package ganymedes01.etfuturum.mixins.early.pushing;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	/**
	 * Only pushes those that it touches.
	 */
	@ModifyExpressionValue(method = "collideWithNearbyEntities", at = @At(value = "CONSTANT", args = "doubleValue=0.20000000298023224D"))
	private double pushWhatItTouches(double distance) {
		return ModernMobs.isKnown((EntityLivingBase) (Object) this) ? 0 : distance;
	}
}
