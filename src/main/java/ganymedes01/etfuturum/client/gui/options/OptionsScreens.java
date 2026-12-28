package ganymedes01.etfuturum.client.gui.options;

import com.google.common.primitives.Ints;
import ganymedes01.etfuturum.client.combat.AttackIndicatorOption;
import ganymedes01.etfuturum.client.gui.credits.GuiCredits;
import ganymedes01.etfuturum.client.options.ModernOption;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.GameSettings.Options;

import java.util.List;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.configuration.configs.ConfigMechanics;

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
	/** How many places in the rows the buttons that are always there take */
	private static final int MENU_PLACES = MENU.length + 3;
	private static final int ROW_HEIGHT = 24;
	private static final int FIRST_ROW = 29;
	private static final int BUTTON_WIDTH = 150;

	private OptionsScreens() {
	}

	/**
	 * Moves the buttons of the first screen. The streams and the super secret settings don't exist anymore. The buttons of other mods go to the
	 * free places if they are like the other ones, and small ones stay next to what they were.
	 */
	public static void arrangeMenu(GuiScreen screen, List<GuiButton> buttons, GameSettings settings) {
		int left = screen.width / 2 - 154;
		int right = screen.width / 2 + 4;
		int oldFirstRow = screen.height / 6 - 12;
		buttons.removeIf(button -> button.id == SUPER_SECRET_SETTINGS || button.id == STREAM);
		int places = MENU_PLACES;
		for (GuiButton button : buttons) {
			if (!isKnown(button) && button.width == BUTTON_WIDTH) {
				places++;
			}
		}
		int top = Math.min(MENU_HEADER_HEIGHT + MENU_MARGIN, screen.height - GuiOptionsList.HEADER_HEIGHT - (places + 1) / 2 * ROW_HEIGHT);
		place(find(buttons, Options.FOV.returnEnumOrdinal()), left, FIRST_ROW);
		place(find(buttons, Options.DIFFICULTY.returnEnumOrdinal()), right, FIRST_ROW);
		place(find(buttons, DONE), screen.width / 2 - 100, screen.height - 26);
		int place = MENU_PLACES;
		for (GuiButton button : buttons) {
			if (isKnown(button)) {
				continue;
			}
			if (button.width == BUTTON_WIDTH) {
				place(button, place % 2 == 0 ? left : right, top + place / 2 * ROW_HEIGHT);
				place++;
			} else if (button.yPosition == oldFirstRow) {
				button.yPosition = FIRST_ROW;
			}
		}
		int index = 0;
		buttons.add(new LinkButton(left, top, "options.skinCustomisation", () -> createSkin(screen)));
		for (int id : MENU) {
			index++;
			place(find(buttons, id), index % 2 == 0 ? left : right, top + index / 2 * ROW_HEIGHT);
		}
		buttons.add(new LinkButton(right, top + 3 * ROW_HEIGHT, "options.accessibility", () -> createAccessibility(screen, settings)));
		buttons.add(new LinkButton(right, top + 4 * ROW_HEIGHT, "options.credits_and_attribution", () -> new GuiCredits(screen)));
		place(find(buttons, SNOOPER), left, top + 4 * ROW_HEIGHT);
		GuiButton chat = find(buttons, CHAT);
		if (chat != null) {
			chat.displayString = I18n.format("options.chat");
		}
	}

	private static boolean isKnown(GuiButton button) {
		return button.id == Options.FOV.returnEnumOrdinal() || button.id == Options.DIFFICULTY.returnEnumOrdinal() || button.id == DONE
				|| button.id == SNOOPER || Ints.contains(MENU, button.id);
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
		return new GuiOptionsList(parent, "options.skinCustomisation.title", screen -> {
			screen.addSmall(Options.SHOW_CAPE);
			if (ConfigFunctions.enablePlayerSkinOverlay) {
				screen.addSmall(ModernOption.JACKET, ModernOption.LEFT_SLEEVE, ModernOption.RIGHT_SLEEVE, ModernOption.LEFT_PANTS, ModernOption.RIGHT_PANTS);
			}
			screen.addSmall(ModernOption.HAT);
			if (ConfigMechanics.enableOffhand) {
				screen.addSmall(ModernOption.MAIN_HAND);
			}
		});
	}

	public static GuiScreen createAccessibility(GuiScreen parent, GameSettings settings) {
		return new GuiOptionsList(parent, "options.accessibility.title", screen -> {
			screen.addSmall(new LinkButton(0, 0, "options.controls", () -> createControls(screen, settings)));
			screen.addSmall(ModernOption.SHOW_SUBTITLES, ModernOption.MENU_BLUR, ModernOption.TEXT_BACKGROUND, ModernOption.BACKGROUND_FOR_CHAT_ONLY);
			screen.addSmall(Options.CHAT_OPACITY);
			screen.addSmall(ModernOption.CHAT_LINE_SPACING, ModernOption.CHAT_DELAY, ModernOption.NOTIFICATION_TIME);
			screen.addSmall(Options.VIEW_BOBBING);
			screen.addSmall(ModernOption.DISTORTION, ModernOption.FOV_EFFECTS, ModernOption.DARKNESS_PULSING, ModernOption.DAMAGE_TILT, ModernOption.GLINT_SPEED,
					ModernOption.GLINT_STRENGTH, ModernOption.HIDE_SKY_FLASHES, ModernOption.PANORAMA_SPEED, ModernOption.HIDE_SPLASH_TEXTS,
					ModernOption.HIGH_CONTRAST_OUTLINE);
		});
	}

	public static GuiScreen createControls(GuiScreen parent, GameSettings settings) {
		return new GuiOptionsList(parent, "controls.title", screen -> {
			screen.addSmall(new LinkButton(0, 0, "options.mouse_settings", () -> createMouse(screen)),
					new LinkButton(0, 0, "controls.keybinds", () -> new GuiControls(screen, settings)));
			screen.addSmall(ModernOption.TOGGLE_SNEAK, ModernOption.TOGGLE_SPRINT, ModernOption.TOGGLE_ATTACK, ModernOption.TOGGLE_USE, ModernOption.AUTO_JUMP,
					ModernOption.SPRINT_WINDOW);
		});
	}

	static GuiScreen createFont(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.font.title", screen -> screen.addSmall(Options.FORCE_UNICODE_FONT));
	}

	private static GuiScreen createMouse(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.mouse_settings.title", screen -> {
			screen.addSmall(Options.SENSITIVITY);
			screen.addSmall(ModernOption.WHEEL_SENSITIVITY, ModernOption.DISCRETE_SCROLLING, ModernOption.INVERT_MOUSE_X);
			screen.addSmall(Options.INVERT_MOUSE, Options.TOUCHSCREEN);
		});
	}

	public static GuiScreen createChat(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.chat.title", screen -> {
			screen.addSmall(Options.CHAT_VISIBILITY, Options.CHAT_COLOR, Options.CHAT_LINKS, Options.CHAT_LINKS_PROMPT, Options.CHAT_OPACITY);
			screen.addSmall(ModernOption.TEXT_BACKGROUND);
			screen.addSmall(Options.CHAT_SCALE);
			screen.addSmall(ModernOption.CHAT_LINE_SPACING, ModernOption.CHAT_DELAY);
			screen.addSmall(Options.CHAT_WIDTH, Options.CHAT_HEIGHT_FOCUSED, Options.CHAT_HEIGHT_UNFOCUSED);
			screen.addSmall(ModernOption.COMMAND_SUGGESTIONS, ModernOption.REDUCED_DEBUG_INFO, ModernOption.SAVE_UNSENT_CHATS);
		});
	}

	public static GuiScreen createVideo(GuiScreen parent) {
		return new GuiOptionsList(parent, "options.videoTitle", screen -> {
			screen.addHeader("options.video.display.header");
			screen.addSmall(Options.FRAMERATE_LIMIT, Options.ENABLE_VSYNC);
			screen.addSmall(ModernOption.REDUCE_FPS);
			screen.addSmall(Options.GUI_SCALE, Options.USE_FULLSCREEN, Options.GAMMA);
			screen.addHeader("options.video.quality.header");
			screen.addBig(Options.GRAPHICS);
			screen.addSmall(Options.RENDER_DISTANCE, Options.AMBIENT_OCCLUSION, Options.RENDER_CLOUDS, Options.PARTICLES, Options.MIPMAP_LEVELS);
			screen.addSmall(ModernOption.ENTITY_SHADOWS, ModernOption.ENTITY_DISTANCE, ModernOption.MENU_BLUR, ModernOption.WEATHER_RADIUS);
			screen.addSmall(Options.ANISOTROPIC_FILTERING);
			//Whether the graphics card has what it needs
			if (OpenGlHelper.field_153197_d) {
				screen.addSmall(Options.ADVANCED_OPENGL);
			}
			screen.addHeader("options.video.preferences.header");
			screen.addSmall(ModernOption.AUTOSAVE_INDICATOR, ModernOption.VIGNETTE);
			screen.addSmall(AttackIndicatorOption.createButton());
			screen.addSmall(Options.VIEW_BOBBING, Options.ANAGLYPH);
		});
	}
}
