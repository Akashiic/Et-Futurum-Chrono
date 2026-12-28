package ganymedes01.etfuturum.mixins.early.foodeffects;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAppleGold;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemAppleGold.class)
public class MixinItemAppleGold {

	@Inject(method = "onFoodEaten", at = @At("HEAD"), cancellable = true)
	private void etfuturum$changeEffects(ItemStack stack, World world, EntityPlayer player, CallbackInfo ci) {
		if (stack.getItemDamage() <= 0) {
			return;
		}
		if (!world.isRemote) {
			player.addPotionEffect(new PotionEffect(Potion.regeneration.id, 400, 1));
			player.addPotionEffect(new PotionEffect(Potion.resistance.id, 6000, 0));
			player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 6000, 0));
			player.addPotionEffect(new PotionEffect(Potion.field_76444_x/*absorption*/.id, 2400, 3));
		}
		ci.cancel();
	}
}
