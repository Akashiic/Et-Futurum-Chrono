package ganymedes01.etfuturum.ducks;

/**
 * A block that is moved by a piston and remembers the pitch if it is a note block.
 */
public interface IMovedNoteBlock {

	void etfuturum$setNote(byte note);
}
