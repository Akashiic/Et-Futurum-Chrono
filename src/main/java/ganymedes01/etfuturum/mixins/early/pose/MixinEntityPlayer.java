package ganymedes01.etfuturum.mixins.early.pose;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.ducks.IPosedPlayer;
import ganymedes01.etfuturum.pose.PlayerPose;
import ganymedes01.etfuturum.pose.PlayerPoses;
import ganymedes01.etfuturum.pose.PoseState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer extends EntityLivingBase implements IPosedPlayer {

	@Unique
	private PoseState etfuturum$poseState;

	private MixinEntityPlayer(World world) {
		super(world);
	}

	@Override
	public PoseState etfuturum$getPoseState() {
		//The constructors of the superclasses already ask for the height of the eyes
		if (etfuturum$poseState == null) {
			etfuturum$poseState = new PoseState();
		}
		return etfuturum$poseState;
	}

	@Override
	public void etfuturum$resize(PlayerPose pose) {
		setSize(width, pose.height);
	}

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void updatePose(CallbackInfo ci) {
		PlayerPoses.onTick((EntityPlayer) (Object) this);
	}

	@ModifyReturnValue(method = "getEyeHeight", at = @At("RETURN"))
	private float lowerEyes(float eyeHeight) {
		return PlayerPoses.lowerEyes((EntityPlayer) (Object) this, eyeHeight);
	}

	@Inject(method = "moveEntityWithHeading", at = @At("HEAD"))
	private void steerSwimmer(float strafe, float forward, CallbackInfo ci) {
		PlayerPoses.steer((EntityPlayer) (Object) this, isJumping);
	}
}
