package ganymedes01.etfuturum.mixins.early.attackcooldown;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.combat.AttackCharge;
import ganymedes01.etfuturum.combat.AttackCooldown;
import ganymedes01.etfuturum.combat.AttackSpeeds;
import ganymedes01.etfuturum.core.handlers.MaceEventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An attack that has not recharged is weaker.
 */
@Mixin(EntityPlayer.class)
public class MixinEntityPlayer implements AttackCharge.Holder {

	@Unique
	private final AttackCharge etfu$attackCharge = new AttackCharge();

	@Override
	public AttackCharge etfu$getAttackCharge() {
		return etfu$attackCharge;
	}

	@Unique
	private EntityPlayer etfu$self() {
		return (EntityPlayer) (Object) this;
	}

	/**
	 * The client starts from zero after the attack, see its MixinPlayerControllerMP.
	 */
	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At("HEAD"))
	private void beginAttack(Entity target, CallbackInfo ci) {
		etfu$attackCharge.beginAttack(AttackSpeeds.getDelay(etfu$self()), !etfu$self().worldObj.isRemote);
	}

	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At("RETURN"))
	private void endAttack(Entity target, CallbackInfo ci) {
		if (!etfu$self().worldObj.isRemote) {
			AttackCooldown.afterItemAttack(etfu$self(), etfu$attackCharge);
		}
		etfu$attackCharge.endAttack();
	}

	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item;onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)Z", remap = false))
	private void beginItemAttack(Entity target, CallbackInfo ci) {
		etfu$attackCharge.setItemAttacking(true);
	}

	@Inject(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;canAttackWithItem()Z"))
	private void endItemAttack(Entity target, CallbackInfo ci) {
		etfu$attackCharge.setItemAttacking(false);
	}

	/**
	 * What a mace adds for the fall is always the same.
	 */
	@ModifyExpressionValue(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/attributes/IAttributeInstance;getAttributeValue()D"))
	private double weakenDamage(double damage) {
		AttackCharge charge = AttackCooldown.getCharge(etfu$self());
		if (charge == null) {
			return damage;
		}
		double smash = Math.min(damage, MaceEventHandler.getSmashDamage(etfu$self()));
		return (damage - smash) * AttackCharge.getDamageFactor(charge.getAttackStrength()) + smash;
	}

	@ModifyExpressionValue(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;getEnchantmentModifierLiving(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/EntityLivingBase;)F"))
	private float weakenEnchantments(float damage) {
		AttackCharge charge = AttackCooldown.getCharge(etfu$self());
		return charge == null ? damage : damage * charge.getAttackStrength();
	}

	@ModifyExpressionValue(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;isSprinting()Z"))
	private boolean preventKnockback(boolean sprinting) {
		AttackCharge charge = AttackCooldown.getCharge(etfu$self());
		return sprinting && (charge == null || AttackCharge.isFull(charge.getAttackStrength()));
	}

	/**
	 * In newer versions, an attack while sprinting is never critical.
	 */
	@ModifyExpressionValue(method = "attackTargetEntityWithCurrentItem", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/player/EntityPlayer;fallDistance:F"))
	private float preventCritical(float fallDistance) {
		AttackCharge charge = AttackCooldown.getCharge(etfu$self());
		return charge == null || AttackCharge.isFull(charge.getAttackStrength()) && !etfu$self().isSprinting() ? fallDistance : 0;
	}

	@WrapOperation(method = "attackTargetEntityWithCurrentItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"))
	private boolean playSounds(Entity target, DamageSource source, float damage, Operation<Boolean> original) {
		AttackCharge charge = etfu$self().worldObj.isRemote ? null : AttackCooldown.getCharge(etfu$self());
		return charge == null ? original.call(target, source, damage) : AttackCooldown.hit(etfu$self(), target, charge, () -> original.call(target, source, damage));
	}

	@Inject(method = "dropOneItem", at = @At("RETURN"))
	private void restartOnDrop(boolean all, CallbackInfoReturnable<EntityItem> cir) {
		if (!etfu$self().worldObj.isRemote) {
			etfu$attackCharge.reset();
		}
	}
}
