package ganymedes01.etfuturum.mixins.early.animals;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITempt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * The time until they follow someone again was only counted in every third tick.
 */
@Mixin(EntityAITempt.class)
public class MixinEntityAITempt {

	@Shadow
	private EntityCreature temptedEntity;

	@ModifyConstant(method = "resetTask", constant = @Constant(intValue = 100))
	private int followSooner(int ticks) {
		return ModernMobs.isKnown(temptedEntity) ? ticks / 3 : ticks;
	}
}
