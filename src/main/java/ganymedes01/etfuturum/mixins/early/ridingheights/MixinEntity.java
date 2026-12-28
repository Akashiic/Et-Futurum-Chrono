package ganymedes01.etfuturum.mixins.early.ridingheights;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.RidingHeights;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
public class MixinEntity {

	@Shadow
	public Entity riddenByEntity;

	@ModifyExpressionValue(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getMountedYOffset()D"))
	private double useModernSeat(double original) {
		return RidingHeights.getSeat((Entity) (Object) this, original);
	}

	@ModifyExpressionValue(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYOffset()D"))
	private double useModernLegs(double original) {
		return RidingHeights.getRiderOffset(riddenByEntity, (Entity) (Object) this);
	}
}
