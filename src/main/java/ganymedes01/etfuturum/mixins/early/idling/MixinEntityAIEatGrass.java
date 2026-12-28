package ganymedes01.etfuturum.mixins.early.idling;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIEatGrass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Tasks are only asked in every third tick, so sheep used to eat every 3000 ticks instead of 1000, and lambs every 150 instead of 50.
 */
@Mixin(EntityAIEatGrass.class)
public class MixinEntityAIEatGrass {

	@Shadow
	private EntityLiving field_151500_b;

	@ModifyConstant(method = "shouldExecute", constant = {@Constant(intValue = 50), @Constant(intValue = 1000)})
	private int eatMoreOften(int chance) {
		return ModernMobs.isKnown(field_151500_b) ? chance / 3 : chance;
	}
}
