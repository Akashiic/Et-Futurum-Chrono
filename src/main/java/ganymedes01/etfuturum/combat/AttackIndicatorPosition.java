package ganymedes01.etfuturum.combat;

import java.util.Arrays;

/**
 * In the order in which the button in the video settings goes through them.
 */
public enum AttackIndicatorPosition {
	OFF("options.off"),
	CROSSHAIR("options.attack.crosshair"),
	HOTBAR("options.attack.hotbar");

	public final String translationKey;

	AttackIndicatorPosition(String translationKey) {
		this.translationKey = translationKey;
	}

	public AttackIndicatorPosition next() {
		return values()[(ordinal() + 1) % values().length];
	}

	public static AttackIndicatorPosition byName(String name) {
		for (AttackIndicatorPosition position : values()) {
			if (position.name().equalsIgnoreCase(name)) {
				return position;
			}
		}
		return CROSSHAIR;
	}

	public static String[] getNames() {
		return Arrays.stream(values()).map(Enum::name).toArray(String[]::new);
	}
}
