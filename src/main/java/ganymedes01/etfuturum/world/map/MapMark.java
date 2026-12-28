package ganymedes01.etfuturum.world.map;

import com.github.bsideup.jabel.Desugar;

/**
 * Something that is shown on a map.
 *
 * @param x        in half pixels from the center
 * @param z        in half pixels from the center
 * @param rotation in 16 steps
 */
@Desugar
public record MapMark(MapTarget target, byte x, byte z, byte rotation) {

	/** The kind of map data that has marks. The game uses 0 to 2 for its own ones. */
	public static final byte DATA_KIND = 3;
	/** Of the target, the place and the rotation. */
	public static final int BYTES = 4;
	/** Upright. */
	public static final byte NOT_ROTATED = 8;
	private static final int EDGE = 63;

	/**
	 * @param offset In pixels from the center
	 * @return The place on the map, or the edge that is the nearest one
	 */
	public static byte getCoordinate(float offset) {
		return offset <= -EDGE ? Byte.MIN_VALUE : offset >= EDGE ? Byte.MAX_VALUE : (byte) (offset * 2 + 0.5);
	}
}
