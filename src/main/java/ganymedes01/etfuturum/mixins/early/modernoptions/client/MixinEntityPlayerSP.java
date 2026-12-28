package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.client.options.AutoJump;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.ScreenDistortion;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.MovementInput;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP extends AbstractClientPlayer {

	@Shadow
	public MovementInput movementInput;
	@Unique
	private boolean etfuturum$isJumpNeeded;
	@Unique
	private boolean etfuturum$isAutoJump;

	private MixinEntityPlayerSP(World world, GameProfile profile) {
		super(world, profile);
	}

	@Inject(method = "onLivingUpdate", at = @At("HEAD"))
	private void tickDistortion(CallbackInfo ci) {
		ScreenDistortion.tick((EntityPlayerSP) (Object) this, inPortal);
	}

	@ModifyExpressionValue(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "CONSTANT", args = "intValue=7", ordinal = 0))
	private int getSprintWindow(int ticks) {
		return ModernOption.SPRINT_WINDOW.get();
	}

	@Inject(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER))
	private void jump(CallbackInfo ci) {
		etfuturum$isAutoJump = etfuturum$isJumpNeeded;
		if (etfuturum$isJumpNeeded) {
			movementInput.jump = true;
			etfuturum$isJumpNeeded = false;
		}
	}

	/**
	 * Only the jumps of the player can start a flight.
	 */
	@ModifyExpressionValue(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/PlayerCapabilities;allowFlying:Z", opcode = Opcodes.GETFIELD, ordinal = 1))
	private boolean canStartFlight(boolean allowFlying) {
		return allowFlying && !etfuturum$isAutoJump;
	}

	@Inject(method = "onLivingUpdate", at = @At("TAIL"))
	private void findObstacle(CallbackInfo ci) {
		etfuturum$isJumpNeeded = AutoJump.isNeeded((EntityPlayerSP) (Object) this, posX - prevPosX, posZ - prevPosZ);
	}
}
