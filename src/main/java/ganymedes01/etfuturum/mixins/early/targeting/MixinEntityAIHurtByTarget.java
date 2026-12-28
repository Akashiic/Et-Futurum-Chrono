package ganymedes01.etfuturum.mixins.early.targeting;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAITarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityAIHurtByTarget.class)
public abstract class MixinEntityAIHurtByTarget extends EntityAITarget {

	@Unique
	private static final int etfuturum$MEMORY = 300;

	@Unique
	private int etfuturum$unseenTime;

	public MixinEntityAIHurtByTarget(EntityCreature creature, boolean checksSight) {
		super(creature, checksSight);
	}

	@Inject(method = "startExecuting", at = @At("HEAD"))
	private void remember(CallbackInfo ci) {
		etfuturum$unseenTime = 0;
	}

	/**
	 * Gives up on attackers that it hasn't seen for a while.
	 */
	@Override
	public boolean continueExecuting() {
		if (!super.continueExecuting()) {
			return false;
		}
		EntityLivingBase target = taskOwner.getAttackTarget();
		if (target == null || !ModernMobs.isKnown(taskOwner)) {
			return true;
		}
		etfuturum$unseenTime = taskOwner.getEntitySenses().canSee(target) ? 0 : etfuturum$unseenTime + 1;
		return etfuturum$unseenTime <= etfuturum$MEMORY;
	}
}
