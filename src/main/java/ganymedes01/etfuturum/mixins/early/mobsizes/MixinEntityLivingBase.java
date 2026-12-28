package ganymedes01.etfuturum.mixins.early.mobsizes;

import ganymedes01.etfuturum.entities.MobSize;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The old sizes are set in many places, so this changes them on their way.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	/** 0 if the old height is still right. */
	@Unique
	private float etfuturum$eyeHeight;

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	/**
	 * Mobs as large as a player never set their size.
	 */
	@Inject(method = "<init>", at = @At("RETURN"))
	private void changeDefaultSize(World world, CallbackInfo ci) {
		MobSize.Box size = MobSize.getDefault(this);
		if (size != null) {
			etfuturum$eyeHeight = size.eyeHeight;
			super.setSize(size.width, size.height);
		}
	}

	@Override
	protected void setSize(float width, float height) {
		MobSize.Box size = MobSize.get(this, width, height);
		if (size == null) {
			etfuturum$eyeHeight = 0;
		} else {
			etfuturum$eyeHeight = size.eyeHeight;
			width = size.width;
			height = size.height;
		}
		super.setSize(width, height);
	}

	@Inject(method = "getEyeHeight", at = @At("HEAD"), cancellable = true)
	private void changeEyeHeight(CallbackInfoReturnable<Float> cir) {
		if (etfuturum$eyeHeight > 0) {
			cir.setReturnValue(etfuturum$eyeHeight);
		}
	}
}
