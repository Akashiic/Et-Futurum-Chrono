package ganymedes01.etfuturum.ducks;

public interface IPlaylistContainer {

	/**
	 * @return The slot whose record plays next in the jukebox below the chest, or -1
	 */
	int etfuturum$getNextRecord();
}
