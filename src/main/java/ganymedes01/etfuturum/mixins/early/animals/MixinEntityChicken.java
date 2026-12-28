package ganymedes01.etfuturum.mixins.early.animals;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityChicken.class)
public class MixinEntityChicken {

	/**
	 * It was food only because it is a seed in the code.
	 */
	@ModifyReturnValue(method = "isBreedingItem", at = @At("RETURN"))
	private boolean refuseNetherWart(boolean isFood, ItemStack stack) {
		return isFood && stack.getItem() != Items.nether_wart;
	}
}
