package ganymedes01.etfuturum.client.gui.worlds;

/**
 * What the server of a world that is open in this game can do about other players since newer versions.
 */
public interface LanServer {

	/**
	 * Does something on the thread of the server, also while the game is paused.
	 */
	void etfuturum$schedule(Runnable task);

	/**
	 * Has to be used on the thread of the game, like the button of 1.7.10.
	 *
	 * @return Whether it could be done
	 */
	boolean etfuturum$openToLan(int port);

	/**
	 * Has to be used on the thread of the server, because the other players leave.
	 */
	void etfuturum$closeLan();

	int etfuturum$getLanPort();

	/**
	 * Whether the players that join can use commands.
	 */
	boolean etfuturum$canGuestsUseCommands();

	/**
	 * Whether the players that join always get the game mode of the world.
	 */
	boolean etfuturum$isGameModeForced();

	/**
	 * What is in the methods above, also for who is already in the world.
	 */
	void etfuturum$setGuestRules(boolean canUseCommands, boolean isGameModeForced);
}
