package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.ProjectileMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Fireballs get faster before they move, and always to where they already fly. The ones of other mods stay as they are.
 */
@Mixin(EntityFireball.class)
public abstract class MixinEntityFireball extends Entity {

	@Unique
	private static final float ETFUTURUM$WATER_DRAG = 0.8F;
	@Unique
	private static final double ETFUTURUM$ACCELERATION = 0.1D;

	@Unique
	private final boolean etfuturum$isModern = ProjectileMotion.isModern(this);

	@Shadow
	private boolean inGround;
	@Shadow
	public double accelerationX;
	@Shadow
	public double accelerationY;
	@Shadow
	public double accelerationZ;

	@Unique
	private boolean etfuturum$leftShooter;

	private MixinEntityFireball(World world) {
		super(world);
	}

	@Shadow
	protected abstract float getMotionFactor();

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void etfuturum$accelerateFirst(CallbackInfo ci) {
		if (!etfuturum$isModern || inGround) {
			return;
		}
		double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
		double acceleration = Math.sqrt(accelerationX * accelerationX + accelerationY * accelerationY + accelerationZ * accelerationZ);
		if (speed == 0) {
			motionX = accelerationX;
			motionY = accelerationY;
			motionZ = accelerationZ;
			speed = acceleration;
		}
		float drag = ProjectileMotion.isInWater(this) ? ETFUTURUM$WATER_DRAG : getMotionFactor();
		double factor = speed == 0 ? 0 : (1 + acceleration / speed) * drag;
		motionX *= factor;
		motionY *= factor;
		motionZ *= factor;
	}

	@ModifyExpressionValue(method = "onUpdate", at = {
			@At(value = "FIELD", target = "Lnet/minecraft/entity/projectile/EntityFireball;accelerationX:D", opcode = Opcodes.GETFIELD),
			@At(value = "FIELD", target = "Lnet/minecraft/entity/projectile/EntityFireball;accelerationY:D", opcode = Opcodes.GETFIELD),
			@At(value = "FIELD", target = "Lnet/minecraft/entity/projectile/EntityFireball;accelerationZ:D", opcode = Opcodes.GETFIELD) })
	private double etfuturum$noAccelerationAfter(double acceleration) {
		return etfuturum$isModern ? 0 : acceleration;
	}

	@ModifyExpressionValue(method = "onUpdate", at = {
			@At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityFireball;getMotionFactor()F"),
			@At(value = "CONSTANT", args = "floatValue=0.8F") })
	private float etfuturum$noDragAfter(float drag) {
		return etfuturum$isModern ? 1 : drag;
	}

	/** 1.7.10 doesn't save it, so they would stop */
	@Inject(method = "readEntityFromNBT", at = @At("TAIL"))
	private void etfuturum$keepAccelerating(NBTTagCompound compound, CallbackInfo ci) {
		double speed = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
		if (etfuturum$isModern && speed > 0 && accelerationX == 0 && accelerationY == 0 && accelerationZ == 0) {
			accelerationX = motionX / speed * ETFUTURUM$ACCELERATION;
			accelerationY = motionY / speed * ETFUTURUM$ACCELERATION;
			accelerationZ = motionZ / speed * ETFUTURUM$ACCELERATION;
		}
	}

	/** They don't hit who shot them, or what that one rides, before they got away from them. */
	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
	private List<Entity> etfuturum$spareShooter(List<Entity> targets) {
		if (etfuturum$leftShooter || !ProjectileMotion.isModern(this)) {
			return targets;
		}
		Entity shooter = ((EntityFireball) (Object) this).shootingEntity;
		etfuturum$leftShooter = ProjectileMotion.hasLeft(this, shooter);
		return etfuturum$leftShooter ? targets : ProjectileMotion.withoutShooter(targets, shooter);
	}

	@ModifyConstant(method = "onUpdate", constant = @Constant(floatValue = 0.3F))
	private float etfuturum$hitCloser(float margin) {
		return ProjectileMotion.getMargin(this, margin);
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/AxisAlignedBB;calculateIntercept(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;)Lnet/minecraft/util/MovingObjectPosition;"))
	private MovingObjectPosition etfuturum$startInside(AxisAlignedBB box, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		return ProjectileMotion.findEntity(this, box, start, end, original);
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;rayTraceBlocks(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;)Lnet/minecraft/util/MovingObjectPosition;"))
	private MovingObjectPosition etfuturum$flyThroughPlants(World world, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		return ProjectileMotion.findBlock(this, world, start, end, original);
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityFireball;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
	private void etfuturum$hitAtPlace(EntityFireball projectile, MovingObjectPosition hit, Operation<Void> original) {
		ProjectileMotion.hit(projectile, hit, () -> original.call(projectile, hit));
	}
}
