package ganymedes01.etfuturum.mixins.early.entityphysics;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import ganymedes01.etfuturum.entities.EntityThrownTrident;
import ganymedes01.etfuturum.entities.ProjectileMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.Vec3;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(EntityArrow.class)
public abstract class MixinEntityArrow extends Entity {

	@Unique
	private static final float ETFUTURUM$AIR_DRAG = 0.99F;
	@Unique
	private static final float ETFUTURUM$WATER_DRAG = 0.6F;
	@Unique
	private static final double ETFUTURUM$DISTANCE_TO_BLOCK = 0.05D;

	private MixinEntityArrow(World world) {
		super(world);
	}

	@Inject(method = "onUpdate", at = @At("HEAD"))
	private void etfuturum$checkWater(CallbackInfo ci, @Share("wasInWater") LocalBooleanRef wasInWater) {
		wasInWater.set(ProjectileMotion.isInWater(this));
	}

	/** The water only slows them down from the tick after they reached it. */
	@ModifyExpressionValue(method = "onUpdate", at = @At(value = "CONSTANT", args = "floatValue=0.8F"), require = 0)
	private float etfuturum$slowDownInWater(float drag, @Share("wasInWater") LocalBooleanRef wasInWater) {
		return wasInWater.get() && !((Object) this instanceof EntityThrownTrident) ? ETFUTURUM$WATER_DRAG : ETFUTURUM$AIR_DRAG;
	}

	@Inject(method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;F)V", at = @At("RETURN"))
	private void etfuturum$moveWithShooter(World world, EntityLivingBase shooter, float power, CallbackInfo ci) {
		if (ProjectileMotion.isModern(this)) {
			ProjectileMotion.startInMiddle(this, shooter);
			ProjectileMotion.addMotionOf(shooter, this);
		}
	}

	@WrapOperation(method = "setThrowableHeading", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextGaussian()D"))
	private double etfuturum$spreadEvenly(Random random, Operation<Double> original) {
		return ProjectileMotion.isModern(this) ? (random.nextDouble() - random.nextDouble()) * ProjectileMotion.SPREAD : original.call(random);
	}

	@ModifyConstant(method = "onUpdate", constant = @Constant(floatValue = 0.3F))
	private float etfuturum$hitCloser(float margin) {
		return ProjectileMotion.getMargin(this, margin);
	}

	@WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/AxisAlignedBB;calculateIntercept(Lnet/minecraft/util/Vec3;Lnet/minecraft/util/Vec3;)Lnet/minecraft/util/MovingObjectPosition;"))
	private MovingObjectPosition etfuturum$startInside(AxisAlignedBB box, Vec3 start, Vec3 end, Operation<MovingObjectPosition> original) {
		return ProjectileMotion.findEntity(this, box, start, end, original);
	}

	/** The motion now ends at the block, but the arrow has already been moved back a bit from its start. */
	@Inject(method = "onUpdate", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/projectile/EntityArrow;arrowShake:I", opcode = Opcodes.PUTFIELD, ordinal = 1))
	private void etfuturum$rememberPlace(CallbackInfo ci, @Share("place") LocalRef<Vec3> place) {
		double length = Math.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
		double factor = length == 0 ? 1 : 1 + ETFUTURUM$DISTANCE_TO_BLOCK / length;
		place.set(Vec3.createVectorHelper(posX + motionX * factor - Math.signum(motionX) * ETFUTURUM$DISTANCE_TO_BLOCK,
				posY + motionY * factor - Math.signum(motionY) * ETFUTURUM$DISTANCE_TO_BLOCK, posZ + motionZ * factor - Math.signum(motionZ) * ETFUTURUM$DISTANCE_TO_BLOCK));
	}

	@Inject(method = "onUpdate", at = @At("TAIL"))
	private void etfuturum$stayAtPlace(CallbackInfo ci, @Share("place") LocalRef<Vec3> place) {
		if (place.get() != null && ProjectileMotion.isModern(this)) {
			setPosition(place.get().xCoord, place.get().yCoord, place.get().zCoord);
		}
	}
}
