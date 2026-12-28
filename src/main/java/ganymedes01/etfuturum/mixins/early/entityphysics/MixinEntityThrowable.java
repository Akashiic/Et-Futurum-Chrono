package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Thrown things get slower and fall before they move, and not after it. The ones of other mods stay as they are.
 */
@Mixin(EntityThrowable.class)
public abstract class MixinEntityThrowable extends Entity {

	@Unique
	private static final float ETFUTURUM$AIR_DRAG = 0.99F;
	@Unique
	private static final float ETFUTURUM$WATER_DRAG = 0.8F;

	@Unique
	private final boolean etfuturum$isModern = getClass().getName().startsWith("net.minecraft.") || getClass().getName().startsWith("ganymedes01.");

	@Shadow
	protected boolean inGround;

	private MixinEntityThrowable(World world) {
		super(world);
	}

	@Shadow
	protected abstract float getGravityVelocity();

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void etfuturum$slowDownFirst(CallbackInfo ci) {
		if (!etfuturum$isModern || inGround) {
			return;
		}
		float drag = isInWater() ? ETFUTURUM$WATER_DRAG : ETFUTURUM$AIR_DRAG;
		motionX *= drag;
		motionY = (motionY - getGravityVelocity()) * drag;
		motionZ *= drag;
	}

	@ModifyConstant(method = "onUpdate", constant = {@Constant(floatValue = 0.99F), @Constant(floatValue = 0.8F)})
	private float etfuturum$noDragAfter(float drag) {
		return etfuturum$isModern ? 1 : drag;
	}

	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityThrowable;getGravityVelocity()F"))
	private float etfuturum$noGravityAfter(float gravity) {
		return etfuturum$isModern ? 0 : gravity;
	}
}
