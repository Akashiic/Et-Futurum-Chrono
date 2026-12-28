package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityArrow.class)
public abstract class MixinEntityArrow extends Entity {

	@Unique
	private static final float ETFUTURUM$AIR_DRAG = 0.99F;
	@Unique
	private static final float ETFUTURUM$WATER_DRAG = 0.6F;

	private MixinEntityArrow(World world) {
		super(world);
	}

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void etfuturum$checkWater(CallbackInfo ci, @Share("wasInWater") LocalBooleanRef wasInWater) {
		wasInWater.set(isInWater());
	}

	/** The water only slows them down from the tick after they reached it. */
	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "CONSTANT", args = "floatValue=0.8F"), require = 0)
	private float etfuturum$slowDownInWater(float drag, @Share("wasInWater") LocalBooleanRef wasInWater) {
		return wasInWater.get() ? ETFUTURUM$WATER_DRAG : ETFUTURUM$AIR_DRAG;
	}
}
