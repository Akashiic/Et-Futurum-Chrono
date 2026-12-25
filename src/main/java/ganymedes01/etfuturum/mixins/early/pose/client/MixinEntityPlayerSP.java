package ganymedes01.etfuturum.mixins.early.pose.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.pose.PlayerPoses;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP extends AbstractClientPlayer {

	@Unique
	private static final float ETFUTURUM$SLOW = 0.3F;
	@Unique
	private static final float ETFUTURUM$SPRINTING_INPUT = 0.8F;

	@Shadow
	public MovementInput movementInput;

	private MixinEntityPlayerSP(World world, GameProfile profile) {
		super(world, profile);
	}

	@Inject(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER))
	private void changeInput(CallbackInfo ci) {
		boolean swimming = PlayerPoses.getState(this).isSwimming();
		if (movementInput.sneak) {
			if (swimming) {
				etfuturum$scaleInput(1 / ETFUTURUM$SLOW);
			}
			if (ConfigFunctions.enableSwimming && isInWater() && !isRiding() && !capabilities.isFlying) {
				motionY -= 0.04D;
			}
		} else if (PlayerPoses.isCrawling(this)) {
			etfuturum$scaleInput(ETFUTURUM$SLOW);
		} else if (PlayerPoses.isForcedToSneak(this)) {
			movementInput.sneak = true;
			etfuturum$scaleInput(ETFUTURUM$SLOW);
		}
		if (swimming) {
			//Going up twice is not meant to start flying
			flyToggleTimer = 0;
		}
	}

	@Unique
	private void etfuturum$scaleInput(float factor) {
		movementInput.moveForward *= factor;
		movementInput.moveStrafe *= factor;
	}

	@ModifyExpressionValue(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityPlayerSP;onGround:Z", ordinal = 0))
	private boolean startSprintingUnderWater(boolean onGround) {
		return onGround || ConfigFunctions.enableSwimming && PlayerPoses.isUnderWater(this);
	}

	//Swimmers neither stop at walls nor at the ground
	@WrapWithCondition(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;setSprinting(Z)V"))
	private boolean keepSwimming(EntityPlayerSP player, boolean sprinting) {
		return sprinting || !PlayerPoses.getState(player).isSwimming() || !isInWater()
				|| getFoodStats().getFoodLevel() <= 6 && !capabilities.allowFlying
				|| movementInput.moveForward < ETFUTURUM$SPRINTING_INPUT && !onGround && !movementInput.sneak;
	}
}
