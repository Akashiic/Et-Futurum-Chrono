package ganymedes01.etfuturum.mixins.early.idling;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIStroll;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIWander;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Tasks are only asked in every third tick, so mobs used to go for a walk every 360 ticks instead of 120.
 */
@Mixin(EntityAIWander.class)
public class MixinEntityAIWander {

	@Shadow
	private EntityCreature entity;

	@ModifyConstant(method = "shouldExecute", constant = @Constant(intValue = 120))
	private int walkMoreOften(int chance) {
		if (!ModernMobs.isKnown(entity)) {
			return chance;
		}
		Object self = this;
		return Math.round((self instanceof EntityAIStroll ? ((EntityAIStroll) self).getInterval() : chance) / 3F);
	}
}
