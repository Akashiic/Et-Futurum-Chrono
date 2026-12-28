package ganymedes01.etfuturum.mixins.early.vibrations;

import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.vibration.QuietMovement;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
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
	public double posY;
	@Shadow
	public double prevPosX;
	@Shadow
	public double prevPosY;
	@Shadow
	public double prevPosZ;
	@Shadow
	public boolean onGround;

	@Unique
	private double etfuturum$walkedDistance;
	@Unique
	private double etfuturum$flownDistance;
	@Unique
	private double etfuturum$nextStep = 1;
	@Unique
	private double etfuturum$nextFlap = 1;

	@Shadow
	public abstract boolean isInWater();

	@Shadow
	protected abstract boolean canTriggerWalking();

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

	/**
	 * Some don't have a sound for their steps, but can be heard by sculk. Those that flap can be heard in the air.
	 */
	@Inject(method = "moveEntity", at = @At("TAIL"))
	private void etfuturum$emitMovement(double x, double y, double z, CallbackInfo ci) {
		if (worldObj.isRemote || ridingEntity != null || !VibrationManager.hasListeners(worldObj)) {
			return;
		}
		Entity entity = (Entity) (Object) this;
		boolean isQuiet = QuietMovement.isQuietWalker(entity, canTriggerWalking());
		if (!isQuiet && !QuietMovement.canFlap(entity)) {
			return;
		}
		double distanceX = posX - prevPosX;
		double distanceY = posY - prevPosY;
		double distanceZ = posZ - prevPosZ;
		etfuturum$walkedDistance += Math.sqrt(distanceX * distanceX + distanceZ * distanceZ) * 0.6D;
		etfuturum$flownDistance += Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ) * 0.6D;
		Block ground = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY - 1.0E-5D), MathHelper.floor_double(posZ));
		if (ground.getMaterial() == Material.air) {
			if (QuietMovement.isFlapping(entity, etfuturum$flownDistance > etfuturum$nextFlap)) {
				etfuturum$nextFlap = etfuturum$flownDistance + 0.5D;
				etfuturum$emit(VibrationEvent.FLAP, null);
			}
		} else if (isQuiet && etfuturum$walkedDistance > etfuturum$nextStep) {
			//The server only knows after the movement if a player is on the ground
			boolean isWalking = onGround || entity instanceof EntityPlayer || worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(boundingBox.minY + 0.1D), MathHelper.floor_double(posZ)) instanceof BlockRailBase;
			if (isWalking || isInWater()) {
				etfuturum$nextStep = (int) etfuturum$walkedDistance + 1;
				etfuturum$emit(isWalking ? VibrationEvent.STEP : VibrationEvent.SWIM, isWalking ? ground : null);
			}
		}
	}

	private void etfuturum$emit(VibrationEvent event, Block affectedBlock) {
		VibrationManager.emit(worldObj, event, posX, boundingBox.minY, posZ, (Entity) (Object) this, affectedBlock);
	}
}
