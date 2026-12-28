package ganymedes01.etfuturum.client.options;

import net.minecraft.client.resources.I18n;

import java.util.Locale;

/**
 * An option of newer versions that 1.7.10 doesn't have. The defaults are the ones of newer versions. All values are whole numbers, what they mean
 * depends on the option.
 */
public enum ModernOption {

	JACKET("modelPart_jacket", "options.modelPart.jacket", true),
	LEFT_SLEEVE("modelPart_left_sleeve", "options.modelPart.left_sleeve", true),
	RIGHT_SLEEVE("modelPart_right_sleeve", "options.modelPart.right_sleeve", true),
	LEFT_PANTS("modelPart_left_pants_leg", "options.modelPart.left_pants_leg", true),
	RIGHT_PANTS("modelPart_right_pants_leg", "options.modelPart.right_pants_leg", true),
	HAT("modelPart_hat", "options.modelPart.hat", true),
	MAIN_HAND("mainHand", "options.mainHand", 0, 1, 1, Style.CYCLE, "options.mainHand.left", "options.mainHand.right"),

	TOGGLE_SNEAK("toggleCrouch", "key.sneak", 0, 1, 0, Style.CYCLE, "options.key.hold", "options.key.toggle"),
	TOGGLE_SPRINT("toggleSprint", "key.sprint", 0, 1, 0, Style.CYCLE, "options.key.hold", "options.key.toggle"),
	TOGGLE_ATTACK("toggleAttack", "key.attack", 0, 1, 0, Style.CYCLE, "options.key.hold", "options.key.toggle"),
	TOGGLE_USE("toggleUse", "key.use", 0, 1, 0, Style.CYCLE, "options.key.hold", "options.key.toggle"),
	AUTO_JUMP("autoJump", "options.autoJump", false),
	/** In ticks */
	SPRINT_WINDOW("sprintWindow", "options.sprintWindow", 0, 10, 7, Style.NUMBER_OR_OFF),

	/** The hundredths of the logarithm */
	WHEEL_SENSITIVITY("mouseWheelSensitivity", "options.mouseWheelSensitivity", -200, 100, 0, Style.LOGARITHM),
	DISCRETE_SCROLLING("discreteMouseScroll", "options.discrete_mouse_scroll", false),
	INVERT_MOUSE_X("invertXMouse", "options.invertMouseX", false),

	SHOW_SUBTITLES("showSubtitles", "options.showSubtitles", false),
	/** In pixels */
	MENU_BLUR("menuBackgroundBlurriness", "options.accessibility.menu_background_blurriness", 0, 10, 5, Style.NUMBER_OR_OFF),
	TEXT_BACKGROUND("textBackgroundOpacity", "options.accessibility.text_background_opacity", 0, 100, 50, Style.PERCENT),
	BACKGROUND_FOR_CHAT_ONLY("backgroundForChatOnly", "options.accessibility.text_background", 0, 1, 1, Style.CYCLE,
			"options.accessibility.text_background.everywhere", "options.accessibility.text_background.chat"),
	CHAT_LINE_SPACING("chatLineSpacing", "options.chat.line_spacing", 0, 100, 0, Style.PERCENT),
	/** In tenths of a second */
	CHAT_DELAY("chatDelay", "options.chat.delay", 0, 60, 0, Style.SECONDS),
	/** In tenths */
	NOTIFICATION_TIME("notificationDisplayTime", "options.notifications.display_time", 5, 100, 10, Style.MULTIPLIER),
	DISTORTION("screenEffectScale", "options.screenEffectScale", 0, 100, 100, Style.PERCENT_OR_OFF),
	FOV_EFFECTS("fovEffectScale", "options.fovEffectScale", 0, 100, 100, Style.SQUARED_PERCENT),
	DARKNESS_PULSING("darknessEffectScale", "options.darknessEffectScale", 0, 100, 100, Style.SQUARED_PERCENT),
	DAMAGE_TILT("damageTiltStrength", "options.damageTiltStrength", 0, 100, 100, Style.PERCENT_OR_OFF),
	GLINT_SPEED("glintSpeed", "options.glintSpeed", 0, 100, 50, Style.PERCENT_OR_OFF),
	GLINT_STRENGTH("glintStrength", "options.glintStrength", 0, 100, 75, Style.PERCENT_OR_OFF),
	HIDE_SKY_FLASHES("hideLightningFlashes", "options.hideLightningFlashes", false),
	PANORAMA_SPEED("panoramaScrollSpeed", "options.accessibility.panorama_speed", 0, 100, 100, Style.PERCENT),
	HIDE_SPLASH_TEXTS("hideSplashTexts", "options.hideSplashTexts", false),
	HIGH_CONTRAST_OUTLINE("highContrastBlockOutline", "options.accessibility.high_contrast_block_outline", false),

	REDUCE_FPS("inactivityFpsLimit", "options.inactivityFpsLimit", 0, 1, 1, Style.CYCLE, "options.inactivityFpsLimit.minimized", "options.inactivityFpsLimit.afk"),
	ENTITY_SHADOWS("entityShadows", "options.entityShadows", true),
	/** In quarters */
	ENTITY_DISTANCE("entityDistanceScaling", "options.entityDistanceScaling", 2, 20, 4, Style.QUARTERS),
	/** In blocks */
	WEATHER_RADIUS("weatherRadius", "options.weatherRadius", 3, 10, 10, Style.BLOCKS),
	AUTOSAVE_INDICATOR("showAutosaveIndicator", "options.autosaveIndicator", true),
	VIGNETTE("vignette", "options.vignette", true),

