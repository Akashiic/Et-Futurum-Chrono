package ganymedes01.etfuturum.mixins.early.offhand;

import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * What was in the off hand is not lost if that has been turned off.
 */
@Mixin(InventoryPlayer.class)
public abstract class MixinInventoryPlayer_Disabled {

	@Shadow
	public ItemStack[] mainInventory;

	@Shadow
	public abstract int getFirstEmptyStack();

	@Inject(method = "readFromNBT", at = @At("RETURN"))
	private void moveFromOffhand(NBTTagList list, CallbackInfo ci) {
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound nbt = list.getCompoundTagAt(i);
			int slot = getFirstEmptyStack();
			if ((nbt.getByte("Slot") & 255) == Offhand.NBT_SLOT && slot >= 0) {
				mainInventory[slot] = ItemStack.loadItemStackFromNBT(nbt);
			}
		}
	}
}
