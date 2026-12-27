package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiScreen.class)
public class MixinGuiScreen {

	@Shadow
	public Minecraft mc;
	@Shadow
	public int width;
	@Shadow
	public int height;

	@Inject(method = "drawWorldBackground", at = @At("HEAD"), cancellable = true)
	private void drawMenuInWorld(int tint, CallbackInfo ci) {
		if (mc.theWorld != null && ModernGuis.isMenu((GuiScreen) (Object) this)) {
			MenuBackground.draw(width, height);
			ci.cancel();
		}
	}

	@Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
	private void drawMenu(int tint, CallbackInfo ci) {
		if (ModernGuis.isMenu((GuiScreen) (Object) this)) {
			MenuBackground.draw(width, height);
			ci.cancel();
		}
	}
}
