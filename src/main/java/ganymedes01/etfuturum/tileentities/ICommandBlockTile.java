package ganymedes01.etfuturum.tileentities;

/**
 * The settings that all command blocks have in newer versions.
 */
public interface ICommandBlockTile extends IEditableTile {

	/**
	 * @return If it doesn't have to wait for a redstone signal
	 */
	boolean isAlwaysActive();

	void setAlwaysActive(boolean alwaysActive);

	/**
	 * @return If it only runs when the command block behind it was successful
	 */
	boolean isConditional();

	void setConditional(boolean conditional);
}
