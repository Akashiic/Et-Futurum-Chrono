package ganymedes01.etfuturum.mixins.late.hand.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.hand.Gloves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The Aether draws the hand with its own copy of the ItemRenderer, only to put gloves on it. That copy knows nothing of what this mod and others
 * change about the hand, so the one of the game stays, and the copy is only used for the gloves.
 */
@Pseudo
@Mixin(targets = "com.gildedgames.the_aether.client.renders.AetherEntityRenderer", remap = false)
public class MixinAetherEntityRenderer {

	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lcpw/mods/fml/common/ObfuscationReflectionHelper;setPrivateValue(Ljava/lang/Class;Ljava/lang/Object;Ljava/lang/Object;I)V"))
	private void keepItemRenderer(Class<?> owner, Object entityRenderer, Object itemRenderer, int field, Operation<Void> original) {
		Gloves.setDrawer(itemRenderer);
	}
}
