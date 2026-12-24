package ganymedes01.etfuturum.mixins.early.spear.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

	@Shadow
	private Minecraft mc;
	@Shadow
	private ItemStack itemToRender;
	@Shadow
	private int equippedItemSlot;

	/**
	 * Its renderer has its own movement.
	 */
	@ModifyExpressionValue(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getSwingProgress(F)F"))
	private float dontSwingSpear(float progress) {
		return ItemSpear.isSpear(itemToRender) ? 0 : progress;
	}

	/**
	 * It would be put away and taken out again whenever it is damaged.
	 */
	@Inject(method = "updateEquippedItem", at = @At("HEAD"))
	private void keepDamagedSpear(CallbackInfo ci) {
		ItemStack held = mc.thePlayer.inventory.getCurrentItem();
		if (equippedItemSlot == mc.thePlayer.inventory.currentItem && ItemSpear.isSpear(itemToRender) && held != null && held.getItem() == itemToRender.getItem()) {
			itemToRender = held;
		}
	}
}
