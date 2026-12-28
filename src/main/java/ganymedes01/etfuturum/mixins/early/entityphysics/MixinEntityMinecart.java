package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.FluidPhysics;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecarts are slower in water and are damaged by lava.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart extends Entity {

	@Unique
	private static final double ETFUTURUM$WATER_DRAG = 0.95D;
	@Unique
	private static final float ETFUTURUM$LAVA_DAMAGE = 4;

	private MixinEntityMinecart(World world) {
		super(world);
	}

	@Unique
	private float etfuturum$getSpeedFactor() {
		if ((Object) this instanceof EntityMinecartFurnace) {
			return isInWater() ? 0.375F : 0.5F;
		}
		return isInWater() ? 0.5F : 1;
	}

	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockRailBase;getRailMaxSpeed(Lnet/minecraft/world/World;Lnet/minecraft/entity/item/EntityMinecart;III)F", remap = false), require = 0)
	private float etfuturum$limitSpeedOnRail(float speed) {
		return speed * etfuturum$getSpeedFactor();
	}

	@ModifyVariable(method = "func_94088_b", at = @At("HEAD"), argsOnly = true)
	private double etfuturum$limitSpeedOffRail(double speed) {
		return speed * etfuturum$getSpeedFactor();
	}

	@Inject(method = "applyDrag", at = @At("TAIL"))
	private void etfuturum$slowDownInWater(CallbackInfo ci) {
		if (isInWater()) {
			motionX *= ETFUTURUM$WATER_DRAG;
			motionZ *= ETFUTURUM$WATER_DRAG;
		}
	}

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void etfuturum$touchFluids(CallbackInfo ci) {
		if (worldObj.isRemote || isDead) {
			return;
		}
		handleWaterMovement();
		FluidPhysics.push(this, Material.lava);
		if (handleLavaMovement()) {
			setFire(15);
			attackEntityFrom(DamageSource.lava, ETFUTURUM$LAVA_DAMAGE);
			fallDistance *= 0.5F;
		}
	}
}
