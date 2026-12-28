package ganymedes01.etfuturum.mixins.early.foodeffects;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFishFood.class)
public class MixinItemFishFood {

	@Inject(method = "onFoodEaten", at = @At("HEAD"), cancellable = true)
	private void etfuturum$changeEffects(ItemStack stack, World world, EntityPlayer player, CallbackInfo ci) {
		if (ItemFishFood.FishType.func_150978_a/*byItemStack*/(stack) != ItemFishFood.FishType.PUFFERFISH) {
			return;
		}
		if (!world.isRemote) {
			player.addPotionEffect(new PotionEffect(Potion.poison.id, 1200, 1));
			player.addPotionEffect(new PotionEffect(Potion.hunger.id, 300, 2));
			player.addPotionEffect(new PotionEffect(Potion.confusion.id, 300, 0));
		}
		ci.cancel();
	}
}
