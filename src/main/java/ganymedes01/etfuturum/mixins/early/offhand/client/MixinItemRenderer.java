package ganymedes01.etfuturum.mixins.early.offhand.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import ganymedes01.etfuturum.client.offhand.OffhandRenderer;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public class MixinItemRenderer {

	@Shadow
	private Minecraft mc;

	/**
	 * This is the method that mods which draw the hand on their own use too.
	 */
	@WrapMethod(method = "renderItemInFirstPerson")
	private void renderBothHands(float partialTicks, Operation<Void> original) {
		OffhandRenderer.renderInFirstPerson(etfuturum$self(), partialTicks, () -> original.call(partialTicks));
	}

	/**
	 * After the light has been set up and the arm follows the camera.
	 */
	@Inject(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V", ordinal = 3, shift = At.Shift.AFTER, remap = false))
	private void mirrorOffhand(float partialTicks, CallbackInfo ci) {
		if (OffhandRenderer.isOffhand(etfuturum$self())) {
			OffhandRenderer.mirror();
		}
	}

	@ModifyExpressionValue(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getItemInUseCount()I"))
	private int getUseCountOfHand(int count) {
		return count > 0 && Offhand.isUsing(mc.thePlayer) != OffhandRenderer.isOffhand(etfuturum$self()) ? 0 : count;
	}

	@ModifyExpressionValue(method = "renderItemInFirstPerson", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getSwingProgress(F)F"))
	private float getSwingOfHand(float progress) {
		return Offhand.getState(mc.thePlayer).isSwinging() != OffhandRenderer.isOffhand(etfuturum$self()) ? 0 : progress;
	}

	@Unique
	private ItemRenderer etfuturum$self() {
		return (ItemRenderer) (Object) this;
	}
}
