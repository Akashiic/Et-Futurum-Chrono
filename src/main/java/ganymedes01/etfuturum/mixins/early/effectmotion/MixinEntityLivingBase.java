package ganymedes01.etfuturum.mixins.early.effectmotion;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import ganymedes01.etfuturum.potion.EffectMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Levitation takes the place of gravity and slow falling weakens it, in the step that applies gravity.
 */
//Put in first, so that it runs after the others that change how things sink
@Mixin(value = EntityLivingBase.class, priority = 800)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final double etfuturum$AIR_DRAG = 0.9800000190734863D;
	@Unique
	private static final double etfuturum$SLOWEST = 0.003D;

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	/** After the move and before gravity: this is the only place of the method that asks for the side. */
	@Inject(method = "moveEntityWithHeading", at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;isRemote:Z", opcode = Opcodes.GETFIELD, ordinal = 0))
	private void etfuturum$rememberSpeed(float strafe, float forward, CallbackInfo ci, @Share("inAir") LocalBooleanRef inAir, @Share("speed") LocalDoubleRef speed) {
		inAir.set(true);
		speed.set(motionY);
	}

	@Inject(method = "moveEntityWithHeading", at = @At("TAIL"))
	private void etfuturum$changeGravity(float strafe, float forward, CallbackInfo ci, @Share("inAir") LocalBooleanRef inAir, @Share("speed") LocalDoubleRef speed) {
		if (!inAir.get()) {
			return;
		}
		EntityLivingBase self = (EntityLivingBase) (Object) this;
		double before = speed.get();
		if (EffectMotion.isLevitating(self)) {
			motionY = EffectMotion.levitate(self, before) * etfuturum$AIR_DRAG;
		} else if (EffectMotion.isFallingSlowly(self, before) && (!worldObj.isRemote || worldObj.blockExists((int) posX, 0, (int) posZ))) {
			//The client holds everything in place where the world isn't there yet. Other mods change gravity, so it's taken from what happened
			double gravity = before - motionY / etfuturum$AIR_DRAG;
			motionY = (before - EffectMotion.slowGravity(gravity)) * etfuturum$AIR_DRAG;
		}
	}

	/** Speeds this close to standing still would be stopped before they add up, so they become the slowest one that isn't. */
	@ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "CONSTANT", args = "doubleValue=0.02D", ordinal = 0), require = 0)
	private double etfuturum$sinkSlowlyInWater(double gravity) {
		if (!EffectMotion.isFallingSlowly((EntityLivingBase) (Object) this, motionY) || gravity == 0) {
			return gravity;
		}
		double slow = EffectMotion.slowSinking(gravity);
		return Math.abs(motionY - slow) < etfuturum$SLOWEST ? motionY + etfuturum$SLOWEST : slow;
	}

	@ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "CONSTANT", args = "doubleValue=0.02D", ordinal = 1), require = 0)
	private double etfuturum$sinkSlowlyInLava(double gravity) {
		return EffectMotion.isFallingSlowly((EntityLivingBase) (Object) this, motionY) ? EffectMotion.slowSinking(gravity) : gravity;
	}
}
