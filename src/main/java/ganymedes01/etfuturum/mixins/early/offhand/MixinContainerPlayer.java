package ganymedes01.etfuturum.mixins.early.offhand;

import ganymedes01.etfuturum.offhand.OffhandSlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerPlayer.class)
public abstract class MixinContainerPlayer extends Container {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void addOffhand(InventoryPlayer inventory, boolean isLocalWorld, EntityPlayer player, CallbackInfo ci) {
		addSlotToContainer(new OffhandSlot(inventory, player));
	}

	@Inject(method = "transferStackInSlot", at = @At("HEAD"), cancellable = true)
	private void moveToOffhand(EntityPlayer player, int index, CallbackInfoReturnable<ItemStack> cir) {
		if (OffhandSlot.takeFrom(this, player, index)) {
			cir.setReturnValue(null);
		}
	}
}
