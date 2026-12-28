package ganymedes01.etfuturum.mixins.early.worldthumbnail.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import ganymedes01.etfuturum.client.GuiLoadingBridge;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.loading.LoadingScreenHooks;
import ganymedes01.etfuturum.client.loading.ModernLoadingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.world.WorldSettings;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MixinMinecraft_LoadingBridge {

    @Inject(method = "launchIntegratedServer", at = @At("HEAD"))
    private void etfu$resetLoadingState(String folderName, String worldName, WorldSettings settings, CallbackInfo ci) {
        LoadingScreenHooks.resetForNewLaunch();
        ModernLoadingScreen.startOpeningWorld();
    }

    @Inject(method = "launchIntegratedServer", at = @At("RETURN"))
    private void etfu$stopOpeningWorld(String folderName, String worldName, WorldSettings settings, CallbackInfo ci) {
        ModernLoadingScreen.stopOpeningWorld();
    }

    /** The bar and the panorama of the loading screen move more smoothly with it. */
    @ModifyExpressionValue(method = "launchIntegratedServer", at = @At(value = "CONSTANT", args = "longValue=200"))
    private long etfu$updateLoadingScreenFaster(long delay) {
        return ModernGuis.areActive() ? 50L : delay;
    }

    @Redirect(method = "launchIntegratedServer",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V",
                    ordinal = 1))
    private void etfu$bridgeLoadingScreen(Minecraft mc, GuiScreen screen) {
        LoadingScreenHooks.beginIntegratedLaunch();
        Framebuffer fb = mc.getFramebuffer();
        if (fb != null) {
            fb.setFramebufferColor(0, 0, 0, 1);
        }
        mc.displayGuiScreen(new GuiLoadingBridge());

        if (mc.currentScreen != null && fb != null) {
            ScaledResolution sr = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
            fb.framebufferClear();
            fb.bindFramebuffer(true);
            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glLoadIdentity();
            GL11.glOrtho(0, sr.getScaledWidth_double(), sr.getScaledHeight_double(), 0, 1000, 3000);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0, 0, -2000);
            mc.currentScreen.drawScreen(0, 0, 0);
            fb.unbindFramebuffer();
            fb.framebufferRender(mc.displayWidth, mc.displayHeight);
            Display.update();
        }
    }
}
