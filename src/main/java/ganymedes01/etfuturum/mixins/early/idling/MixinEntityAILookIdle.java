package ganymedes01.etfuturum.mixins.early.idling;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAILookIdle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The chance was made for every second tick, but tasks are asked in every third one.
 */
@Mixin(EntityAILookIdle.class)
public class MixinEntityAILookIdle {

	@Shadow
	private EntityLiving idleEntity;

	@ModifyConstant(method = "shouldExecute", constant = @Constant(floatValue = 0.02F))
	private float lookMoreOften(float chance) {
		return ModernMobs.isKnown(idleEntity) ? chance * 1.5F : chance;
	}
}
