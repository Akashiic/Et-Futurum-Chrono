package ganymedes01.etfuturum.ducks;

/**
 * A map that a glass pane in the cartography table keeps from changing.
 */
public interface ILockableMap {

	boolean etfuturum$isLocked();

	void etfuturum$setLocked(boolean locked);
}
