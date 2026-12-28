package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.ducks.IStuckEntity;
import ganymedes01.etfuturum.entities.FluidPhysics;
import ganymedes01.etfuturum.entities.SlowBlocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class MixinEntity implements IStuckEntity {

	@Shadow
	public double motionX;
	@Shadow
	public double motionY;
	@Shadow
	public double motionZ;
	@Shadow
	public boolean noClip;

	/** 0 if nothing slows it down. */
	@Unique
	private double etfuturum$horizontalSpeed;
	@Unique
	private double etfuturum$verticalSpeed;
	/** For the move that has started. Servers with Bukkit already find what slows the next one down at its start. */
	@Unique
	private double etfuturum$currentHorizontalSpeed;
	@Unique
	private double etfuturum$currentVerticalSpeed;

	@Shadow
	public abstract boolean handleLavaMovement();

	@Override
	public void etfuturum$slowDown(double horizontal, double vertical) {
		etfuturum$horizontalSpeed = horizontal;
		etfuturum$verticalSpeed = vertical;
	}

	@Unique
	private boolean etfuturum$isSlowed() {
		return etfuturum$currentHorizontalSpeed != 0 && !noClip;
	}

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private double etfuturum$slowX(double x) {
		etfuturum$currentHorizontalSpeed = etfuturum$horizontalSpeed;
		etfuturum$currentVerticalSpeed = etfuturum$verticalSpeed;
		etfuturum$horizontalSpeed = 0;
		return etfuturum$isSlowed() ? x * etfuturum$currentHorizontalSpeed : x;
	}

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private double etfuturum$slowY(double y) {
		return etfuturum$isSlowed() ? y * etfuturum$currentVerticalSpeed : y;
	}

	@ModifyVariable(method = "moveEntity", at = @At("HEAD"), argsOnly = true, ordinal = 2)
	private double etfuturum$slowZ(double z) {
		return etfuturum$isSlowed() ? z * etfuturum$currentHorizontalSpeed : z;
	}

	@Inject(method = "moveEntity", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;isInWeb:Z", ordinal = 0))
	private void etfuturum$stop(double x, double y, double z, CallbackInfo ci) {
		if (etfuturum$currentHorizontalSpeed != 0) {
			motionX = 0;
			motionY = 0;
			motionZ = 0;
		}
	}

	/** The lava hurts enough, being on fire doesn't add to it. */
	@WrapWithCondition(method = "onEntityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"), require = 0)
	private boolean etfuturum$burnOnlyOutsideOfLava(Entity entity, DamageSource source, float damage) {
		return source != DamageSource.onFire || !handleLavaMovement();
	}

	/** Neither does it burn like a fire. */
	@WrapWithCondition(method = "moveEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;dealFireDamage(I)V"), require = 0)
	private boolean etfuturum$lavaIsNoFire(Entity entity, int damage) {
		return !handleLavaMovement();
	}

	@WrapOperation(method = "handleWaterMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;handleMaterialAcceleration(Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/block/material/Material;Lnet/minecraft/entity/Entity;)Z"))
	private boolean etfuturum$followCurrent(World world, AxisAlignedBB box, Material fluid, Entity entity, Operation<Boolean> original) {
		return FluidPhysics.ownsWater() ? FluidPhysics.push(entity, fluid) : original.call(world, box, fluid, entity);
	}

	@Inject(method = "onEntityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;handleWaterMovement()Z"))
	private void etfuturum$followLavaCurrent(CallbackInfo ci) {
		FluidPhysics.push((Entity) (Object) this, Material.lava);
	}

	@WrapOperation(method = "handleLavaMovement", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;isMaterialInBB(Lnet/minecraft/util/AxisAlignedBB;Lnet/minecraft/block/material/Material;)Z"))
	private boolean etfuturum$touchLava(World world, AxisAlignedBB box, Material fluid, Operation<Boolean> original) {
		return FluidPhysics.getDepth((Entity) (Object) this, fluid) > 0;
	}

	/** Once in a tick, and not once for every block that is touched. */
	@Inject(method = "moveEntity", at = @At("TAIL"))
	private void etfuturum$slowDownOnBlock(double x, double y, double z, CallbackInfo ci) {
		if (!noClip) {
			SlowBlocks.slowDown((Entity) (Object) this);
		}
	}
}
