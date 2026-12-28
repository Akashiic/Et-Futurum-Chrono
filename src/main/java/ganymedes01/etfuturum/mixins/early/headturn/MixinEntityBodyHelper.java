package ganymedes01.etfuturum.mixins.early.headturn;

import ganymedes01.etfuturum.entities.IHeadTurnLimit;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityBodyHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityBodyHelper.class)
public class MixinEntityBodyHelper {

	@Shadow
	private EntityLivingBase theLiving;

	@ModifyConstant(method = "func_75664_a", constant = @Constant(floatValue = 75.0F))
	private float turnBodySooner(float limit) {
		return IHeadTurnLimit.get(theLiving, limit);
	}
}
