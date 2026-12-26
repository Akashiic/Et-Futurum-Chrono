package ganymedes01.etfuturum.mixins.early.netherlicious;

import ganymedes01.etfuturum.compat.netherlicious.LegacyEntities;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TileEntity.class)
public class MixinTileEntity {

	@Inject(method = "createAndLoadEntity", at = @At("HEAD"), cancellable = true)
	private static void convertSavedTile(NBTTagCompound nbt, CallbackInfoReturnable<TileEntity> cir) {
		if (!LegacyEntities.convertTile(nbt)) {
			cir.setReturnValue(null);
		}
	}
}
