package ganymedes01.etfuturum.mixins.early.mobswimming;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EntityLivingBase.class, priority = 900)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final int etfuturum$SKELETON_HORSE = 4;
	@Unique
	private static final float etfuturum$ACCELERATION = 0.02F;
	@Unique
	private static final double etfuturum$SPRINTING_DRAG = 0.9D;
	@Unique
	private static final double etfuturum$SKELETON_HORSE_DRAG = 0.96D;
	@Unique
	private static final double etfuturum$GRAVITY = 0.005D;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Unique
	private boolean etfuturum$isModernMob() {
		return (Object) this instanceof EntityLiving && ModernMobs.isKnown(this);
	}

	//The first call and the first constants are those of water
	@ModifyArg(method = "moveEntityWithHeading", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;moveFlying(FFF)V", ordinal = 0), index = 2)
	private float swimSlower(float speed) {
		return etfuturum$isModernMob() ? etfuturum$ACCELERATION : speed;
	}

	@ModifyExpressionValue(method = "moveEntityWithHeading", at = {@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 0),
			@At(value = "CONSTANT", args = "doubleValue=0.800000011920929D", ordinal = 2)})
	private double changeDrag(double drag) {
		if (!etfuturum$isModernMob()) {
			return drag;
		}
		if ((Object) this instanceof EntityHorse horse && horse.getHorseType() == etfuturum$SKELETON_HORSE) {
			return etfuturum$SKELETON_HORSE_DRAG;
		}
		return isSprinting() ? etfuturum$SPRINTING_DRAG : drag;
	}

	@ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "CONSTANT", args = "doubleValue=0.02D", ordinal = 0))
	private double sinkSlower(double gravity) {
		return etfuturum$isModernMob() ? etfuturum$GRAVITY : gravity;
	}
}
