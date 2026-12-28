package ganymedes01.etfuturum.entities.villager.routine;

/**
 * What a villager is up to. The time of the day decides about the first ones.
 */
public enum Activity {
	IDLE, WORK, PLAY, MEET, REST, PANIC, PRE_RAID, RAID, HIDE;

	private static final int DAY = 24000;

	/**
	 * @param time Of the day, in ticks
	 */
	public static Activity bySchedule(long time, boolean isChild) {
		long hour = Math.floorMod(time, DAY);
		if (hour < 10 || hour >= 12000) {
			return REST;
		} else if (isChild) {
			return hour >= 3000 && hour < 6000 || hour >= 10000 ? PLAY : IDLE;
		} else if (hour >= 2000 && hour < 9000) {
			return WORK;
		}
		return hour >= 9000 && hour < 11000 ? MEET : IDLE;
	}
}
