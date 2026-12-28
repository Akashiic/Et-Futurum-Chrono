package ganymedes01.etfuturum.client.gui.worlds;

/**
 * The list of servers, for its rows.
 */
public interface ServerMover {

	int etfuturum$countServers();

	/**
	 * Changes the place of a server, which stays selected.
	 */
	void etfuturum$moveServer(int from, int to);
}
