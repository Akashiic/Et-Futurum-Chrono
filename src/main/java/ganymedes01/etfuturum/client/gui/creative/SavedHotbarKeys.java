package ganymedes01.etfuturum.client.gui.creative;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import ganymedes01.etfuturum.client.gui.modern.KeyCategories;
import ganymedes01.etfuturum.client.gui.modern.YieldingKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * Held together with the key of a hotbar slot, they save the hotbar or bring back a saved one.
 */
public final class SavedHotbarKeys {

	public static final SavedHotbarKeys INSTANCE = new SavedHotbarKeys();

	/** They ask the keyboard, so that another key binding with the same key still works. */
	private final KeyBinding save = new YieldingKey("key.etfuturum.saveHotbar", Keyboard.KEY_C, KeyCategories.CREATIVE);
	private final KeyBinding load = new YieldingKey("key.etfuturum.loadHotbar", Keyboard.KEY_X, KeyCategories.CREATIVE);

	private SavedHotbarKeys() {
	}

	public void register() {
		ClientRegistry.registerKeyBinding(save);
		ClientRegistry.registerKeyBinding(load);
	}

	String getSaveName() {
		return GameSettings.getKeyDisplayString(save.getKeyCode());
	}

	String getLoadName() {
		return GameSettings.getKeyDisplayString(load.getKeyCode());
	}

	private static boolean isDown(KeyBinding key) {
		return key.getKeyCode() != Keyboard.KEY_NONE && GameSettings.isKeyDown(key);
	}

	/**
	 * The game looks at the keys of the hotbar right after these events, so it doesn't select the slot anymore.
	 */
	@SubscribeEvent
	public void onKey(InputEvent.KeyInputEvent event) {
		useHotbarKeys();
	}

	@SubscribeEvent
	public void onMouse(InputEvent.MouseInputEvent event) {
		useHotbarKeys();
	}

	private void useHotbarKeys() {
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null || mc.currentScreen != null || !mc.playerController.isInCreativeMode()) {
			return;
		}
		boolean isLoading = isDown(load);
		if (!isLoading && !isDown(save)) {
			return;
		}
		KeyBinding[] hotbarKeys = mc.gameSettings.keyBindsHotbar;
		for (int index = 0; index < hotbarKeys.length; index++) {
			if (!hotbarKeys[index].isPressed()) {
				continue;
			}
			if (isLoading) {
				SavedHotbars.INSTANCE.restore(mc, index);
			} else {
				SavedHotbars.INSTANCE.save(mc, index);
			}
		}
	}
}
