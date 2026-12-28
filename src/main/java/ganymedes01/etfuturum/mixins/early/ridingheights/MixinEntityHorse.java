package ganymedes01.etfuturum.mixins.early.ridingheights;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.RidingHeights;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * It places its rider again while it rears.
 */
@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse extends Entity {

	public MixinEntityHorse(World world) {
		super(world);
	}

	@ModifyExpressionValue(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;getMountedYOffset()D"))
	private double useModernSeat(double original) {
		return RidingHeights.getSeat(this, original);
	}

	@ModifyExpressionValue(method = "updateRiderPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYOffset()D"))
	private double useModernLegs(double original) {
		return RidingHeights.getRiderOffset(riddenByEntity, this);
	}
}
