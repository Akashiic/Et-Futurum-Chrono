package ganymedes01.etfuturum.world.map;

/**
 * What maps show in addition to what this version has. The order is sent to clients, so new ones have to be added at the end.
 */
public enum MapTarget {

	/** A player that is too far away from an exploration map to be shown at its edge. */
	PLAYER_OFF_LIMITS("player_off_limits", "player_off_limits"),
	MANSION("mansion", "woodland_mansion"),
	MONUMENT("monument", "ocean_monument"),
	RED_X("red_x", "red_x"),
	DESERT_VILLAGE("village_desert", "desert_village"),
	PLAINS_VILLAGE("village_plains", "plains_village"),
	SAVANNA_VILLAGE("village_savanna", "savanna_village"),
	SNOWY_VILLAGE("village_snowy", "snowy_village"),
	TAIGA_VILLAGE("village_taiga", "taiga_village"),
	JUNGLE_TEMPLE("jungle_temple", "jungle_temple"),
	SWAMP_HUT("swamp_hut", "swamp_hut"),
	TRIAL_CHAMBERS("trial_chambers", "trial_chambers"),
	ABANDONED_CAMP("abandoned_camp", "abandoned_camp"),
	ANCIENT_CITY("ancient_city", "ancient_city"),
	DESERT_PYRAMID("desert_pyramid", "desert_pyramid"),
	MINESHAFT("mineshaft", "mineshaft"),
	WARM_OCEAN_RUINS("ocean_ruin_warm", "warm_ocean_ruins");

	private static final MapTarget[] VALUES = values();

	/** The one of newer versions. */
	public final String name;
	public final String texture;

	MapTarget(String name, String texture) {
		this.name = name;
		this.texture = "textures/map/decorations/" + texture + ".png";
	}

	/**
	 * @return null if there is none with this name
	 */
	public static MapTarget byName(String name) {
		for (MapTarget target : VALUES) {
			if (target.name.equals(name)) {
				return target;
			}
		}
		return null;
	}

	/**
	 * @return null if a newer version of this mod sent it
	 */
	public static MapTarget byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : null;
	}
}
