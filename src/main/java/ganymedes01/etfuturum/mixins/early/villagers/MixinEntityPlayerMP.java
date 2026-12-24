package ganymedes01.etfuturum.mixins.early.villagers;

import ganymedes01.etfuturum.entities.EntityWanderingTrader;
import ganymedes01.etfuturum.entities.villager.ContainerModernMerchant;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayerMP.class)
public class MixinEntityPlayerMP {

	@Inject(method = "displayGUIMerchant", at = @At("HEAD"), cancellable = true)
	private void openModernScreen(IMerchant merchant, String title, CallbackInfo ci) {
		//Merchants of other mods may expect the screen of this version
		if (merchant.getClass() == EntityVillager.class || merchant instanceof EntityWanderingTrader) {
			ContainerModernMerchant.open((EntityPlayerMP) (Object) this, merchant, title);
			ci.cancel();
		}
	}
}
