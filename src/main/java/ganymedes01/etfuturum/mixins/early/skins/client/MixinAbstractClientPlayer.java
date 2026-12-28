package ganymedes01.etfuturum.mixins.early.skins.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ganymedes01.etfuturum.client.skins.DefaultSkins;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public class MixinAbstractClientPlayer {

	@ModifyReturnValue(method = "getLocationSkin()Lnet/minecraft/util/ResourceLocation;", at = @At("RETURN"))
	private ResourceLocation getDefaultSkin(ResourceLocation skin) {
		return skin == AbstractClientPlayer.locationStevePng ? DefaultSkins.getClassic(((AbstractClientPlayer) (Object) this).getUniqueID()) : skin;
	}
}
