package ganymedes01.etfuturum.ducks;

/**
 * What a player doesn't know yet about a map.
 */
public interface IMapColumns {

	/**
	 * @param colors The colors of the whole map
	 * @return The message for the next column that has changed since it was sent, null if there is none
	 */
	byte[] etfuturum$getNextColumn(byte[] colors);
}
