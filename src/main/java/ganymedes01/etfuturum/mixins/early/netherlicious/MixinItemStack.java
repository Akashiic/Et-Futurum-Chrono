package ganymedes01.etfuturum.mixins.early.netherlicious;

import cpw.mods.fml.common.FMLCommonHandler;
import ganymedes01.etfuturum.compat.netherlicious.ILegacyItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every saved item goes through one of these, wherever it was. The constructor is for mods that save the ID and the damage in their own way.
 */
@Mixin(ItemStack.class)
public class MixinItemStack {

	@Shadow
	private Item field_151002_e;

	@Inject(method = "readFromNBT", at = @At("RETURN"))
	private void convertSavedItem(NBTTagCompound nbt, CallbackInfo ci) {
		if (field_151002_e instanceof ILegacyItem legacy) {
			legacy.convert((ItemStack) (Object) this);
		}
	}

	/**
	 * The client only makes them to list them, for example in recipe viewers.
	 */
	@Inject(method = "<init>(Lnet/minecraft/item/Item;II)V", at = @At("RETURN"))
	private void convertNewItem(Item item, int size, int damage, CallbackInfo ci) {
		if (field_151002_e instanceof ILegacyItem legacy && FMLCommonHandler.instance().getEffectiveSide().isServer()) {
			legacy.convert((ItemStack) (Object) this);
		}
	}
}
