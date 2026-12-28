package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;

/**
 * The bamboo fence and its gate, which have their own textures instead of the planks. Icon 0 is that texture.
 */
public final class BambooFenceModels {

	/** The index has bit 1 for a connection to the north, 2 for the east, 4 for the south and 8 for the west. */
	public static final QuadModel[] FENCE = fences();
	public static final QuadModel FENCE_ITEM = fenceItem();

	/** The index is the metadata, plus 8 if it is lower because it is between walls. */
	public static final QuadModel[] GATE = gates();
	public static final QuadModel GATE_ITEM = gate(false, 0).turned(1);

	private BambooFenceModels() {
	}

	private static QuadModel[] fences() {
		QuadModel post = post(new QuadModel(), 6);
		QuadModel[] models = new QuadModel[16];
		for (int i = 0; i < models.length; i++) {
			models[i] = new QuadModel().add(post);
			if ((i & 1) != 0) {
				for (int y = 6; y <= 12; y += 6) {
					models[i].box(7, y, 0, 9, y + 3, 9, uv(0, 13, 7, 15, 16), uv(0, 13, 7, 15, 16), uv(0, 13, 4, 15, 7, 2), null, uv(0, 4, 4, 13, 7), uv(0, 4, 4, 13, 7));
				}
			}
			if ((i & 2) != 0) {
				for (int y = 6; y <= 12; y += 6) {
					models[i].box(7, y, 7, 16, y + 3, 9, uv(0, 13, 7, 15, 16, 1), uv(0, 13, 7, 15, 16, 3), uv(0, 4, 4, 13, 7), uv(0, 4, 4, 13, 7), null, uv(0, 13, 4, 15, 7));
				}
			}
			if ((i & 4) != 0) {
				for (int y = 6; y <= 12; y += 6) {
					models[i].box(7, y, 7, 9, y + 3, 16, uv(0, 13, 7, 15, 16), uv(0, 13, 7, 15, 16), null, uv(0, 13, 4, 15, 7), uv(0, 4, 4, 13, 7), uv(0, 4, 4, 13, 7));
				}
			}
			if ((i & 8) != 0) {
				for (int y = 6; y <= 12; y += 6) {
					models[i].box(0, y, 7, 9, y + 3, 9, uv(0, 13, 7, 15, 16, 1), uv(0, 13, 7, 15, 16, 3), uv(0, 4, 4, 13, 7), uv(0, 4, 4, 13, 7), uv(0, 15, 4, 13, 7), null);
				}
			}
		}
		return models;
	}

	private static QuadModel post(QuadModel model, double z) {
		return model.box(6, 0, z, 10, 16, z + 4, uv(0, 4, 0, 8, 4), uv(0, 4, 0, 8, 4), uv(0, 0, 0, 4, 16), uv(0, 0, 0, 4, 16), uv(0, 0, 0, 4, 16), uv(0, 0, 0, 4, 16));
	}

	private static QuadModel fenceItem() {
		QuadModel model = post(post(new QuadModel(), 0), 12);
		for (int y = 6; y <= 12; y += 6) {
			double end = y == 6 ? 13 : 7;
			model.box(7, y, 4, 9, y + 3, 12, uv(0, 11, 15, 13, 7), uv(0, 11, 7, 13, 15), null, null, uv(0, 8, 0, 16, 3), uv(0, 8, 0, 16, 3));
			model.box(7, y, -2, 9, y + 3, 0, uv(0, 11, end, 13, end + 2), uv(0, 11, end, 13, end + 2), uv(0, 13, 4, 15, 7), null, uv(0, 8, 0, 10, 3), uv(0, 8, 0, 10, 3));
			model.box(7, y, 16, 9, y + 3, 18, uv(0, 11, 13, 13, 15), uv(0, 11, 13, 13, 15), null, uv(0, 13, 4, 15, 7), uv(0, 14, 0, 16, 3), uv(0, 14, 0, 16, 3));
		}
		return model;
	}

	private static QuadModel[] gates() {
		QuadModel[] models = new QuadModel[16];
		for (int i = 0; i < models.length; i++) {
			models[i] = gate((i & 4) != 0, (i & 8) != 0 ? -3 : 0).turned(i & 3);
		}
		return models;
	}

	/**
	 * @param offset How far it is moved up
	 */
	private static QuadModel gate(boolean open, double offset) {
		QuadModel model = new QuadModel();
		model.box(0, 5, 7, 2, 16, 9, uv(0, 16, 13, 14, 15), uv(0, 14, 0, 16, 2), uv(0, 14, 2, 16, 13), uv(0, 14, 2, 16, 13), uv(0, 14, 2, 16, 13), uv(0, 14, 2, 16, 13));
		model.box(14, 5, 7, 16, 16, 9, uv(0, 2, 13, 0, 15), uv(0, 0, 0, 2, 2), uv(0, 0, 2, 2, 13), uv(0, 0, 2, 2, 13), uv(0, 0, 2, 2, 13), uv(0, 0, 2, 2, 13));
		if (open) {
			model.box(0, 6, 13, 2, 15, 15, uv(0, 8, 14, 10, 12), uv(0, 8, 1, 10, 3), uv(0, 8, 3, 10, 12), uv(0, 8, 3, 10, 12), uv(0, 8, 3, 10, 12), uv(0, 8, 3, 10, 12));
			model.box(14, 6, 13, 16, 15, 15, uv(0, 6, 14, 8, 12), uv(0, 6, 1, 8, 3), uv(0, 6, 3, 8, 12), uv(0, 6, 3, 8, 12), uv(0, 6, 3, 8, 12), uv(0, 6, 3, 8, 12));
			for (int y = 6; y <= 12; y += 6) {
				model.box(0, y, 9, 2, y + 3, 13, uv(0, 2, 12, 6, 14, 3), uv(0, 2, 1, 6, 3, 3), null, null, uv(0, 2, 3, 6, 6), uv(0, 2, 9, 6, 12));
				model.box(14, y, 9, 16, y + 3, 13, uv(0, 10, 12, 14, 14, 3), uv(0, 10, 1, 14, 3, 3), null, null, y == 6 ? uv(0, 10, 3, 14, 6) : uv(0, 14, 3, 10, 6), uv(0, 10, 9, 14, 12));
			}
		} else {
			model.box(6, 6, 7, 8, 15, 9, uv(0, 8, 14, 10, 12), uv(0, 8, 1, 10, 3), uv(0, 8, 3, 10, 12), uv(0, 6, 3, 8, 12), uv(0, 8, 3, 10, 12), null);
			model.box(8, 6, 7, 10, 15, 9, uv(0, 6, 14, 8, 12), uv(0, 6, 1, 8, 3), uv(0, 6, 3, 8, 12), uv(0, 8, 3, 10, 12), null, uv(0, 6, 3, 8, 12));
			for (int y = 6; y <= 12; y += 6) {
				model.box(2, y, 7, 6, y + 3, 9, uv(0, 10, 14, 14, 12), uv(0, 10, 1, 14, 3), uv(0, 10, 3, 14, 6), uv(0, 10, 9, 14, 12), null, null);
				model.box(10, y, 7, 14, y + 3, 9, uv(0, 2, 14, 6, 12), uv(0, 2, 1, 6, 3), uv(0, 2, 3, 6, 6), uv(0, 2, 9, 6, 12), null, null);
			}
		}
		return model.translate(0, offset, 0);
	}
}
