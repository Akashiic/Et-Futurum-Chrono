package ganymedes01.etfuturum.mixins.early.targeting;

import ganymedes01.etfuturum.entities.MobVisibility;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.PlayerSearch;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EntityAINearestAttackableTarget.class)
public abstract class MixinEntityAINearestAttackableTarget extends EntityAITarget {

	@Unique
	private static final int etfuturum$USUAL_CHANCE = 3;

	@Shadow
	@Final
	private Class<?> targetClass;
	@Shadow
	@Final
	private int targetChance;
	@Shadow
	@Final
	private IEntitySelector targetEntitySelector;
	@Shadow
	protected EntityLivingBase targetEntity;

	public MixinEntityAINearestAttackableTarget(EntityCreature creature, boolean checksSight) {
		super(creature, checksSight);
	}

	/**
	 * Looks as far up and down as to the sides, not only four blocks, and takes into account how visible the target is.
	 */
	@Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
	private void searchAround(CallbackInfoReturnable<Boolean> cir) {
		if (!ModernMobs.isKnown(taskOwner)) {
			return;
		}
		//Only those that attack everything look for targets all the time
		int chance = targetChance == 0 && targetClass != EntityLivingBase.class ? etfuturum$USUAL_CHANCE : targetChance;
		if (chance > 0 && taskOwner.getRNG().nextInt(chance) != 0) {
			cir.setReturnValue(false);
			return;
		}
		double range = getTargetDistance();
		EntityLivingBase found = targetClass == EntityPlayer.class
				? PlayerSearch.findNearest(taskOwner, range, targetEntitySelector::isEntityApplicable)
				: etfuturum$findNearest(range);
		if (found != null) {
			targetEntity = found;
		}
		cir.setReturnValue(found != null);
	}

	@SuppressWarnings("unchecked")
	private EntityLivingBase etfuturum$findNearest(double range) {
		EntityLivingBase nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (Object entity : (List<Object>) taskOwner.worldObj.getEntitiesWithinAABB(targetClass, taskOwner.boundingBox.expand(range, range, range))) {
			if (!(entity instanceof EntityLivingBase target)) {
				continue;
			}
			double distance = taskOwner.getDistanceSqToEntity(target);
			double visibleRange = MobVisibility.getRange(taskOwner, target, range);
			if (distance < nearestDistance && distance <= visibleRange * visibleRange && targetEntitySelector.isEntityApplicable(target)) {
				nearest = target;
				nearestDistance = distance;
			}
		}
		return nearest;
	}
}
