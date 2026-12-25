package ganymedes01.etfuturum.mixins.early.itemuse.client;

import ganymedes01.etfuturum.items.IChangesWhileUsed;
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
	 * It would be put away and taken out again whenever it changes.
	 */
	@Inject(method = "updateEquippedItem", at = @At("HEAD"))
	private void keepChangedStack(CallbackInfo ci) {
		ItemStack held = mc.thePlayer.inventory.getCurrentItem();
		if (equippedItemSlot == mc.thePlayer.inventory.currentItem && itemToRender != null && itemToRender.getItem() instanceof IChangesWhileUsed
				&& held != null && held.getItem() == itemToRender.getItem()) {
			itemToRender = held;
		}
	}
}
