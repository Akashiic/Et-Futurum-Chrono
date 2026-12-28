package ganymedes01.etfuturum.mixins.early.playermovement.client;

import ganymedes01.etfuturum.core.handlers.ShieldEventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final float ETFUTURUM$MAX_HEAD_TURN = 50;
	@Unique
	private static final float ETFUTURUM$MAX_HEAD_TURN_BLOCKING = 15;

	@Shadow
	public float renderYawOffset;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Inject(method = "func_110146_f", at = @At("HEAD"), cancellable = true)
	private void turnBody(float direction, float distance, CallbackInfoReturnable<Float> cir) {
		if (!worldObj.isRemote || !((Object) this instanceof EntityPlayer player)) {
			return;
		}
		renderYawOffset += MathHelper.wrapAngleTo180_float(direction - renderYawOffset) * 0.3F;
		float headTurn = MathHelper.wrapAngleTo180_float(rotationYaw - renderYawOffset);
		float maxHeadTurn = ShieldEventHandler.getRaisedShield(player) != null ? ETFUTURUM$MAX_HEAD_TURN_BLOCKING : ETFUTURUM$MAX_HEAD_TURN;
		renderYawOffset = rotationYaw - MathHelper.clamp_float(headTurn, -maxHeadTurn, maxHeadTurn);
		cir.setReturnValue(Math.abs(headTurn) >= 90 ? -distance : distance);
	}
}
