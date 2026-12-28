package ganymedes01.etfuturum.mixins.early.wolves.client;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf extends EntityTameable {

	@Unique
	private static final int etfuturum$HEALTH = 18;

	protected MixinEntityWolf(World world) {
		super(world);
	}

	@Shadow
	public abstract boolean isAngry();

	/**
	 * The tail of tamed ones shows how much of their health is left.
	 */
	@Inject(method = "getTailRotation", at = @At("HEAD"), cancellable = true)
	private void showHealth(CallbackInfoReturnable<Float> cir) {
		if (isTamed() && !isAngry() && ModernMobs.isKnown(this)) {
			float lost = Math.max(0, 1 - dataWatcher.getWatchableObjectFloat(etfuturum$HEALTH) / getMaxHealth());
			cir.setReturnValue((0.55F - lost * 0.4F) * (float) Math.PI);
		}
	}
}
