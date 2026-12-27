package ganymedes01.etfuturum.client.gui.options;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings.Options;

import java.util.Iterator;
import java.util.List;

/**
 * Where newer versions have each option. The options that they don't have anymore are with the ones that are most like them.
 */
public final class OptionsScreens {

	private static final int SUPER_SECRET_SETTINGS = 8675309;
	private static final int STREAM = 107;
	private static final int DONE = 200;
	private static final int CHAT = 103;
	/** Sounds, video, controls, language, chat, resource packs and snooper */
	private static final int[] MENU = {106, 101, 100, 102, CHAT, 105};
	private static final int SNOOPER = 104;

	private static final int MENU_HEADER_HEIGHT = 61;
	private static final int MENU_MARGIN = 30;
	private static final int ROW_HEIGHT = 24;

	private OptionsScreens() {
	}

	/**
	 * Moves the buttons of the first screen. The streams and the super secret settings don't exist anymore.
	 */
	public static void arrangeMenu(GuiScreen screen, List<GuiButton> buttons, GameSettings settings) {
		int left = screen.width / 2 - 154;
		int right = screen.width / 2 + 4;
		int column = 0;
		for (Iterator<GuiButton> iterator = buttons.iterator(); iterator.hasNext(); ) {
			GuiButton button = iterator.next();
			if (button.id == SUPER_SECRET_SETTINGS || button.id == STREAM) {
				iterator.remove();
			} else if (button.id < 100 && button.id >= 0) {
				place(button, column++ % 2 == 0 ? left : right, 29);
			} else if (button.id == DONE) {
				place(button, screen.width / 2 - 100, screen.height - 27);
			} else if (button.id == CHAT) {
				button.displayString = I18n.format("options.chat");
			}
		}
		int rows = 5;
		int top = Math.min(MENU_HEADER_HEIGHT + MENU_MARGIN, screen.height - GuiOptionsList.HEADER_HEIGHT - rows * ROW_HEIGHT);
		int index = 0;
		buttons.add(new LinkButton(left, top, "options.skinCustomisation", () -> createSkin(screen)));
		for (int id : MENU) {
			index++;
			place(find(buttons, id), index % 2 == 0 ? left : right, top + index / 2 * ROW_HEIGHT);
		}
		buttons.add(new LinkButton(right, top + 3 * ROW_HEIGHT, "options.accessibility", () -> createAccessibility(screen, settings)));
		place(find(buttons, SNOOPER), left, top + 4 * ROW_HEIGHT);
	}

	private static GuiButton find(List<GuiButton> buttons, int id) {
		for (GuiButton button : buttons) {
			if (button.id == id) {
				return button;
			}
		}
		return null;
	}

	private static void place(GuiButton button, int x, int y) {
		if (button != null) {
			button.xPosition = x;
			button.yPosition = y;
		}
	}

	private static GuiScreen createSkin(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.skinCustomisation.title", screen -> screen.addSmall(Options.SHOW_CAPE));
	}

	private static GuiScreen createAccessibility(GuiScreen parent, GameSettings settings) {
		return new GuiOptionsList(parent, "options.accessibility.title", screen -> {
			screen.addLinks(new LinkButton(0, 0, "options.controls", () -> createControls(screen, settings)));
			screen.addSmall(Options.CHAT_OPACITY, Options.VIEW_BOBBING);
		});
	}

	public static GuiScreen createControls(GuiScreen parent, GameSettings settings) {
		return new GuiOptionsList(parent, "controls.title", screen -> screen.addLinks(
				new LinkButton(0, 0, "options.mouse_settings", () -> createMouse(screen)),
				new LinkButton(0, 0, "controls.keybinds", () -> new GuiControls(screen, settings))));
	}

	private static GuiScreen createMouse(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.mouse_settings.title",
				screen -> screen.addSmall(Options.SENSITIVITY, Options.INVERT_MOUSE, Options.TOUCHSCREEN));
	}

	public static GuiScreen createChat(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.chat.title", screen -> screen.addSmall(Options.CHAT_VISIBILITY, Options.CHAT_COLOR, Options.CHAT_LINKS,
				Options.CHAT_LINKS_PROMPT, Options.CHAT_OPACITY, Options.CHAT_SCALE, Options.CHAT_WIDTH, Options.CHAT_HEIGHT_FOCUSED, Options.CHAT_HEIGHT_UNFOCUSED));
	}

	public static GuiScreen createVideo(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.videoTitle", screen -> {
			screen.addHeader("options.video.display.header");
			screen.addSmall(Options.FRAMERATE_LIMIT, Options.ENABLE_VSYNC, Options.GUI_SCALE, Options.USE_FULLSCREEN, Options.GAMMA);
			screen.addHeader("options.video.quality.header");
			screen.addBig(Options.GRAPHICS);
			screen.addSmall(Options.RENDER_DISTANCE, Options.AMBIENT_OCCLUSION, Options.RENDER_CLOUDS, Options.PARTICLES, Options.MIPMAP_LEVELS, Options.ANISOTROPIC_FILTERING);
			//Whether the graphics card has what it needs
			if (OpenGlHelper.field_153197_d) {
				screen.addSmall(Options.ADVANCED_OPENGL);
			}
			screen.addHeader("options.video.preferences.header");
			screen.addSmall(Options.VIEW_BOBBING, Options.ANAGLYPH);
		});
	}
}
