package ganymedes01.etfuturum.mixins.early.mobtasks;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.passive.EntityTameable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EntityAIOwnerHurtByTarget.class, EntityAIOwnerHurtTarget.class})
public abstract class MixinOwnerTargetTasks extends EntityAITarget {

	private MixinOwnerTargetTasks(EntityCreature creature, boolean checksSight) {
		super(creature, checksSight);
	}

	/**
	 * Those that were told to sit don't join the fights of their owner.
	 */
	@ModifyReturnValue(method = "shouldExecute", at = @At("RETURN"))
	private boolean staySitting(boolean executes) {
		if (!executes || !ModernMobs.isKnown(taskOwner)) {
			return executes;
		}
		EntityAISit sit = ((EntityTameable) taskOwner).func_70907_r();
		return !((EntityAISitAccessor) sit).etfuturum$isToldToSit();
	}
}
