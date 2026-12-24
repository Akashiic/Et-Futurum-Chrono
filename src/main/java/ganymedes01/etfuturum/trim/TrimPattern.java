package ganymedes01.etfuturum.trim;

import net.minecraft.item.EnumRarity;

/**
 * The metadata of the smithing template is the ordinal plus 1, so new ones go to the end.
 */
public enum TrimPattern {
	SENTRY("sentry", EnumRarity.uncommon),
	DUNE("dune", EnumRarity.uncommon),
	COAST("coast", EnumRarity.uncommon),
	WILD("wild", EnumRarity.uncommon),
	WARD("ward", EnumRarity.rare),
	EYE("eye", EnumRarity.rare),
	VEX("vex", EnumRarity.rare),
	TIDE("tide", EnumRarity.uncommon),
	SNOUT("snout", EnumRarity.uncommon),
	RIB("rib", EnumRarity.uncommon),
	SPIRE("spire", EnumRarity.rare),
	WAYFINDER("wayfinder", EnumRarity.uncommon),
	SHAPER("shaper", EnumRarity.uncommon),
	SILENCE("silence", EnumRarity.epic),
	RAISER("raiser", EnumRarity.uncommon),
	HOST("host", EnumRarity.uncommon),
	FLOW("flow", EnumRarity.uncommon),
	BOLT("bolt", EnumRarity.uncommon);

	public static final TrimPattern[] VALUES = values();

	public final String name;
	public final EnumRarity rarity;

	TrimPattern(String name, EnumRarity rarity) {
		this.name = name;
		this.rarity = rarity;
	}

	public static TrimPattern byName(String name) {
		for (TrimPattern pattern : VALUES) {
			if (pattern.name.equals(name)) {
				return pattern;
			}
		}
		return null;
	}
}
