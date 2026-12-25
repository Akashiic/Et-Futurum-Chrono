package ganymedes01.etfuturum.mixins.early.attackcooldown.client;

import ganymedes01.etfuturum.client.combat.AttackIndicator;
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
	private float equippedProgress;
	@Shadow
	private float prevEquippedProgress;

	/**
	 * Not for spears, which have their own movement, and not for the renderers of other hands that mods add.
	 */
	@Inject(method = "updateEquippedItem", at = @At("RETURN"))
	private void raiseWhileRecharging(CallbackInfo ci) {
		boolean changesItem = equippedProgress <= 0 || equippedProgress < prevEquippedProgress;
		if (!changesItem && !ItemSpear.isSpear(itemToRender) && mc.entityRenderer != null && mc.entityRenderer.itemRenderer == (Object) this) {
			equippedProgress = AttackIndicator.getHandHeight(prevEquippedProgress);
		}
	}
}
