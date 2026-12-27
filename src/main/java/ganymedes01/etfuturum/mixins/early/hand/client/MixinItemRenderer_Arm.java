package ganymedes01.etfuturum.mixins.early.hand.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ganymedes01.etfuturum.client.hand.Gloves;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * In its own class because it is also needed when the rest of the hand is like in 1.7.10. It is applied before the others, so that the gloves are where the arm is.
 */
@Mixin(value = ItemRenderer.class, priority = 900)
public class MixinItemRenderer_Arm {

	@WrapOperation(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;renderFirstPersonArm(Lnet/minecraft/entity/player/EntityPlayer;)V"))
	private void drawGloves(RenderPlayer renderPlayer, EntityPlayer player, Operation<Void> original) {
		original.call(renderPlayer, player);
		Gloves.draw(renderPlayer, (EntityClientPlayerMP) player);
	}
}
