package ganymedes01.etfuturum.mixins.early.falls;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.FallRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	/** The way to the ground counts too, and not only until the tick before. */
	@Inject(method = "updateFallState", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/EntityLivingBase;fallDistance:F", ordinal = 0))
	private void etfuturum$countLastTick(double moved, boolean landed, CallbackInfo ci) {
		if (moved >= 0 || isInWater()) {
			return;
		}
		fallDistance -= (float) moved;
		if (FallRules.fellThroughSoftBlock((EntityLivingBase) (Object) this, -moved)) {
			fallDistance = 0;
		}
	}

	@WrapOperation(method = "fall", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MathHelper;ceiling_float_int(F)I"), require = 0)
	private int etfuturum$roundDown(float distance, Operation<Integer> original) {
		return FallRules.getDamage((EntityLivingBase) (Object) this, distance);
	}
}