	COMMAND_SUGGESTIONS("autoSuggestions", "options.autoSuggestCommands", true),
	REDUCED_DEBUG_INFO("reducedDebugInfo", "options.reducedDebugInfo", false),
	SAVE_UNSENT_CHATS("saveChatDrafts", "options.chat.drafts", false),

	MUSIC_FREQUENCY("musicFrequency", "options.music_frequency", 0, 2, 0, Style.CYCLE,
			"options.music_frequency.default", "options.music_frequency.frequent", "options.music_frequency.constant"),
	MUSIC_TOAST("musicToast", "options.musicToast", 0, 2, 0, Style.CYCLE,
			"options.musicToast.never", "options.musicToast.pauseMenu", "options.musicToast.pauseMenuAndToast");

	/** In the file */
	final String id;
	final String name;
	final int min;
	final int max;
	private final int defaultValue;
	private final Style style;
	private final String[] valueNames;
	private int value;

	ModernOption(String id, String name, int min, int max, int defaultValue, Style style, String... valueNames) {
		this.id = id;
		this.name = name;
		this.min = min;
		this.max = max;
		this.defaultValue = defaultValue;
		this.style = style;
		this.valueNames = valueNames;
		value = defaultValue;
	}

	ModernOption(String id, String name, boolean defaultValue) {
		this(id, name, 0, 1, defaultValue ? 1 : 0, Style.CYCLE, "options.off", "options.on");
	}

	public int get() {
		return value;
	}

	public boolean isOn() {
		return value != 0;
	}

	/**
	 * For the options that go from nothing to the whole effect.
	 */
	public float getScale() {
		float scale = value / 100F;
		return style == Style.SQUARED_PERCENT ? scale * scale : scale;
	}

	/**
	 * For the options that multiply something.
	 */
	public double getFactor() {
		return switch (style) {
			case LOGARITHM -> Math.pow(10, value / 100D);
			case MULTIPLIER -> value / 10D;
			case QUARTERS -> value / 4D;
			default -> throw new IllegalStateException(id);
		};
	}

	public boolean isDefault() {
		return value == defaultValue;
	}

	public void set(int newValue) {
		value = Math.max(min, Math.min(max, newValue));
	}

	boolean isSlider() {
		return style != Style.CYCLE;
	}

	private boolean isPercent() {
		return style == Style.PERCENT || style == Style.PERCENT_OR_OFF || style == Style.SQUARED_PERCENT;
	}

	/**
	 * @return Where the handle of the slider is, from 0 to 1. Each value has a part of the slider with the same size, except for percentages.
	 */
	float getPosition() {
		if (value == min || value == max) {
			return value == min ? 0 : 1;
		}
		return isPercent() ? value / 100F : (value - min + 0.5F) / (max - min + 1);
	}

	void setPosition(float position) {
		set(isPercent() ? (int) (position * 100) : min + (int) (position * (max - min + 1)));
	}

	String getText() {
		String title = I18n.format(name);
		return switch (style) {
			case CYCLE -> getText(title, I18n.format(valueNames[value - min]));
			case NUMBER_OR_OFF -> getText(title, value == 0 ? I18n.format("options.off") : Integer.toString(value));
			case PERCENT -> I18n.format("options.percent_value", title, value);
			case PERCENT_OR_OFF -> value == 0 ? getText(title, I18n.format("options.off")) : I18n.format("options.percent_value", title, value);
			case SQUARED_PERCENT -> value == 0 ? getText(title, I18n.format("options.off")) : I18n.format("options.percent_value", title, value * value / 100);
			case LOGARITHM -> getText(title, String.format(Locale.ROOT, "%.2f", getFactor()));
			case SECONDS -> value == 0 ? I18n.format(name + "_none") : I18n.format(name, String.format(Locale.ROOT, "%.1f", value / 10D));
			case MULTIPLIER -> getText(title, I18n.format("options.multiplier", getFactor()));
			case QUARTERS -> I18n.format("options.percent_value", title, value * 25);
			case BLOCKS -> getText(title, I18n.format("options.blocks", value));
		};
	}

	private static String getText(String title, String value) {
		return title + ": " + value;
	}

	/**
	 * @return What the option does, or null if newer versions don't explain it
	 */
	String getTooltip() {
		String key = style == Style.CYCLE ? valueNames[value - min] + ".tooltip" : "";
		String text = I18n.format(key);
		if (text.equals(key)) {
			key = name + ".tooltip";
			text = I18n.format(key);
		}
		return text.equals(key) ? null : text.replace("\\n", "\n");
	}

	private enum Style {
		/** A button that goes to the next value */
		CYCLE,
		NUMBER_OR_OFF,
		PERCENT,
		PERCENT_OR_OFF,
		/** The slider has more precision for the small values */
		SQUARED_PERCENT,
		LOGARITHM,
		SECONDS,
		MULTIPLIER,
		QUARTERS,
		BLOCKS
	}
}
