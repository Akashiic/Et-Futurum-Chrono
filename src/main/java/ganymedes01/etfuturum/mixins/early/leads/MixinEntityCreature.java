package ganymedes01.etfuturum.mixins.early.leads;

import ganymedes01.etfuturum.leash.Leashes;
import net.minecraft.entity.EntityCreature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityCreature.class)
public class MixinEntityCreature {

	@ModifyConstant(method = "updateLeashedState", constant = @Constant(floatValue = 10.0F))
	private float breakLater(float distance) {
		return (float) Leashes.MAX_DISTANCE;
	}
}
