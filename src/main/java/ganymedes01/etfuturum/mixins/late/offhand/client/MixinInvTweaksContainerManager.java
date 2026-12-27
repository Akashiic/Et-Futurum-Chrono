package ganymedes01.etfuturum.mixins.late.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.offhand.OffhandSlot;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Inventory Tweaks takes the last 36 slots for those of the inventory, so without this everything it moves would be off by one.
 */
@Pseudo
@Mixin(targets = "invtweaks.InvTweaksContainerManager", remap = false)
public class MixinInvTweaksContainerManager {

	@Shadow
	private Container container;

	@ModifyExpressionValue(method = "initSlots", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
	private int skipOffhand(int size) {
		return size > 0 && container.inventorySlots.get(size - 1) instanceof OffhandSlot ? size - 1 : size;
	}
}
