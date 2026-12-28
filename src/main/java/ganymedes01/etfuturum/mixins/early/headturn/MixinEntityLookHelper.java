package ganymedes01.etfuturum.mixins.early.headturn;

import ganymedes01.etfuturum.entities.IHeadTurnLimit;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityLookHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityLookHelper.class)
public class MixinEntityLookHelper {

	@Shadow
	private EntityLiving entity;

	@ModifyConstant(method = "onUpdateLook", constant = {@Constant(floatValue = 75.0F), @Constant(floatValue = -75.0F)})
	private float turnBodySooner(float limit) {
		return IHeadTurnLimit.get(entity, limit);
	}
}
