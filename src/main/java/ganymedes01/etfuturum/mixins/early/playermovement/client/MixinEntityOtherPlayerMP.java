package ganymedes01.etfuturum.mixins.early.playermovement.client;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The server tells about the head only every few ticks.
 */
@Mixin(EntityOtherPlayerMP.class)
public abstract class MixinEntityOtherPlayerMP extends AbstractClientPlayer {

	@Unique
	private static final int ETFUTURUM$HEAD_STEPS = 3;

	@Unique
	private float etfuturum$headYaw;
	@Unique
	private int etfuturum$headSteps;

	private MixinEntityOtherPlayerMP(World world, GameProfile profile) {
		super(world, profile);
	}

	@Override
	public void setRotationYawHead(float yaw) {
		if (ticksExisted == 0) {
			super.setRotationYawHead(yaw);
			return;
		}
		etfuturum$headYaw = yaw;
		etfuturum$headSteps = ETFUTURUM$HEAD_STEPS;
	}

	@Inject(method = "onLivingUpdate", at = @At("TAIL"))
	private void turnHead(CallbackInfo ci) {
		if (etfuturum$headSteps > 0) {
			rotationYawHead += MathHelper.wrapAngleTo180_float(etfuturum$headYaw - rotationYawHead) / etfuturum$headSteps--;
		}
	}
}
