package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.ducks.IShotRocket;
import ganymedes01.etfuturum.entities.EntityCrossbowFirework;
import ganymedes01.etfuturum.entities.FireworkRockets;
import ganymedes01.etfuturum.entities.ProjectileMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Rockets keep their speed when they get stuck, and explode at what they hit.
 */
@Mixin(EntityFireworkRocket.class)
public abstract class MixinEntityFireworkRocket extends Entity implements IShotRocket {

	@Unique
	private EntityLivingBase etfuturum$shooter;
	@Unique
	private boolean etfuturum$leftShooter;

	private MixinEntityFireworkRocket(World world) {
		super(world);
	}

	@Override
	public void etfuturum$setShooter(EntityLivingBase shooter) {
		etfuturum$shooter = shooter;
	}

	@ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 1.15D))
	private double etfuturum$accelerateInFreeSpace(double acceleration) {
		return isCollidedHorizontally && etfuturum$fliesAlone() ? 1 : acceleration;
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/item/EntityFireworkRocket;moveEntity(DDD)V"))
	private void etfuturum$hit(EntityFireworkRocket rocket, double x, double y, double z, Operation<Void> original) {
		if (!etfuturum$fliesAlone()) {
			original.call(rocket, x, y, z);
			return;
		}
		Entity target = null;
		MovingObjectPosition block = null;
		if (!worldObj.isRemote && etfuturum$shooter != null) {
			etfuturum$leftShooter |= ProjectileMotion.hasLeft(this, etfuturum$shooter);
			target = FireworkRockets.findEntity(rocket, entity -> etfuturum$leftShooter || !ProjectileMotion.isConnected(entity, etfuturum$shooter));
			block = FireworkRockets.findBlock(rocket);
		}
		original.call(rocket, x, y, z);
		motionX = x;
		motionY = y;
		motionZ = z;
		FireworkRockets.hit(rocket, etfuturum$shooter, target, block);
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;setEntityState(Lnet/minecraft/entity/Entity;B)V"))
	private void etfuturum$hurt(World world, Entity rocket, byte status, Operation<Void> original) {
		if (isDead) {
			return;
		}
		original.call(world, rocket, status);
		if (etfuturum$shooter != null) {
			FireworkRockets.dealDamage((EntityFireworkRocket) rocket, etfuturum$shooter);
		}
	}

	/** Those from crossbows and those that pull somebody do it on their own. */
	@Unique
	private boolean etfuturum$fliesAlone() {
		return ((Object) this).getClass() == EntityFireworkRocket.class;
	}
}
