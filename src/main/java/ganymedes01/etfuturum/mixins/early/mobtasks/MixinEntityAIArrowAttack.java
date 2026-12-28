package ganymedes01.etfuturum.mixins.early.mobtasks;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntityAIArrowAttack.class)
public class MixinEntityAIArrowAttack {

	@Unique
	private static final int etfuturum$AIM_TIME = 5;

	@Shadow
	private EntityLiving entityHost;

	/**
	 * Stops walking and starts to shoot soon after it sees the target.
	 */
	@ModifyConstant(method = "updateTask", constant = @Constant(intValue = 20))
	private int aimFaster(int time) {
		return ModernMobs.isKnown(entityHost) ? etfuturum$AIM_TIME : time;
	}

	/**
	 * Shoots while it walks towards a target that it sees, even if that is out of the range where it would stop.
	 */
	@ModifyExpressionValue(method = "updateTask", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIArrowAttack;field_82642_h:F", opcode = Opcodes.GETFIELD, ordinal = 1))
	private float shootFromFarther(float rangeSq) {
		return ModernMobs.isKnown(entityHost) ? Float.MAX_VALUE : rangeSq;
	}
}
