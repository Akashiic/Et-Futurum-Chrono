package ganymedes01.etfuturum.entities.ai.walking;

/**
 * What a place is for something that wants to walk there, and what it usually costs: like as many blocks more to walk, or never if negative.
 * The order matters, if several ones are never entered the first counts.
 */
enum GroundType {
	BLOCKED(-1),
	OPEN(0),
	WALKABLE(0),
	WALKABLE_DOOR(0),
	DROP_DOWN(0),
	POWDER_SNOW(-1),
	ON_TOP_OF_POWDER_SNOW(0),
	FENCE(-1),
	LAVA(-1),
	WATER(8),
	WATER_BORDER(8),
	RAIL(0),
	UNPASSABLE_RAIL(-1),
	FIRE_IN_NEIGHBOR(8),
	FIRE(16),
	DAMAGING_IN_NEIGHBOR(8),
	DAMAGING(-1),
	DOOR_OPEN(0),
	DOOR_WOOD_CLOSED(-1),
	DOOR_IRON_CLOSED(-1),
	LEAVES(-1),
	STICKY(8),
	DAMAGE_CAUTIOUS(0),
	ON_TOP_OF_DROP_DOWN(0),
	BIG_MOBS_CLOSE_TO_DANGER(4);

	static final GroundType[] VALUES = values();

	final float cost;

	GroundType(float cost) {
		this.cost = cost;
	}

	int getFlag() {
		return 1 << ordinal();
	}
}
