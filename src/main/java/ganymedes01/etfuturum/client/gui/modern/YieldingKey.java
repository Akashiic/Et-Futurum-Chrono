package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.settings.KeyBinding;

/**
 * The game gives each key to only one key binding. This one lets another one with the same key have it.
 */
public class YieldingKey extends KeyBinding {

	public YieldingKey(String name, int key, String category) {
		super(name, key, category);
	}
}
