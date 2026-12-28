package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;

/**
 * The plants that look different in a flower pot, without the pot.
 */
public final class PottedPlantModels {

	/** Icon 0 is the side, 1 the top. */
	public static final QuadModel CACTUS = new QuadModel().box(6, 5, 6, 10, 16, 10, null, uv(1, 6, 6, 10, 10), uv(0, 6, 0, 10, 11), uv(0, 6, 0, 10, 11), uv(0, 6, 0, 10, 11), uv(0, 6, 0, 10, 11));
	/** Icon 0 is the stalk, 1 the leaf. */
	public static final QuadModel BAMBOO = new QuadModel()
			.box(7, 0, 7, 9, 16, 9, null, uv(0, 13, 0, 15, 2), uv(0, 6, 0, 8, 16), uv(0, 6, 0, 8, 16), uv(0, 6, 0, 8, 16), uv(0, 6, 0, 8, 16))
			.add(new QuadModel().box(0, 2, 8, 16, 18, 8, null, null, uv(1, 0, 0, 16, 16), uv(1, 16, 0, 0, 16)).unshaded());
	/** Icon 0 is the plant. */
	public static final QuadModel MANGROVE_PROPAGULE = new QuadModel()
			.cross(8, 8, 7 * Math.sqrt(2), 9, 15, 0, 4, 1, 11, 7)
			.cross(8, 8, 2 * Math.sqrt(2), 0, 9, 0, 7, 7, 9, 16);
	/** Icon 0 is the plant in the middle, 1 the side and 2 the top. */
	public static final QuadModel AZALEA = azalea();
	/** Icon 0 is the part of the plant that glows. */
	public static final QuadModel GLOW = new QuadModel().cross(8, 8, 10.8D * Math.sqrt(2), 4, 16, 0, 0, 0, 16, 16).emissive();

	private PottedPlantModels() {
	}

	private static QuadModel azalea() {
		double[] outside = uv(1, 4, 5, 12, 13);
		double[] inside = uv(1, 12, 5, 4, 13);
		return new QuadModel()
				.box(4, 15.9D, 4, 12, 16, 12, uv(2, 4, 12, 12, 4), uv(2, 4, 4, 12, 12))
				.box(4, 8, 4, 12, 16, 4, null, null, outside, inside)
				.box(4, 8, 12, 12, 16, 12, null, null, inside, outside)
				.box(4, 8, 4, 4, 16, 12, null, null, null, null, outside, inside)
				.box(12, 8, 4, 12, 16, 12, null, null, null, null, inside, outside)
				.cross(8, 8, 10.8D * Math.sqrt(2), 4, 16, 0, 0, 4, 16, 16);
	}
}
