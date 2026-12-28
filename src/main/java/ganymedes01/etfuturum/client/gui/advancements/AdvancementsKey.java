package ganymedes01.etfuturum.client.gui.advancements;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import ganymedes01.etfuturum.client.gui.modern.KeyCategories;
import ganymedes01.etfuturum.client.gui.modern.YieldingKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.achievement.GuiAchievements;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Opens the screen of advancements, and closes it.
 */
public final class AdvancementsKey {

	public static final AdvancementsKey INSTANCE = new AdvancementsKey();

	private final KeyBinding key = new YieldingKey("key.advancements", Keyboard.KEY_L, KeyCategories.MISC);

	private AdvancementsKey() {
	}

	public void register() {
		ClientRegistry.registerKeyBinding(key);
	}

	boolean is(int keyCode) {
		return keyCode != Keyboard.KEY_NONE && keyCode == key.getKeyCode();
	}

	@SubscribeEvent
	public void onKey(InputEvent.KeyInputEvent event) {
		openScreen();
	}

	@SubscribeEvent
	public void onMouse(InputEvent.MouseInputEvent event) {
		openScreen();
	}

	private void openScreen() {
		Minecraft mc = Minecraft.getMinecraft();
		if (key.isPressed() && mc.thePlayer != null && mc.currentScreen == null) {
			mc.displayGuiScreen(new GuiAchievements(null, mc.thePlayer.getStatFileWriter()));
		}
	}
}
