package ganymedes01.etfuturum.mixins.early.mobsizes;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.passive.EntityHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityHorse.class)
public abstract class MixinEntityHorse {

	@Unique
	private static final int etfuturum$DONKEY = 1;
	@Unique
	private static final int etfuturum$MULE = 2;

	@Shadow
	public abstract int getHorseType();

	/**
	 * In 1.7.10 foals grow a bit each tick, and that makes the game think that they are in the air, so they can't walk on their own.
	 */
	@ModifyExpressionValue(method = "setScaleForAge", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntityHorse;getHorseSize()F"))
	private float keepSize(float size) {
		EntityHorse horse = (EntityHorse) (Object) this;
		if (!ModernMobs.isKnown(horse) || size >= 1) {
			return size;
		}
		return getHorseType() == etfuturum$DONKEY || getHorseType() == etfuturum$MULE ? 0.5F : 0.7F;
	}
}
