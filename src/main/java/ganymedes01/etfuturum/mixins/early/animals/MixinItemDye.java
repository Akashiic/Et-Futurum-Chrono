package ganymedes01.etfuturum.mixins.early.animals;

import ganymedes01.etfuturum.entities.MobDyes;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemDye.class)
public class MixinItemDye {

	@Inject(method = "itemInteractionForEntity", at = @At("HEAD"), cancellable = true)
	private void refuse(ItemStack stack, EntityPlayer player, EntityLivingBase target, CallbackInfoReturnable<Boolean> cir) {
		if (MobDyes.isIngredient(stack) && ModernMobs.isKnown(target)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "itemInteractionForEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/passive/EntitySheep;setFleeceColor(I)V"))
	private void playSound(ItemStack stack, EntityPlayer player, EntityLivingBase target, CallbackInfoReturnable<Boolean> cir) {
		if (!target.worldObj.isRemote && ModernMobs.isKnown(target)) {
			MobDyes.playSound(target);
		}
	}
}
