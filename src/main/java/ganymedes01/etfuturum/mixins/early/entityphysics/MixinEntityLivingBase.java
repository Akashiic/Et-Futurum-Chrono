package ganymedes01.etfuturum.mixins.early.entityphysics;

import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityLivingBase.class)
public class MixinEntityLivingBase {

	/** Slower movements than this stop at once. */
	@ModifyConstant(method = "onLivingUpdate", constant = @Constant(doubleValue = 0.005D), require = 0)
	private double etfuturum$keepMoving(double speed) {
		return 0.003D;
	}
}
