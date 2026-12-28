package ganymedes01.etfuturum.mixins.early.combat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.enchantment.EnchantmentThorns;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * A bit more damage, and armor only wears off when it has hurt someone.
 */
@Mixin(EnchantmentThorns.class)
public class MixinEnchantmentThorns {

	/** From here on the damage depends on the level, which only commands can give. */
	@Unique
	private static final int etfuturum$NORMAL_LEVEL = 10;

	@ModifyArg(method = "func_151367_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z"), index = 1)
	private float changeDamage(float damage, @Local(argsOnly = true) EntityLivingBase victim, @Local(argsOnly = true) int level) {
		return level > etfuturum$NORMAL_LEVEL ? damage : 1 + victim.getRNG().nextFloat() * 4;
	}

	@WrapOperation(method = "func_151367_b", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;damageItem(ILnet/minecraft/entity/EntityLivingBase;)V"))
	private void changeWear(ItemStack armor, int amount, EntityLivingBase victim, Operation<Void> original) {
		//One point is for armor that did nothing
		if (amount > 1) {
			original.call(armor, 2, victim);
		}
	}
}
