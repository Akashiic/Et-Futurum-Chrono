package ganymedes01.etfuturum.mixins.early.offhand;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.offhand.OffhandServer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.management.ItemInWorldManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemInWorldManager.class)
public class MixinItemInWorldManager {

	@ModifyReturnValue(method = "activateBlockOrUseItem", at = @At("RETURN"))
	private boolean rememberUse(boolean acted, EntityPlayer player) {
		if (acted) {
			OffhandServer.onHandActed(player);
		}
		return acted;
	}
}
