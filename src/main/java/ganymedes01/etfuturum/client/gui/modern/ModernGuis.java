package ganymedes01.etfuturum.client.gui.modern;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.ModernBlockTexturesResourcePack;
import ganymedes01.etfuturum.client.gui.advancements.GuiAdvancements;
import ganymedes01.etfuturum.client.gui.credits.GuiCredits;
import ganymedes01.etfuturum.client.gui.options.GuiOptionsList;
import makamys.mclib.ext.assetdirector.ADConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

/**
 * Whether the screens can look like in newer versions. Their textures are missing while the jar they come from is not downloaded, and then
 * the screens stay as they are in 1.7.10.
 */
public final class ModernGuis implements IResourceManagerReloadListener {

	public static final ModernGuis INSTANCE = new ModernGuis();

	public static final ResourceLocation INVENTORY = new ResourceLocation("textures/gui/modern/inventory.png");
	public static final ResourceLocation CREATIVE_INVENTORY = new ResourceLocation("textures/gui/modern/creative_inventory.png");

	/** When the window of a new achievement was last on the screen. */
	public static long achievementTime;

	private static boolean hasSprites;
	private static boolean hasPanorama;

	private ModernGuis() {
	}

	public static void addFiles(ADConfig config) {
		ModernBlockTexturesResourcePack.addPanorama(config);
	}

	/**
	 * It is also false until the first time the resources are loaded, and when the option is off.
	 */
	public static boolean areActive() {
		return hasSprites;
	}

	static boolean hasPanorama() {
		return hasPanorama;
	}

	/**
	 * Whether the screen has the background of the menus while a world is open. The screens of blocks, items and other mods only darken it.
	 */
	public static boolean isMenu(GuiScreen screen) {
		if (!areActive() || screen == null) {
			return false;
		}
		if (Minecraft.getMinecraft().theWorld == null) {
			return true;
		}
		if (screen instanceof GuiContainer || screen instanceof GuiEditSign || screen instanceof GuiScreenBook || screen instanceof GuiChat) {
			return false;
		}
		String name = screen.getClass().getName();
		return screen instanceof GuiOptionsList || screen instanceof GuiAdvancements || screen instanceof GuiCredits || name.startsWith("net.minecraft.") || name.startsWith("cpw.mods.fml.") || name.startsWith("net.minecraftforge.");
	}

	@Override
	public void onResourceManagerReload(IResourceManager resourceManager) {
		hasSprites = exists(resourceManager, GuiSprites.get("widget/button")) && exists(resourceManager, MenuBackground.MENU);
		hasPanorama = true;
		for (ResourceLocation side : MenuBackground.PANORAMA) {
			hasPanorama &= exists(resourceManager, side);
		}
	}

	private static boolean exists(IResourceManager resourceManager, ResourceLocation texture) {
		try {
			resourceManager.getResource(texture).getInputStream().close();
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			MenuBackground.startFrame(Minecraft.getMinecraft(), event.renderTickTime);
		}
	}
}
