package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;

/**
 * The models of the technical blocks that have a direction. The first index is the metadata.
 */
public final class TechnicalBlockModels {

	/** Has to be added for conditional command blocks. */
	public static final int CONDITIONAL = 8;
	private static final int SIDES = 6;
	private static final int JIGSAW_ORIENTATIONS = 12;

	/** Icon 0 is the side, 1 the front, 2 the back and 3 the side of a conditional one. */
	public static final QuadModel[] COMMAND_BLOCK = commandBlocks();
	/** Icon 0 is the side, 1 the top, which is the front, 2 the bottom and 3 the lock. */
	public static final QuadModel[] JIGSAW = jigsaws();

	private TechnicalBlockModels() {
	}

	/**
	 * A cube with the front in the north, the textures are turned so that they point to it.
	 */
	private static QuadModel directionalCube(int front, int back, int up, int side) {
		return new QuadModel().box(0, 0, 0, 16, 16, 16, uv(side, 0, 0, 16, 16, 2), uv(up, 0, 0, 16, 16), uv(front, 0, 0, 16, 16), uv(back, 0, 0, 16, 16), uv(side, 0, 0, 16, 16, 3), uv(side, 0, 0, 16, 16, 1));
	}

	private static QuadModel[] commandBlocks() {
		QuadModel[] models = new QuadModel[CONDITIONAL + SIDES];
		for (int offset = 0; offset <= CONDITIONAL; offset += CONDITIONAL) {
			int side = offset == 0 ? 0 : 3;
			QuadModel model = directionalCube(1, 2, side, side);
			QuadModel[] horizontal = model.inAllDirections();
			models[offset] = model.turned(0).rotateX(-90, 8, 8);
			models[offset + 1] = model.turned(0).rotateX(90, 8, 8);
			models[offset + 2] = horizontal[0];
			models[offset + 3] = horizontal[2];
			models[offset + 4] = horizontal[3];
			models[offset + 5] = horizontal[1];
		}
		models[SIDES] = models[SIDES + 1] = models[0]; //Not used
		return models;
	}

	private static QuadModel[] jigsaws() {
		QuadModel model = directionalCube(1, 2, 3, 0);
		QuadModel[] models = new QuadModel[JIGSAW_ORIENTATIONS];
		System.arraycopy(model.turned(0).rotateX(-90, 8, 8).inAllDirections(), 0, models, 0, 4);
		System.arraycopy(model.turned(0).rotateX(90, 8, 8).turned(2).inAllDirections(), 0, models, 4, 4);
		System.arraycopy(model.inAllDirections(), 0, models, 8, 4);
		return models;
	}
}
