package ganymedes01.etfuturum.mixins.early.idling;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.ai.EntityAILookAtVillager;
import net.minecraft.entity.monster.EntityIronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Newer versions ask tasks in every second tick instead of every third.
 */
@Mixin(EntityAILookAtVillager.class)
public class MixinEntityAILookAtVillager {

	@Shadow
	private EntityIronGolem theGolem;

	@ModifyConstant(method = "shouldExecute", constant = @Constant(intValue = 8000))
	private int offerFlowersMoreOften(int chance) {
		return ModernMobs.isKnown(theGolem) ? chance * 2 / 3 : chance;
	}
}
