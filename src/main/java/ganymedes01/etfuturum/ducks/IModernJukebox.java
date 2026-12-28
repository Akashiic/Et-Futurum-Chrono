package ganymedes01.etfuturum.ducks;

public interface IModernJukebox {

	/**
	 * @return If the record in the jukebox still plays. Only the server knows it.
	 */
	boolean etfuturum$isPlaying();

	/**
	 * Has to be called after the record was put in or taken out.
	 */
	void etfuturum$onRecordChanged();

	/**
	 * @return The slot of the chest above that the last record came from, or -1
	 */
	int etfuturum$getPlaylistPosition();
}
