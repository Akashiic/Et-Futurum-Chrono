package ganymedes01.etfuturum.mixins.early.moblayers.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBlaze;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The rods of this version are 1 radian apart, which leaves a gap in each ring.
 */
@Mixin(ModelBlaze.class)
public abstract class MixinModelBlaze extends ModelBase {

	@Unique
	private static final float etfuturum$QUARTER_TURN = (float) Math.PI / 2;

	@ModifyConstant(method = "setRotationAngles", constant = @Constant(floatValue = 1))
	private float etfuturum$spreadRods(float angle) {
		return (Object) this.getClass() == ModelBlaze.class ? etfuturum$QUARTER_TURN : angle;
	}
}
