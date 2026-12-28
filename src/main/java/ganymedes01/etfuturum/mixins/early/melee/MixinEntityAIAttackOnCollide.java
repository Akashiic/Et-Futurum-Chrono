package ganymedes01.etfuturum.mixins.early.melee;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.pathfinding.PathEntity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The delay between two hits never worked, so mobs hit in each tick. Only the time in which nothing hurts the target again stopped them.
 */
@Mixin(EntityAIAttackOnCollide.class)
public class MixinEntityAIAttackOnCollide {

	@Unique
	private static final int etfuturum$ATTACK_INTERVAL = 20;

	@Shadow
	EntityCreature attacker;

	@Shadow
	PathEntity entityPathEntity;

	@Shadow
	Class<?> classTarget;

	@Shadow(remap = false)
	private int failedPathFindingPenalty;

	@Unique
	private int etfuturum$nextAttack;

	@Unique
	private int etfuturum$nextCheck;

	/**
	 * It also starts without a path if the target is in reach.
	 */
	@Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
	private void checkOncePerSecond(CallbackInfoReturnable<Boolean> cir) {
		if (!ModernMobs.isKnown(attacker)) {
			return;
		}
		if (attacker.ticksExisted < etfuturum$nextCheck) {
			cir.setReturnValue(false);
			return;
		}
		etfuturum$nextCheck = attacker.ticksExisted + EntityAIMeleeAttack.CHECK_INTERVAL;
		EntityLivingBase target = attacker.getAttackTarget();
		if (target == null || !target.isEntityAlive() || classTarget != null && !classTarget.isAssignableFrom(target.getClass())) {
			cir.setReturnValue(false);
			return;
		}
		entityPathEntity = attacker.getNavigator().getPathToEntityLiving(target);
		cir.setReturnValue(entityPathEntity != null || EntityAIMeleeAttack.isInReach(attacker, target));
	}

	@Inject(method = "startExecuting", at = @At("HEAD"))
	private void attackAtOnce(CallbackInfo ci) {
		etfuturum$nextAttack = 0;
	}

	/**
	 * Forge makes them wait longer and longer when the target has moved on while they came, so they stood around next to targets that run.
	 */
	@Inject(method = "updateTask", at = @At("HEAD"))
	private void keepFollowing(CallbackInfo ci) {
		if (ModernMobs.isKnown(attacker)) {
			failedPathFindingPenalty = 0;
		}
	}

	@Inject(method = "updateTask", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/ai/EntityAIAttackOnCollide;attackTick:I", opcode = Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER), cancellable = true)
	private void attackOncePerSecond(CallbackInfo ci) {
		if (!ModernMobs.isKnown(attacker)) {
			return;
		}
		EntityLivingBase target = attacker.getAttackTarget();
		if (attacker.ticksExisted >= etfuturum$nextAttack && EntityAIMeleeAttack.isInReach(attacker, target) && attacker.getEntitySenses().canSee(target)) {
			etfuturum$nextAttack = attacker.ticksExisted + etfuturum$ATTACK_INTERVAL;
			if (attacker.getHeldItem() != null) {
				attacker.swingItem();
			}
			attacker.attackEntityAsMob(target);
		}
		ci.cancel();
	}
}
