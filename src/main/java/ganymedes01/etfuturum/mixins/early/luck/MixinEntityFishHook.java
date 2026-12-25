package ganymedes01.etfuturum.mixins.early.luck;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityFishHook.class)
public class MixinEntityFishHook {

	@Shadow
	public EntityPlayer field_146042_b;

	@ModifyExpressionValue(method = "func_146033_f", at = @At(value = "INVOKE", target = "Lnet/minecraft/enchantment/EnchantmentHelper;func_151386_g(Lnet/minecraft/entity/EntityLivingBase;)I"))
	private int addLuck(int luck) {
		return luck + ModPotions.getLuck(field_146042_b);
	}
}
