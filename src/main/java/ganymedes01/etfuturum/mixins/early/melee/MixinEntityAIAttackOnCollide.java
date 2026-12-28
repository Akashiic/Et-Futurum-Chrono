package ganymedes01.etfuturum.mixins.early.melee;

import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.ai.EntityAIMeleeAttack;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The delay between two hits never worked, so mobs hit in each tick. Only the time in which nothing hurts the target again stopped them.
 */
@Mixin(EntityAIAttackOnCollide.class)
public class MixinEntityAIAttackOnCollide {

	@Unique
	private static final int etfuturum$ATTACK_INTERVAL = 20;

	@Shadow
	EntityCreature attacker;

	/** Not a countdown, because the task ends and starts again all the time next to the target. */
	@Unique
	private int etfuturum$nextAttack;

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
