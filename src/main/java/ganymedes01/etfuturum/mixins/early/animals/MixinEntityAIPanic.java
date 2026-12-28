package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.entities.OwnerTeleport;
import ganymedes01.etfuturum.entities.PanicCauses;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityAIPanic.class)
public abstract class MixinEntityAIPanic extends EntityAIBase {

	@Unique
	private static final int etfuturum$RANGE = 5;

	@Unique
	private static final int etfuturum$LAST_STEP_TIME = 20;

	@Shadow
	private EntityCreature theEntityCreature;
	@Shadow
	private double speed;
	@Shadow
	private double randPosX;
	@Shadow
	private double randPosY;
	@Shadow
	private double randPosZ;

	@Unique
	private boolean etfuturum$runsToWater;
	@Unique
	private boolean etfuturum$forbidsWater;
	@Unique
	private int etfuturum$lastSteps;

	/**
	 * They remembered who hurt them for five seconds.
	 */
	@ModifyExpressionValue(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityCreature;getAITarget()Lnet/minecraft/entity/EntityLivingBase;"))
	private EntityLivingBase calmDown(EntityLivingBase attacker) {
		boolean isOver = theEntityCreature.ticksExisted - theEntityCreature.func_142015_aE/*getRevengeTimer*/() > PanicCauses.getMemory(theEntityCreature);
		return isOver && ModernMobs.isKnown(theEntityCreature) ? null : attacker;
	}

	/**
	 * They only ran from attackers and fire.
	 */
	@ModifyExpressionValue(method = "shouldExecute", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityCreature;isBurning()Z"))
	private boolean runFromDanger(boolean isBurning) {
		return isBurning || ModernMobs.isKnown(theEntityCreature) && PanicCauses.isAlarmed(theEntityCreature);
	}

	@Inject(method = "shouldExecute", at = @At("HEAD"), cancellable = true)
	private void runToWater(CallbackInfoReturnable<Boolean> cir) {
		etfuturum$runsToWater = theEntityCreature.isBurning() && ModernMobs.isKnown(theEntityCreature) && etfuturum$findWater();
		if (etfuturum$runsToWater) {
			cir.setReturnValue(true);
		}
	}

	/**
	 * Most animals can't go into water at other times.
	 */
	@Inject(method = "startExecuting", at = @At("HEAD"))
	private void allowWater(CallbackInfo ci) {
		etfuturum$lastSteps = 0;
		if (etfuturum$runsToWater && theEntityCreature.getNavigator().getAvoidsWater()) {
			etfuturum$forbidsWater = true;
			theEntityCreature.getNavigator().setAvoidsWater(false);
		}
	}

	/**
	 * Paths end when the side of an animal touches the water, so it has to go on for a bit.
	 */
	@ModifyReturnValue(method = "continueExecuting", at = @At("RETURN"))
	private boolean stepIntoWater(boolean isRunning) {
		if (isRunning || !etfuturum$runsToWater || !theEntityCreature.isBurning() || etfuturum$lastSteps++ >= etfuturum$LAST_STEP_TIME) {
			return isRunning;
		}
		theEntityCreature.getMoveHelper().setMoveTo(randPosX + 0.5D, randPosY, randPosZ + 0.5D, speed);
		return true;
	}

	/**
	 * Pets don't get lost while they run.
	 */
	@Override
	public void updateTask() {
		if (theEntityCreature instanceof EntityTameable && ModernMobs.isKnown(theEntityCreature)) {
			EntityTameable pet = (EntityTameable) theEntityCreature;
			EntityLivingBase owner = pet.isTamed() ? pet.getOwner() : null;
			if (owner != null && OwnerTeleport.isFarAway(pet, owner) && OwnerTeleport.canMoveTo(pet, owner)) {
				OwnerTeleport.teleport(pet, owner);
			}
		}
	}

	@Override
	public void resetTask() {
		etfuturum$runsToWater = false;
		if (etfuturum$forbidsWater) {
			etfuturum$forbidsWater = false;
			theEntityCreature.getNavigator().setAvoidsWater(true);
		}
	}

	@Unique
	private boolean etfuturum$findWater() {
		int x = MathHelper.floor_double(theEntityCreature.posX);
		int y = MathHelper.floor_double(theEntityCreature.boundingBox.minY);
		int z = MathHelper.floor_double(theEntityCreature.posZ);
		int closest = Integer.MAX_VALUE;
		for (int i = -etfuturum$RANGE; i <= etfuturum$RANGE; i++) {
			for (int j = -1; j <= 1; j++) {
				for (int k = -etfuturum$RANGE; k <= etfuturum$RANGE; k++) {
					int distance = Math.abs(i) + Math.abs(j) + Math.abs(k);
					if (distance < closest && theEntityCreature.worldObj.getBlock(x + i, y + j, z + k).getMaterial() == Material.water) {
						closest = distance;
						randPosX = x + i;
						randPosY = y + j;
						randPosZ = z + k;
					}
				}
			}
		}
		return closest != Integer.MAX_VALUE;
	}
}
