package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MixinEntity {

	@Shadow
	public World worldObj;
	@Shadow
	public double posX;
	@Shadow
	public double posZ;
	@Shadow
	public int ticksExisted;
	@Shadow
	public Entity ridingEntity;
	@Shadow
	@Final
	public AxisAlignedBB boundingBox;

	@Shadow
	public abstract boolean isInWater();

	@Inject(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;func_145780_a(IIILnet/minecraft/block/Block;)V"))
	private void etfuturum$emitStep(double x, double y, double z, CallbackInfo ci, @Local Block block) {
		if (!worldObj.isRemote) {
			etfuturum$emit(isInWater() ? VibrationEvent.SWIM : VibrationEvent.STEP, block);
		}
	}

	@Inject(method = "updateFallState", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;fall(F)V"))
	private void etfuturum$emitHitGround(double distance, boolean onGround, CallbackInfo ci) {
		if (!worldObj.isRemote) {
			etfuturum$emit(VibrationEvent.HIT_GROUND, worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY - 0.2D), MathHelper.floor_double(posZ)));
		}
	}

	@Inject(method = "handleWaterMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getSplashSound()Ljava/lang/String;"))
	private void etfuturum$emitSplash(CallbackInfoReturnable<Boolean> cir) {
		if (!worldObj.isRemote) {
			etfuturum$emit(VibrationEvent.SPLASH, null);
		}
	}

	@Inject(method = "mountEntity", at = @At("HEAD"))
	private void etfuturum$emitMount(Entity entity, CallbackInfo ci) {
		if (!worldObj.isRemote && ticksExisted > 0 && entity != ridingEntity) { //Riders that are loaded with their vehicle mount it again
			etfuturum$emit(entity == null ? VibrationEvent.ENTITY_DISMOUNT : VibrationEvent.ENTITY_MOUNT, null);
		}
	}

	private void etfuturum$emit(VibrationEvent event, Block affectedBlock) {
		VibrationManager.emit(worldObj, event, posX, boundingBox.minY, posZ, (Entity) (Object) this, affectedBlock);
	}
}
