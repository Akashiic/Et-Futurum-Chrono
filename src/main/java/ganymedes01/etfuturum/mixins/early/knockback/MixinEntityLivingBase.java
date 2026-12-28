package ganymedes01.etfuturum.mixins.early.knockback;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import ganymedes01.etfuturum.combat.ArmorRules;
import ganymedes01.etfuturum.entities.EntityAbstractWindCharge;
import ganymedes01.etfuturum.ducks.IKnockbackTarget;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Resistance makes knockback weaker instead of sometimes stopping it, and who is in the air is not thrown higher.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity implements IKnockbackTarget {

	@Unique
	private static final float etfuturum$NORMAL_POWER = 0.4F;

	@Unique
	private float etfuturum$knockbackPower = etfuturum$NORMAL_POWER;

	@Unique
	private static final double etfuturum$MIN_DISTANCE = 1.0E-5D;

	private MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract void knockBack(Entity attacker, float damage, double x, double z);

	@Override
	public void etfuturum$knockBack(Entity attacker, float power, double x, double z) {
		etfuturum$knockbackPower = power;
		try {
			knockBack(attacker, 0, x, z);
		} finally {
			etfuturum$knockbackPower = etfuturum$NORMAL_POWER;
		}
	}

	/**
	 * Projectiles push the way they fly, wherever the shooter is, and potions, fireworks and wind charges away from where they burst.
	 */
	@WrapOperation(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;knockBack(Lnet/minecraft/entity/Entity;FDD)V"))
	private void pushAlongFlight(EntityLivingBase hurt, Entity attacker, float damage, double x, double z, Operation<Void> original, @Local(argsOnly = true) DamageSource source) {
		Entity projectile = source.getSourceOfDamage();
		if (projectile instanceof EntityPotion || projectile instanceof EntityFireworkRocket || projectile instanceof EntityAbstractWindCharge) {
			x = projectile.posX - posX;
			z = projectile.posZ - posZ;
		} else if (projectile instanceof IProjectile || projectile instanceof EntityFireball) {
			x = -projectile.motionX;
			z = -projectile.motionZ;
		}
		while (x * x + z * z < etfuturum$MIN_DISTANCE) {
			x = (rand.nextDouble() - rand.nextDouble()) * 0.01D;
			z = (rand.nextDouble() - rand.nextDouble()) * 0.01D;
		}
		original.call(hurt, attacker, damage, x, z);
	}

	@Inject(method = "knockBack", at = @At("HEAD"))
	private void rememberHeight(Entity attacker, float damage, double x, double z, CallbackInfo ci, @Share("motionY") LocalDoubleRef oldMotionY) {
		oldMotionY.set(motionY);
	}

	@ModifyExpressionValue(method = "knockBack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;getAttributeValue()D"))
	private double weakenKnockback(double resistance, @Share("strength") LocalFloatRef strength) {
		double left = 1 - resistance - ArmorRules.getKnockbackResistance((EntityLivingBase) (Object) this);
		strength.set((float) Math.max(left, 0));
		return left > 0 ? 0 : 1;
	}

	@ModifyConstant(method = "knockBack", constant = @Constant(floatValue = 0.4F))
	private float useStrength(float power, @Share("strength") LocalFloatRef strength) {
		return etfuturum$knockbackPower * strength.get();
	}

	@Inject(method = "knockBack", at = @At("TAIL"))
	private void keepHeight(Entity attacker, float damage, double x, double z, CallbackInfo ci, @Share("motionY") LocalDoubleRef oldMotionY) {
		if (!onGround) {
			motionY = oldMotionY.get();
		}
	}
}
