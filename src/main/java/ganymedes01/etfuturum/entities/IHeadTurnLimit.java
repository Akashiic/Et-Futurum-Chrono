package ganymedes01.etfuturum.entities;

/**
 * A mob that turns its body sooner than others when it looks to the side.
 */
public interface IHeadTurnLimit {

	/**
	 * @return The biggest angle between its head and its body, it is 75 for other mobs
	 */
	float getMaxHeadTurn();

	static float get(Object mob, float original) {
		return mob instanceof IHeadTurnLimit limited ? Math.copySign(limited.getMaxHeadTurn(), original) : original;
	}
}
