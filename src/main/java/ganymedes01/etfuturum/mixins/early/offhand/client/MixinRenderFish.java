package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.skins.ClientSkinOptions;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.renderer.entity.RenderFish;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderFish.class, priority = 1100) // After Angelica, which replaces this method for random mob textures
public class MixinRenderFish {

	/**
	 * The line comes out of the other hand, in the first person view and in the others.
	 */
	@ModifyExpressionValue(method = "doRender(Lnet/minecraft/entity/projectile/EntityFishHook;DDDFF)V", at = {@At(value = "CONSTANT", args = "doubleValue=-0.5D"), @At(value = "CONSTANT", args = "doubleValue=0.35D")})
	private double changeSide(double offset, EntityFishHook hook) {
		return hook.field_146042_b != null && ClientSkinOptions.isLeftHanded(hook.field_146042_b) != Offhand.isOnlyInOffhand(hook.field_146042_b, Items.fishing_rod) ? -offset : offset;
	}
}
