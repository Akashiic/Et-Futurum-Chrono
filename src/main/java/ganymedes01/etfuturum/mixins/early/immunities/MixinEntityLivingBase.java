package ganymedes01.etfuturum.mixins.early.immunities;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.blocks.BaseSpeleothem;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.entities.FallRules;
import ganymedes01.etfuturum.entities.ModernMobs;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase extends Entity {

	@Unique
	private static final int etfuturum$WITHER_SKELETON = 1;

	public MixinEntityLivingBase(World world) {
		super(world);
	}

	@Shadow
	public abstract EnumCreatureAttribute getCreatureAttribute();

	/**
	 * Zombie and skeleton horses are undead too.
	 */
	@ModifyReturnValue(method = "getCreatureAttribute", at = @At("RETURN"))
	private EnumCreatureAttribute addHorses(EnumCreatureAttribute attribute) {
		return (Entity) this instanceof EntityHorse horse && horse.func_110256_cu/*isUndead*/() && ModernMobs.isKnown(this) ? EnumCreatureAttribute.UNDEAD : attribute;
	}

	@ModifyExpressionValue(method = "onEntityUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;canBreatheUnderwater()Z"))
	private boolean letUndeadBreathe(boolean canBreathe) {
		return canBreathe || getCreatureAttribute() == EnumCreatureAttribute.UNDEAD && ModernMobs.isKnown(this);
	}

	/**
	 * Fire hurt them if it came from an attack, such as a fireball, and some of those that don't get hurt by falls were hurt by stalagmites.
	 */
	@Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
	private void resistDamage(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
		if ((source.isFireDamage() && isImmuneToFire() || (source == DamageSource.fall || source == BaseSpeleothem.STALAGMITE_DAMAGE) && FallRules.isImmune(this)) && ModernMobs.isKnown(this)) {
			cir.setReturnValue(false);
		}
	}

	@ModifyReturnValue(method = "isPotionApplicable", at = @At("RETURN"))
	private boolean resistEffects(boolean isApplicable, PotionEffect effect) {
		if (!isApplicable || !ModernMobs.isKnown(this)) {
			return isApplicable;
		}
		Entity self = this;
		if (effect.getPotionID() == Potion.wither.id) {
			return !(self instanceof EntityWither) && !(self instanceof EntitySkeleton skeleton && skeleton.getSkeletonType() == etfuturum$WITHER_SKELETON);
		}
		if (ModPotions.infested != null && effect.getPotionID() == ModPotions.infested.id) {
			return !(self instanceof EntitySilverfish);
		}
		if (ModPotions.oozing != null && effect.getPotionID() == ModPotions.oozing.id) {
			return self.getClass() != EntitySlime.class;
		}
		if (ModPotions.freezing != null && effect.getPotionID() == ModPotions.freezing.id) {
			return !BlockPowderSnow.isImmune((EntityLivingBase) self);
		}
		return effect.getPotionID() != Potion.poison.id || !(self instanceof EntityAbstractNautilus);
	}
}
