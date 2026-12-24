package ganymedes01.etfuturum.mixins.early.spear.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.items.ItemSpear;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityPlayerSP.class)
public class MixinEntityPlayerSP {

	/**
	 * Who holds a spear forward can run at full speed.
	 */
	@ModifyExpressionValue(method = {"onLivingUpdate", "localOnLivingUpdate"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityPlayerSP;isUsingItem()Z"))
	private boolean runWithSpear(boolean isUsingItem) {
		return isUsingItem && !ItemSpear.isSpear(((EntityPlayerSP) (Object) this).getItemInUse());
	}
}
