package ganymedes01.etfuturum.mixins.early.modernpotions;

import ganymedes01.etfuturum.potion.PotionNames;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = ItemPotion.class, priority = 900)
public abstract class MixinItemPotion_Name extends Item {

	@Shadow
	public abstract List<PotionEffect> getEffects(ItemStack stack);

	@Shadow
	public static boolean isSplash(int damage) {
		throw new AssertionError();
	}

	@Inject(method = "getItemStackDisplayName", at = @At("HEAD"), cancellable = true)
	private void etfuturum$useModernName(ItemStack stack, CallbackInfoReturnable<String> cir) {
		if ((Item) this == Items.potionitem) {
			String name = PotionNames.getName(stack, isSplash(stack.getItemDamage()) ? "splash_potion" : "potion", getEffects(stack));
			if (name != null) {
				cir.setReturnValue(name);
			}
		}
	}
}
