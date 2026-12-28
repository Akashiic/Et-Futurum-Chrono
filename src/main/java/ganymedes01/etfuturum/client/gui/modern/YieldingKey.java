package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

/**
 * The game gives each key to only one key binding. This one lets another one with the same key have it.
 */
public class YieldingKey extends KeyBinding {

	private static final String NEI_KEYS = "nei.options.keys.";
	private static final String NEI_WORLD_KEYS = NEI_KEYS + "world.";

	public YieldingKey(String name, int key, String category) {
		super(name, key, category);
	}

	/**
	 * Whether another key binding with the same key goes first. Most keys of NEI only work in screens, so they are not in the way.
	 */
	public boolean yieldsTo(KeyBinding other) {
		String name = other.getKeyDescription();
		return getKeyCode() != Keyboard.KEY_NONE && other.getKeyCode() == getKeyCode() && !(other instanceof YieldingKey)
				&& (!name.startsWith(NEI_KEYS) || name.startsWith(NEI_WORLD_KEYS));
	}

	/**
	 * NEI and Hodgepodge press all the key bindings with the same key.
	 */
	@Override
	public boolean isPressed() {
		if (!super.isPressed()) {
			return false;
		}
		for (KeyBinding other : Minecraft.getMinecraft().gameSettings.keyBindings) {
			if (yieldsTo(other)) {
				return false;
			}
		}
		return true;
	}
}
