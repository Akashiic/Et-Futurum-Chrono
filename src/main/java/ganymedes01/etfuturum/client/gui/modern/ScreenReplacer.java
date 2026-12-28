package ganymedes01.etfuturum.client.gui.modern;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.client.gui.advancements.GuiAdvancements;
import ganymedes01.etfuturum.client.gui.options.OptionsScreens;
import ganymedes01.etfuturum.compat.ModsList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScreenChatOptions;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

/**
 * Opens other screens instead of the ones of 1.7.10 that work in another way. The screens that other mods changed for their own stay.
 */
public class ScreenReplacer {

	/**
	 * After the other mods have added their buttons, so that they are moved too.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	@SuppressWarnings("unchecked")
	public void onInitScreen(GuiScreenEvent.InitGuiEvent.Post event) {
		if (event.gui instanceof GuiOptions && ModernGuis.areActive()) {
			OptionsScreens.arrangeMenu(event.gui, event.buttonList, Minecraft.getMinecraft().gameSettings);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onOpenScreen(GuiOpenEvent event) {
		if (event.gui == null || !ModernGuis.areActive()) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen current = mc.currentScreen;
		Class<?> type = event.gui.getClass();
		if (type == GuiAchievements.class && mc.thePlayer != null) {
			event.gui = new GuiAdvancements(current, mc.thePlayer.getStatFileWriter());
		} else if (current instanceof GuiOptions) {
			if (type == GuiControls.class) {
				event.gui = OptionsScreens.createControls(current, mc.gameSettings);
			} else if (type == ScreenChatOptions.class) {
				event.gui = OptionsScreens.createChat(current);
			} else if (type == GuiVideoSettings.class && !hasOtherVideoSettings()) {
				event.gui = OptionsScreens.createVideo(current);
			}
		}
	}

	/**
	 * Angelica only opens its own screen when the one of the game is initialized, which is after this event.
	 */
	private static boolean hasOtherVideoSettings() {
		return ModsList.ANGELICA.isLoaded() || FMLClientHandler.instance().hasOptifine();
	}
}
