package ganymedes01.etfuturum.vibration;

/**
 * Everything a sculk sensor can hear, with the frequencies of modern Minecraft.
 */
public enum VibrationEvent {
	STEP(1, true),
	SWIM(1, true),
	FLAP(1),
	PROJECTILE_LAND(2),
	HIT_GROUND(2, true),
	SPLASH(2),
	BOUNCE(2),
	ITEM_INTERACT_FINISH(3, true),
	PROJECTILE_SHOOT(3, true),
	INSTRUMENT_PLAY(3),
	ENTITY_ACTION(4),
	ELYTRA_GLIDE(4),
	UNEQUIP(4),
	ENTITY_DISMOUNT(5),
	EQUIP(5),
	ENTITY_INTERACT(6),
	SHEAR(6),
	ENTITY_MOUNT(6),
	ENTITY_DAMAGE(7),
	DRINK(8),
	EAT(8),
	CONTAINER_CLOSE(9),
	BLOCK_CLOSE(9),
	BLOCK_DEACTIVATE(9),
	BLOCK_DETACH(9),
	CONTAINER_OPEN(10),
	BLOCK_OPEN(10),
	BLOCK_ACTIVATE(10),
	BLOCK_ATTACH(10),
	PRIME_FUSE(10),
	NOTE_BLOCK_PLAY(10),
	BLOCK_CHANGE(11),
	BLOCK_DESTROY(12),
	FLUID_PICKUP(12),
	BLOCK_PLACE(13),
	FLUID_PLACE(13),
	ENTITY_PLACE(14),
	LIGHTNING_STRIKE(14),
	TELEPORT(14),
	ENTITY_DIE(15),
	EXPLODE(15),
	RESONATE_1(1),
	RESONATE_2(2),
	RESONATE_3(3),
	RESONATE_4(4),
	RESONATE_5(5),
	RESONATE_6(6),
	RESONATE_7(7),
	RESONATE_8(8),
	RESONATE_9(9),
	RESONATE_10(10),
	RESONATE_11(11),
	RESONATE_12(12),
	RESONATE_13(13),
	RESONATE_14(14),
	RESONATE_15(15),
	/**
	 * A sculk sensor that activates. Other sensors can not hear it, only sculk shriekers do.
	 */
	SCULK_SENSOR_CLICKING(0),
	/**
	 * A sculk shrieker, only wardens hear it.
	 */
	SHRIEK(0);

	private static final VibrationEvent[] VALUES = values();

	private final int frequency;
	private final boolean ignoredWhileSneaking;

	VibrationEvent(int frequency) {
		this(frequency, false);
	}

	VibrationEvent(int frequency, boolean ignoredWhileSneaking) {
		this.frequency = frequency;
		this.ignoredWhileSneaking = ignoredWhileSneaking;
	}

	/**
	 * @return 1 to 15, or 0 if sculk sensors do not react to this event
	 */
	public int getFrequency() {
		return frequency;
	}

	public boolean isIgnoredWhileSneaking() {
		return ignoredWhileSneaking;
	}

	/**
	 * The event a block of amethyst next to a sculk sensor emits to pass on a vibration.
	 */
	public static VibrationEvent getResonance(int frequency) {
		return VALUES[RESONATE_1.ordinal() + frequency - 1];
	}
}
