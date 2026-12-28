package ganymedes01.etfuturum.mixins.early.hunger;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * What makes players hungry. PlayerAPI moves the methods to others whose names begin with local.
 */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase {

	private MixinEntityPlayer(World world) {
		super(world);
	}

	@ModifyConstant(method = {"jump", "localJump"}, constant = @Constant(floatValue = 0.8F))
	private float etfuturum$changeSprintJump(float amount) {
		return 0.2F;
	}

	@ModifyConstant(method = {"jump", "localJump"}, constant = @Constant(floatValue = 0.2F))
	private float etfuturum$changeJump(float amount) {
		return 0.05F;
	}

	@ModifyConstant(method = {"attackTargetEntityWithCurrentItem", "localAttackTargetEntityWithCurrentItem"}, constant = @Constant(floatValue = 0.3F))
	private float etfuturum$changeAttack(float amount) {
		return 0.1F;
	}

	/**
	 * Swimming costs less and walking nothing.
	 */
	@WrapOperation(method = {"addMovementStat", "localAddMovementStat"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;addExhaustion(F)V"))
	private void etfuturum$changeMovement(EntityPlayer player, float amount, Operation<Void> original) {
		if (isInWater()) {
			original.call(player, amount * 0.01F / 0.015F);
		} else if (isSprinting()) {
			original.call(player, amount);
		}
	}

	/**
	 * It is the number for mining, that all blocks with an own way to drop something use too.
	 */
	@ModifyVariable(method = "addExhaustion", at = @At("HEAD"), argsOnly = true)
	private float etfuturum$changeMining(float amount) {
		return amount == 0.025F ? 0.005F : amount;
	}
}
