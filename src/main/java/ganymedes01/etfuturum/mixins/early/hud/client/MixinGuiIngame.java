package ganymedes01.etfuturum.mixins.early.hud.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.hud.HeartBlinking;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public class MixinGuiIngame {

	@Inject(method = "updateTick", at = @At("HEAD"))
	private void etfuturum$tickHearts(CallbackInfo ci) {
		HeartBlinking.tick();
	}

	/**
	 * An item that changes in the hand doesn't show its name again, unless the name is what changed.
	 */
	@WrapOperation(method = "updateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;areItemStackTagsEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"), require = 0)
	private boolean etfuturum$compareNames(ItemStack held, ItemStack last, Operation<Boolean> original) {
		return original.call(held, last) || held != null && last != null && held.getDisplayName().equals(last.getDisplayName());
	}
}
