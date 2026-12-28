package ganymedes01.etfuturum.mixins.early.modernoptions.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.ScreenDistortion;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.potion.Potion;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Other mods replace whole parts, so nothing here is required.
 */
@Mixin(value = GuiIngameForge.class, remap = false)
public class MixinGuiIngameForge {

	@ModifyExpressionValue(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isFancyGraphicsEnabled()Z", remap = true), require = 0, remap = true)
	private boolean hasVignette(boolean isFancy) {
		return ModernOption.VIGNETTE.isOn();
	}

	/**
	 * The portal is drawn with nausea too.
	 */
	@WrapOperation(method = "renderGameOverlay", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isPotionActive(Lnet/minecraft/potion/Potion;)Z", ordinal = 0, remap = true), require = 0, remap = true)
	private boolean ignoreNausea(EntityClientPlayerMP player, Potion potion, Operation<Boolean> original) {
		return potion != Potion.confusion && original.call(player, potion);
	}

	@Inject(method = "renderPortal", at = @At("HEAD"), require = 0)
	private void drawNausea(int width, int height, float partialTicks, CallbackInfo ci) {
		ScreenDistortion.drawNausea(width, height, partialTicks);
	}

	@ModifyExpressionValue(method = "renderPortal", at = {@At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;timeInPortal:F", remap = true), @At(value = "FIELD", target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;prevTimeInPortal:F", remap = true)}, require = 0)
	private float getPortalStrength(float strength, @Local(argsOnly = true) float partialTicks) {
		return ScreenDistortion.getPortal(partialTicks);
	}

	@WrapOperation(method = "renderToolHightlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I", remap = true), require = 0)
	private int drawNameBackground(FontRenderer font, String text, int x, int y, int color, Operation<Integer> original) {
		TextBackground.draw(font, text, x, y, color >>> 24);
		return original.call(font, text, x, y, color);
	}
}
