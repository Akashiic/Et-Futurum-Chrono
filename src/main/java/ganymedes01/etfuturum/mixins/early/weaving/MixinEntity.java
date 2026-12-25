package ganymedes01.etfuturum.mixins.early.weaving;

import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Cobwebs hold those who have the effect of weaving less.
 */
@Mixin(Entity.class)
public class MixinEntity {

	/** The speeds with the effect, 0.5 and 0.25, compared to the usual ones. */
	@Unique
	private static final double ETFUTURUM$HORIZONTAL_SPEED = 0.5D / 0.25D;
	@Unique
	private static final double ETFUTURUM$VERTICAL_SPEED = 0.25D / 0.05D;

	@Shadow
	protected boolean isInWeb;

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double moveX(double x) {
		return etfuturum$isWeavingInWeb() ? x * ETFUTURUM$HORIZONTAL_SPEED : x;
	}

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double moveY(double y) {
		return etfuturum$isWeavingInWeb() ? y * ETFUTURUM$VERTICAL_SPEED : y;
	}

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private double moveZ(double z) {
		return etfuturum$isWeavingInWeb() ? z * ETFUTURUM$HORIZONTAL_SPEED : z;
	}

	@Unique
	private boolean etfuturum$isWeavingInWeb() {
		return isInWeb && ModPotions.weaving != null && (Object) this instanceof EntityLivingBase living && living.isPotionActive(ModPotions.weaving);
	}
}
