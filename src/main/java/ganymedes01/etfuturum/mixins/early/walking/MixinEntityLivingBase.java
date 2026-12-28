package ganymedes01.etfuturum.mixins.early.walking;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final float etfuturum$INPUT_FRICTION = 0.98F;

	@Shadow
	public float moveStrafing;

	@Shadow
	public float moveForward;

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModernMob() {
		return (Object) this instanceof EntityLiving && ModernMobs.isKnown(this);
	}

	/**
	 * What is left of their last step slows down before they decide on the next one, which they take at full speed.
	 */
	@Inject(method = "onLivingUpdate", at = @At("HEAD"))
	private void slowDownFirst(CallbackInfo ci) {
		if (etfuturum$isModernMob()) {
			moveStrafing *= etfuturum$INPUT_FRICTION;
			moveForward *= etfuturum$INPUT_FRICTION;
		}
	}

	@ModifyExpressionValue(method = "onLivingUpdate", at = @At(value = "CONSTANT", args = "floatValue=0.98"))
	private float walkAtFullSpeed(float friction) {
		return etfuturum$isModernMob() ? 1 : friction;
	}
}
