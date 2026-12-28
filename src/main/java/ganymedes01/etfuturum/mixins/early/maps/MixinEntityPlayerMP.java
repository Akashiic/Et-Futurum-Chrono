package ganymedes01.etfuturum.mixins.early.maps;

import ganymedes01.etfuturum.world.map.ExplorationMaps;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP {

	@Inject(method = "displayGUIChest", at = @At("HEAD"))
	private void locateMaps(IInventory inventory, CallbackInfo ci) {
		ExplorationMaps.locateAll(inventory, (EntityPlayer) (Object) this);
	}
}
