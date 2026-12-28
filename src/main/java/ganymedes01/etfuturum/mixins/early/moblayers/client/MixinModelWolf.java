package ganymedes01.etfuturum.mixins.early.moblayers.client;

import ganymedes01.etfuturum.client.model.WolfBoxes;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelWolf.class)
public abstract class MixinModelWolf extends ModelBase {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void etfuturum$replaceBoxes(CallbackInfo ci) {
		if ((Object) this.getClass() == ModelWolf.class) {
			WolfBoxes.replace((ModelWolf) (Object) this, 0, true);
		}
	}
}
