package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.loading.LoadingScreenRenderManager;
import ganymedes01.etfuturum.client.loading.LoadingScreenStateTracker;
import ganymedes01.etfuturum.client.loading.ModernLoadingScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

public class GuiLoadingBridge extends GuiScreen {

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (ModernGuis.areActive()) {
            ModernLoadingScreen.drawWork(width, height, Minecraft.getMinecraft().getFramebuffer(), "", "", -1);
            return;
        }
        LoadingScreenRenderManager.getRenderer().render(Minecraft.getMinecraft(), width, height, LoadingScreenStateTracker.snapshot());
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
