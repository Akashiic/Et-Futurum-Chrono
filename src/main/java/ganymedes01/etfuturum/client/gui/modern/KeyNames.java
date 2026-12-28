package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Keyboard;

import java.util.HashMap;
import java.util.Map;

/**
 * The names that newer versions show for the keys and the buttons of the mouse.
 */
public final class KeyNames {

	private static final String KEYBOARD = "key.keyboard.";
	private static final String MOUSE = "key.mouse.";
	private static final Map<Integer, String> NAMES = new HashMap<>();
	private static final Map<Integer, String> SYMBOLS = new HashMap<>();

	static {
		NAMES.put(Keyboard.KEY_NONE, KEYBOARD + "unknown");
		//The buttons of the mouse have negative numbers
		NAMES.put(-100, MOUSE + "left");
		NAMES.put(-99, MOUSE + "right");
		NAMES.put(-98, MOUSE + "middle");
		NAMES.put(Keyboard.KEY_ESCAPE, KEYBOARD + "escape");
		NAMES.put(Keyboard.KEY_BACK, KEYBOARD + "backspace");
		NAMES.put(Keyboard.KEY_TAB, KEYBOARD + "tab");
		NAMES.put(Keyboard.KEY_RETURN, KEYBOARD + "enter");
		NAMES.put(Keyboard.KEY_LCONTROL, KEYBOARD + "left.control");
		NAMES.put(Keyboard.KEY_RCONTROL, KEYBOARD + "right.control");
		NAMES.put(Keyboard.KEY_LSHIFT, KEYBOARD + "left.shift");
		NAMES.put(Keyboard.KEY_RSHIFT, KEYBOARD + "right.shift");
		NAMES.put(Keyboard.KEY_LMENU, KEYBOARD + "left.alt");
		NAMES.put(Keyboard.KEY_RMENU, KEYBOARD + "right.alt");
		NAMES.put(Keyboard.KEY_LMETA, KEYBOARD + "left.win");
		NAMES.put(Keyboard.KEY_RMETA, KEYBOARD + "right.win");
		NAMES.put(Keyboard.KEY_APPS, KEYBOARD + "menu");
		NAMES.put(Keyboard.KEY_SPACE, KEYBOARD + "space");
		NAMES.put(Keyboard.KEY_CAPITAL, KEYBOARD + "caps.lock");
		NAMES.put(Keyboard.KEY_NUMLOCK, KEYBOARD + "num.lock");
		NAMES.put(Keyboard.KEY_SCROLL, KEYBOARD + "scroll.lock");
		NAMES.put(Keyboard.KEY_PAUSE, KEYBOARD + "pause");
		NAMES.put(Keyboard.KEY_SYSRQ, KEYBOARD + "print.screen");
		NAMES.put(Keyboard.KEY_HOME, KEYBOARD + "home");
		NAMES.put(Keyboard.KEY_END, KEYBOARD + "end");
		NAMES.put(Keyboard.KEY_PRIOR, KEYBOARD + "page.up");
		NAMES.put(Keyboard.KEY_NEXT, KEYBOARD + "page.down");
		NAMES.put(Keyboard.KEY_INSERT, KEYBOARD + "insert");
		NAMES.put(Keyboard.KEY_DELETE, KEYBOARD + "delete");
		NAMES.put(Keyboard.KEY_UP, KEYBOARD + "up");
		NAMES.put(Keyboard.KEY_DOWN, KEYBOARD + "down");
		NAMES.put(Keyboard.KEY_LEFT, KEYBOARD + "left");
		NAMES.put(Keyboard.KEY_RIGHT, KEYBOARD + "right");
		NAMES.put(Keyboard.KEY_ADD, KEYBOARD + "keypad.add");
		NAMES.put(Keyboard.KEY_SUBTRACT, KEYBOARD + "keypad.subtract");
		NAMES.put(Keyboard.KEY_MULTIPLY, KEYBOARD + "keypad.multiply");
		NAMES.put(Keyboard.KEY_DIVIDE, KEYBOARD + "keypad.divide");
		NAMES.put(Keyboard.KEY_DECIMAL, KEYBOARD + "keypad.decimal");
		NAMES.put(Keyboard.KEY_NUMPADENTER, KEYBOARD + "keypad.enter");
		NAMES.put(Keyboard.KEY_NUMPADEQUALS, KEYBOARD + "keypad.equal");
		NAMES.put(Keyboard.KEY_NUMPADCOMMA, KEYBOARD + "keypad.comma");
		int[] numbers = {Keyboard.KEY_NUMPAD0, Keyboard.KEY_NUMPAD1, Keyboard.KEY_NUMPAD2, Keyboard.KEY_NUMPAD3, Keyboard.KEY_NUMPAD4,
				Keyboard.KEY_NUMPAD5, Keyboard.KEY_NUMPAD6, Keyboard.KEY_NUMPAD7, Keyboard.KEY_NUMPAD8, Keyboard.KEY_NUMPAD9};
		for (int i = 0; i < numbers.length; i++) {
			NAMES.put(numbers[i], KEYBOARD + "keypad." + i);
		}

		SYMBOLS.put(Keyboard.KEY_MINUS, "-");
		SYMBOLS.put(Keyboard.KEY_EQUALS, "=");
		SYMBOLS.put(Keyboard.KEY_LBRACKET, "[");
		SYMBOLS.put(Keyboard.KEY_RBRACKET, "]");
		SYMBOLS.put(Keyboard.KEY_SEMICOLON, ";");
		SYMBOLS.put(Keyboard.KEY_APOSTROPHE, "'");
		SYMBOLS.put(Keyboard.KEY_GRAVE, "`");
		SYMBOLS.put(Keyboard.KEY_BACKSLASH, "\\");
		SYMBOLS.put(Keyboard.KEY_COMMA, ",");
		SYMBOLS.put(Keyboard.KEY_PERIOD, ".");
		SYMBOLS.put(Keyboard.KEY_SLASH, "/");
	}

	private KeyNames() {
	}

	/**
	 * @return null if the name of 1.7.10 is still the right one
	 */
	public static String get(int key) {
		String name = NAMES.get(key);
		return name == null ? SYMBOLS.get(key) : I18n.format(name);
	}
}
