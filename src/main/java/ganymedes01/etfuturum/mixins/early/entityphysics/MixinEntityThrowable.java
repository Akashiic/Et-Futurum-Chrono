package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.entities.EntityLlamaSpit;
import ganymedes01.etfuturum.entities.ProjectileMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Random;

/**
 * Thrown things get slower and fall before they move, and not after it. The ones of other mods stay as they are.
 */
@Mixin(EntityThrowable.class)
public abstract class MixinEntityThrowable extends Entity {

	@Unique
	private static final float ETFUTURUM$AIR_DRAG = 0.99F;
	@Unique
	private static final float ETFUTURUM$WATER_DRAG = 0.8F;

	@Unique
	private final boolean etfuturum$isModern = ProjectileMotion.isModern(this) && !((Object) this instanceof EntityLlamaSpit);

	@Shadow
	protected boolean inGround;

	@Unique
	private boolean etfuturum$leftShooter;

	private MixinEntityThrowable(World world) {
		super(world);
	}

	@Shadow
	protected abstract float getGravityVelocity();

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void etfuturum$slowDownFirst(CallbackInfo ci) {
		if (!etfuturum$isModern || inGround) {
			return;
		}
		float drag = ProjectileMotion.isInWater(this) ? ETFUTURUM$WATER_DRAG : ETFUTURUM$AIR_DRAG;
		motionX *= drag;
		motionY = (motionY - getGravityVelocity()) * drag;
		motionZ *= drag;
	}

	@ModifyConstant(method = "onUpdate", constant = {@Constant(floatValue = 0.99F), @Constant(floatValue = 0.8F)})
	private float etfuturum$noDragAfter(float drag) {
		return etfuturum$isModern ? 1 : drag;
	}

	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityThrowable;getGravityVelocity()F"))
	private float etfuturum$noGravityAfter(float gravity) {
		return etfuturum$isModern ? 0 : gravity;
	}

	@Inject(method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;)V", at = @At("RETURN"))
	private void etfuturum$moveWithShooter(World world, EntityLivingBase shooter, CallbackInfo ci) {
		if (ProjectileMotion.isModern(this)) {
			ProjectileMotion.startInMiddle(this, shooter);
			ProjectileMotion.addMotionOf(shooter, this);
		}
	}

	@WrapOperation(method = "setThrowableHeading", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextGaussian()D"))
	private double etfuturum$spreadEvenly(Random random, Operation<Double> original) {
		return ProjectileMotion.isModern(this) ? (random.nextDouble() - random.nextDouble()) * ProjectileMotion.SPREAD : original.call(random);
	}

	/** They don't hit who shot them, or what that one rides, before they got away from them. */
	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getEntitiesWithinAABBExcludingEntity(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
	private List<Entity> etfuturum$spareShooter(List<Entity> targets) {
		if (etfuturum$leftShooter || !ProjectileMotion.isModern(this)) {
			return targets;
		}
		Entity shooter = ((EntityThrowable) (Object) this).getThrower();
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

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/EntityThrowable;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
	private void etfuturum$hitAtPlace(EntityThrowable projectile, MovingObjectPosition hit, Operation<Void> original) {
		ProjectileMotion.hit(projectile, hit, () -> original.call(projectile, hit));
	}
}
