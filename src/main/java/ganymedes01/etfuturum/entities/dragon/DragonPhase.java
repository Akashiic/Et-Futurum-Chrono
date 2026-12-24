package ganymedes01.etfuturum.entities.dragon;

/**
 * What an Ender dragon can do. The order is the one that newer versions save.
 */
public enum DragonPhase {

	HOLDING_PATTERN,
	STRAFE_PLAYER,
	LANDING_APPROACH,
	LANDING,
	TAKEOFF,
	SITTING_FLAMING,
	SITTING_SCANNING,
	SITTING_ATTACKING,
	CHARGING_PLAYER,
	DYING,
	HOVERING;

	private static final DragonPhase[] VALUES = values();

	public static DragonPhase byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : HOLDING_PATTERN;
	}

	public boolean isSitting() {
		return this == SITTING_FLAMING || this == SITTING_SCANNING || this == SITTING_ATTACKING;
	}
}
