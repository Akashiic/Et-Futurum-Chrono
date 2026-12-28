package ganymedes01.etfuturum.client.gui.modern;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.client.gui.advancements.GuiAdvancements;
import ganymedes01.etfuturum.client.gui.credits.GuiCreditsRoll;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditPlacedSign;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditWoodSign;
import ganymedes01.etfuturum.client.gui.inventory.SignEditor;
import ganymedes01.etfuturum.client.gui.options.GuiLanguages;
import ganymedes01.etfuturum.client.gui.options.GuiPacks;
import ganymedes01.etfuturum.client.gui.options.OptionsScreens;
import ganymedes01.etfuturum.client.gui.stats.GuiStatistics;
import ganymedes01.etfuturum.client.gui.worlds.GuiFlatWorld;
import ganymedes01.etfuturum.client.gui.worlds.GuiWorldOptions;
import ganymedes01.etfuturum.client.gui.worlds.GuiWorlds;
import ganymedes01.etfuturum.compat.ModsList;
import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiChatAccessor;
import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiEditSignAccessor;
import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiScreenButtonsAccessor;
import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiSelectWorldAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiCreateFlatWorld;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.gui.GuiShareToLan;
import net.minecraft.client.gui.GuiSleepMP;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScreenChatOptions;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.gui.achievement.GuiStats;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;

import java.util.Collections;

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
		if (!ModernGuis.areActive()) {
			return;
		}
		if (event.gui instanceof GuiOptions) {
			OptionsScreens.arrangeMenu(event.gui, event.buttonList, Minecraft.getMinecraft().gameSettings);
		} else if (event.gui.getClass() == GuiMainMenu.class) {
			MenuArranger.arrangeTitle(event.gui, event.buttonList);
		} else if (event.gui.getClass() == GuiIngameMenu.class) {
			MenuArranger.arrangePause(event.gui, event.buttonList);
		}
	}

	@SubscribeEvent
	public void onDrawScreen(GuiScreenEvent.DrawScreenEvent.Post event) {
		if (event.gui instanceof GuiMainMenu) {
			IconButton button = IconButton.findHovered(((GuiScreenButtonsAccessor) event.gui).etfuturum$getButtons());
			if (button != null) {
				((GuiScreenButtonsAccessor) event.gui).etfuturum$drawText(Collections.singletonList(button.tooltip), event.mouseX, event.mouseY);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onOpenScreen(GuiOpenEvent event) {
		if (event.gui == null && Minecraft.getMinecraft().currentScreen instanceof GuiSleepMP && ModernGuis.areActive()) {
			//What was being written is not lost when the player wakes up
			String text = ((GuiChatAccessor) Minecraft.getMinecraft().currentScreen).getInputField().getText();
			if (!text.isEmpty()) {
				event.gui = new GuiChat(text);
			}
			return;
		}
		if (event.gui == null || !ModernGuis.areActive()) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		GuiScreen current = mc.currentScreen;
		Class<?> type = event.gui.getClass();
		if (type == GuiAchievements.class && mc.thePlayer != null) {
			event.gui = new GuiAdvancements(current, mc.thePlayer.getStatFileWriter());
		} else if (type == GuiStats.class && mc.thePlayer != null) {
			event.gui = new GuiStatistics(current, mc.thePlayer.getStatFileWriter());
		} else if (type == GuiWinGame.class && mc.thePlayer != null) {
			event.gui = new GuiCreditsRoll();
		} else if (type == GuiSelectWorld.class) {
			event.gui = new GuiWorlds(((GuiSelectWorldAccessor) event.gui).getParent());
		} else if (type == GuiLanguage.class) {
			event.gui = new GuiLanguages(current, mc.getLanguageManager());
		} else if (type == GuiScreenResourcePacks.class) {
			event.gui = new GuiPacks(current, mc.getResourcePackRepository());
		} else if (type == GuiShareToLan.class && mc.getIntegratedServer() != null) {
			event.gui = new GuiWorldOptions(current, mc.getIntegratedServer());
		} else if (type == GuiCreateFlatWorld.class && current instanceof GuiCreateWorld) {
			event.gui = new GuiFlatWorld((GuiCreateWorld) current, ((GuiCreateFlatWorld) event.gui).func_146384_e/*getSettings*/());
		} else if (type == GuiEditSign.class) {
			event.gui = createSignEditor(event.gui, ((GuiEditSignAccessor) event.gui).getTileSign());
		} else if (type == GuiEditWoodSign.class) {
			event.gui = createSignEditor(event.gui, ((GuiEditWoodSign) event.gui).getSign());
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

	private static GuiScreen createSignEditor(GuiScreen screen, TileEntitySign sign) {
		ResourceLocation texture = sign == null ? null : SignEditor.getSignTexture(sign.getBlockType());
		return texture == null ? screen : new GuiEditPlacedSign(sign, texture);
	}

	/**
	 * Angelica only opens its own screen when the one of the game is initialized, which is after this event.
	 */
	private static boolean hasOtherVideoSettings() {
		return ModsList.ANGELICA.isLoaded() || FMLClientHandler.instance().hasOptifine();
	}
}
