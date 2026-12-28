package ganymedes01.etfuturum.client.options;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;

/**
 * Keys that stay pressed until they are pressed again.
 */
public final class ToggleKeys {

	private static boolean wasSneaking;
	private static boolean wasSprinting;

	private ToggleKeys() {
	}

	private static ModernOption getOption(KeyBinding key) {
		GameSettings settings = Minecraft.getMinecraft().gameSettings;
		if (settings == null) {
			return null;
		}
		return key == settings.keyBindSneak ? ModernOption.TOGGLE_SNEAK
				: key == settings.keyBindSprint ? ModernOption.TOGGLE_SPRINT
				: key == settings.keyBindAttack ? ModernOption.TOGGLE_ATTACK
				: key == settings.keyBindUseItem ? ModernOption.TOGGLE_USE
				: null;
	}

	private static boolean isToggled(KeyBinding key) {
		ModernOption option = getOption(key);
		return option != null && option.isOn();
	}

	/**
	 * @param pressed If it is held
	 * @return If it has to work as if it was
	 */
	public static boolean getState(KeyBinding key, boolean pressed) {
		if (!isToggled(key)) {
			return pressed;
		}
		return pressed != key.getIsKeyPressed();
	}

	/**
	 * Opening a screen releases all keys, but sneaking and sprinting go on after it.
	 */
	public static void rememberKeys() {
		GameSettings settings = Minecraft.getMinecraft().gameSettings;
		if (settings != null) {
			wasSneaking |= shouldReturn(settings.keyBindSneak);
			wasSprinting |= shouldReturn(settings.keyBindSprint);
		}
	}

	private static boolean shouldReturn(KeyBinding key) {
		return isToggled(key) && key.getIsKeyPressed() && key.getKeyCode() > 0;
	}

	public static void restoreKeys() {
		GameSettings settings = Minecraft.getMinecraft().gameSettings;
		if (wasSneaking && isToggled(settings.keyBindSneak) && !settings.keyBindSneak.getIsKeyPressed()) {
			KeyBinding.setKeyBindState(settings.keyBindSneak.getKeyCode(), true);
		}
		if (wasSprinting && isToggled(settings.keyBindSprint) && !settings.keyBindSprint.getIsKeyPressed()) {
			KeyBinding.setKeyBindState(settings.keyBindSprint.getKeyCode(), true);
		}
		wasSneaking = false;
		wasSprinting = false;
	}

	/**
	 * After a death everything starts again.
	 */
	public static void reset() {
		GameSettings settings = Minecraft.getMinecraft().gameSettings;
		for (KeyBinding key : new KeyBinding[]{settings.keyBindSneak, settings.keyBindSprint, settings.keyBindAttack, settings.keyBindUseItem}) {
			if (isToggled(key) && key.getIsKeyPressed()) {
				KeyBinding.setKeyBindState(key.getKeyCode(), true);
			}
		}
		wasSneaking = false;
		wasSprinting = false;
	}
}
