package ganymedes01.etfuturum.client.model.quad;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;

/**
 * The shapes of the plants and of the icicle. An array with four models has one for each direction, in the order north, east, south and west.
 */
public final class PlantModels {

	/** Icon 0 is the plant. */
	public static final QuadModel CROSS = new QuadModel().cross(0, 0);
	/** Icon 0 is the plant, icon 1 is the part that glows. */
	public static final QuadModel EMISSIVE_CROSS = new QuadModel().cross(0, 1).emissive().add(CROSS);
	/** Icon 0 is the plant, it gets the color of the block. */
	public static final QuadModel TINTED_CROSS = new QuadModel().cross(0, 0).tinted();

	/** The first index is the number of leaves. Icon 0 are the leaves. */
	public static final QuadModel[][] LEAF_LITTER = leafLitter();

	/** The first index is the number of flowers. Icon 0 are the petals, icon 1 is the stem and has the color of the grass. */
	public static final QuadModel[][] FLOWER_BED = flowerBed();

	/** The first index is the age. Icon 0 to 2 are the side, top and bottom of the bulb, 3 to 6 are the plant for the ages 1 to 4. */
	public static final QuadModel[] PITCHER_CROP_LOWER = pitcherCropLower();
	/** Icon 7 is the plant at age 3, icon 8 is the plant at age 4. */
	public static final QuadModel[] PITCHER_CROP_UPPER = {new QuadModel(), new QuadModel(), new QuadModel(), new QuadModel().cross(0, 7), new QuadModel().cross(0, 8)};
	/** Icon 0 is the lower half, icon 1 is the upper half. */
	public static final QuadModel PITCHER_PLANT_LOWER = new QuadModel().cross(-5, 0);
	public static final QuadModel PITCHER_PLANT_UPPER = new QuadModel().cross(-5, 1);

	/** Icon 0 is the top of the leaf, 1 the side of the leaf, 2 the upper half of the stem and 3 the lower half. */
	public static final QuadModel[] SMALL_DRIPLEAF_UPPER = smallDripleafUpper().inAllDirections();
	public static final QuadModel[] SMALL_DRIPLEAF_LOWER = new QuadModel().cross(8, 8, 7, 0, 16, 3, 5, 0, 12, 16).inAllDirections();

	/** Icon 0 is the top of the leaf, 1 its tip, 2 its side and 3 the stem. */
	public static final QuadModel[] BIG_DRIPLEAF = bigDripleaf(0).inAllDirections();
	public static final QuadModel[] BIG_DRIPLEAF_PARTIAL_TILT = bigDripleaf(-22.5D).inAllDirections();
	public static final QuadModel[] BIG_DRIPLEAF_FULL_TILT = bigDripleaf(-45).inAllDirections();
	/** Icon 0 is the stem. */
	public static final QuadModel[] BIG_DRIPLEAF_STEM = bigDripleafStem(16, 0).inAllDirections();

	/** Icon 0 are the petals, icon 1 is the base. */
	public static final QuadModel SPORE_BLOSSOM = sporeBlossom();

	/** The first index is the age, the number of the icon as well. */
	public static final QuadModel[][] SHELF_MUSHROOM = {shelfMushroomSmall().inAllDirections(), shelfMushroomBig().inAllDirections()};

	/** Icon 0 is the carpet, 1 a tall side and 2 a short side. */
	public static final QuadModel PALE_MOSS_CARPET = box(new QuadModel(), 0, 0, 0, 16, 1, 16, 0);
	public static final QuadModel[] PALE_MOSS_CARPET_TALL_SIDE = new QuadModel().face(NORTH, 0, 0, 0.1D, 16, 16, 0.1D, 1, 16, 0, 0, 16).face(SOUTH, 0, 0, 0.1D, 16, 16, 0.1D, 1, 0, 0, 16, 16).inAllDirections();
	public static final QuadModel[] PALE_MOSS_CARPET_SHORT_SIDE = new QuadModel().face(NORTH, 0, 0, 0.1D, 16, 16, 0.1D, 2, 16, 0, 0, 16).face(SOUTH, 0, 0, 0.1D, 16, 16, 0.1D, 2, 0, 0, 16, 16).inAllDirections();

	/** Icon 0 is the icicle, 1 the ice on the sides and 2 the ice at the top. */
	public static final QuadModel ICICLE_HANGING = CROSS;
	public static final QuadModel ICICLE_STANDING = new QuadModel().cross(0, 0).rotateZ(180, 8, 8);
	public static final QuadModel ICICLE_HANGING_ATTACHED = icicleShell().add(ICICLE_HANGING);
	public static final QuadModel ICICLE_STANDING_ATTACHED = icicleShell().rotateX(180, 8, 8).add(ICICLE_STANDING);

	private PlantModels() {
	}

	/**
	 * Adds a box where each side has the part of the texture that is at the same position.
	 */
	private static QuadModel box(QuadModel model, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int icon) {
		return model.face(DOWN, minX, minY, minZ, maxX, maxY, maxZ, icon, minX, 16 - maxZ, maxX, 16 - minZ)
				.face(UP, minX, minY, minZ, maxX, maxY, maxZ, icon, minX, minZ, maxX, maxZ)
				.face(NORTH, minX, minY, minZ, maxX, maxY, maxZ, icon, 16 - maxX, 16 - maxY, 16 - minX, 16 - minY)
				.face(SOUTH, minX, minY, minZ, maxX, maxY, maxZ, icon, minX, 16 - maxY, maxX, 16 - minY)
				.face(WEST, minX, minY, minZ, maxX, maxY, maxZ, icon, minZ, 16 - maxY, maxZ, 16 - minY)
				.face(EAST, minX, minY, minZ, maxX, maxY, maxZ, icon, 16 - maxZ, 16 - maxY, 16 - minZ, 16 - minY);
	}

	private static QuadModel[][] leafLitter() {
		double[][][] areas = {{{0, 0, 8, 8}}, {{0, 0, 8, 16}}, {{0, 0, 8, 16}, {8, 8, 16, 16}}, {{0, 0, 16, 16}}};
		QuadModel[][] models = new QuadModel[areas.length][];
		for (int i = 0; i < areas.length; i++) {
			QuadModel model = new QuadModel();
			for (double[] area : areas[i]) {
				model.face(UP, area[0], 0.25D, area[1], area[2], 0.25D, area[3], 0, area[0], area[1], area[2], area[3]);
				model.face(DOWN, area[0], 0.25D, area[1], area[2], 0.25D, area[3], 0, area[0], area[3], area[2], area[1]);
			}
			models[i] = model.tinted().inAllDirections();
		}
		return models;
	}

	private static QuadModel[][] flowerBed() {
		//X and Z of the petals, their height and the positions of the stems
		double[][] flowers = {{0, 0, 2.99D, 1.485D, 5.445D, 4.49D, 1.52D, 6.435D, 6.505D}, {0, 8, 1, 4.525D, 11.536D},
				{8, 8, 2, 9.475D, 9.475D, 11.99D, 13.97D, 14.496D, 10.465D}, {8, 0, 2, 11.445D, 3.505D}};
		QuadModel[][] models = new QuadModel[flowers.length][];
		QuadModel model = new QuadModel();
		for (int i = 0; i < flowers.length; i++) {
			double[] flower = flowers[i];
			double x = flower[0];
			double z = flower[1];
			double height = flower[2];
			model.face(UP, x, height, z, x + 8, height, z + 8, 0, x, z, x + 8, z + 8);
			model.face(DOWN, x, height, z, x + 8, height, z + 8, 0, x, z + 8, x + 8, z);
			QuadModel stems = new QuadModel();
			for (int stem = 3; stem < flower.length; stem += 2) {
				stems.cross(flower[stem], flower[stem + 1], 1, 0, height, 1, 0, 7 - Math.round(height), 1, 7);
			}
			model.add(stems.tinted());
			models[i] = new QuadModel().add(model).inAllDirections();
		}
		return models;
	}

	private static QuadModel[] pitcherCropLower() {
		QuadModel[] models = new QuadModel[5];
		for (int age = 0; age < models.length; age++) {
			double min = age == 0 ? 5 : 3;
			double max = 16 - min;
			double height = age == 0 ? 3 : 5;
			double maxV = age == 0 ? 14 : 16;
			double minU = 3;
			double maxU = age == 0 ? 9 : 13;
			QuadModel model = new QuadModel();
			model.face(UP, min, -1, min, max, height, max, 1, min, min, max, max);
			model.face(DOWN, min, -1, min, max, height, max, 2, min, min, max, max);
			model.face(NORTH, min, -1, min, max, height, max, 0, minU, 10, maxU, maxV);
			model.face(SOUTH, min, -1, min, max, height, max, 0, minU, 10, maxU, maxV);
			model.face(WEST, min, -1, min, max, height, max, 0, minU, 10, maxU, maxV);
			model.face(EAST, min, -1, min, max, height, max, 0, minU, 10, maxU, maxV);
			if (age > 0) {
				model.cross(age < 3 ? 5 : 0, 2 + age);
			}
			models[age] = model;
		}
		return models;
	}

	private static QuadModel smallDripleafUpper() {
		QuadModel model = new QuadModel();
		model.face(DOWN, 8, 3, 8, 15, 3, 15, 0, 8, 0, 0, 8).face(UP, 8, 3, 8, 15, 3, 15, 0, 8, 8, 0, 0);
		model.face(DOWN, 1, 8.02D, 1, 8, 8.02D, 8, 0, 0, 8, 8, 0).face(UP, 1, 8.02D, 1, 8, 8.02D, 8, 0, 0, 0, 8, 8);
		model.face(DOWN, 1, 12.02D, 8, 8, 12.02D, 15, 0, 8, 0, 0, 8, 3).face(UP, 1, 12.02D, 8, 8, 12.02D, 15, 0, 0, 0, 8, 8, 3);
		double[][] leaves = {{8, 2, 8}, {1, 7.02D, 1}, {1, 11.02D, 8}};
		for (double[] leaf : leaves) {
			model.face(EAST, leaf[0], leaf[1], leaf[2], leaf[0] + 7, leaf[1] + 1, leaf[2] + 7, 1, 0, 0, 8, 1);
			model.face(WEST, leaf[0], leaf[1], leaf[2], leaf[0] + 7, leaf[1] + 1, leaf[2] + 7, 1, 0, 0, 8, 1);
			model.face(NORTH, leaf[0], leaf[1], leaf[2], leaf[0] + 7, leaf[1] + 1, leaf[2] + 7, 1, 0, 0, 8, 1);
			model.face(SOUTH, leaf[0], leaf[1], leaf[2], leaf[0] + 7, leaf[1] + 1, leaf[2] + 7, 1, 0, 0, 8, 1);
		}
		return model.unshaded().cross(8, 8, 7, 0, 14, 2, 4, 0, 12, 14);
	}

	private static QuadModel bigDripleafStem(double height, int icon) {
		return new QuadModel().cross(8, 12, 6 * Math.sqrt(2), 0, height, icon, 3, 0, 14, 16);
	}

	private static QuadModel bigDripleaf(double tilt) {
		QuadModel leaf = new QuadModel();
		boolean tilted = tilt != 0;
		leaf.face(UP, 0, 15, 0, 16, 15, 16, 0, 0, 0, 16, 16);
		leaf.face(DOWN, 0, 15, 0, 16, 15, 16, 0, tilted ? 16 : 0, 16, tilted ? 0 : 16, 0);
		leaf.face(NORTH, 0, 11, 0, 16, 15, 0.002D, 1, 0, 0, 16, 4);
		leaf.face(SOUTH, 0, 11, 0, 16, 15, 0.002D, 1, tilted ? 0 : 16, 0, tilted ? 16 : 0, 4);
		for (double x = 0; x <= 16; x += 16) {
			leaf.face(EAST, x, 11, 0, x, 15, 16, 2, 16, 0, 0, 4);
			leaf.face(WEST, x, 11, 0, x, 15, 16, 2, 0, 0, 16, 4);
		}
		return leaf.unshaded().rotateX(tilt, 15, 16).add(bigDripleafStem(15, 3));
	}

	private static QuadModel sporeBlossom() {
		QuadModel model = new QuadModel();
		model.face(DOWN, 1, 15.9D, 1, 15, 15.9D, 15, 1, 1, 1, 15, 15).face(UP, 1, 15.9D, 1, 15, 15.9D, 15, 1, 1, 1, 15, 15);
		model.add(new QuadModel().face(UP, 8, 15.7D, 0, 24, 15.7D, 16, 0, 0, 0, 16, 16, 1).face(DOWN, 8, 15.7D, 0, 24, 15.7D, 16, 0, 0, 16, 16, 0, 3).rotateZ(-22.5D, 8, 16));
		model.add(new QuadModel().face(UP, -8, 15.7D, 0, 8, 15.7D, 16, 0, 0, 0, 16, 16, 3).face(DOWN, -8, 15.7D, 0, 8, 15.7D, 16, 0, 0, 16, 16, 0, 1).rotateZ(22.5D, 8, 16));
		model.add(new QuadModel().face(UP, 0, 15.7D, 8, 16, 15.7D, 24, 0, 16, 16, 0, 0).face(DOWN, 0, 15.7D, 8, 16, 15.7D, 24, 0, 16, 0, 0, 16).rotateX(22.5D, 16, 8));
		model.add(new QuadModel().face(UP, 0, 15.7D, -8, 16, 15.7D, 8, 0, 0, 0, 16, 16).face(DOWN, 0, 15.7D, -8, 16, 15.7D, 8, 0, 0, 16, 16, 0).rotateX(-22.5D, 16, 8));
		return model.unshaded();
	}

	private static QuadModel shelfMushroomSmall() {
		QuadModel model = new QuadModel();
		model.face(NORTH, 3, 9, 9, 13, 11, 16, 0, 5, 2, 10, 3).face(EAST, 3, 9, 9, 13, 11, 16, 0, 5, 0, 8.5D, 1).face(SOUTH, 3, 9, 9, 13, 11, 16, 0, 5, 3, 10, 4);
		model.face(WEST, 3, 9, 9, 13, 11, 16, 0, 5, 1, 8.5D, 2).face(UP, 3, 9, 9, 13, 11, 16, 0, 5, 3.5D, 0, 0).face(DOWN, 3, 9, 9, 13, 11, 16, 0, 5, 3.5D, 0, 7);
		model.face(NORTH, 5, 8, 12, 11, 9, 16, 0, 5, 5, 8, 5.5D).face(EAST, 5, 8, 12, 11, 9, 16, 0, 5, 4, 7, 4.5D).face(SOUTH, 5, 8, 12, 11, 9, 16, 0, 5, 5.5D, 8, 6);
		model.face(WEST, 5, 8, 12, 11, 9, 16, 0, 5, 4.5D, 7, 5).face(UP, 5, 8, 12, 11, 9, 16, 0, 3, 9, 0, 7).face(DOWN, 5, 8, 12, 11, 9, 16, 0, 3, 9, 0, 11);
		return model;
	}

	private static QuadModel shelfMushroomBig() {
		QuadModel model = new QuadModel();
		model.face(NORTH, 1, 8, 6, 15, 11, 16, 1, 7, 3, 14, 4.5D).face(EAST, 1, 8, 6, 15, 11, 16, 1, 7, 0, 12, 1.5D).face(SOUTH, 1, 8, 6, 15, 11, 16, 1, 7, 4.5D, 14, 6);
		model.face(WEST, 1, 8, 6, 15, 11, 16, 1, 7, 1.5D, 12, 3).face(UP, 1, 8, 6, 15, 11, 16, 1, 7, 5, 0, 0).face(DOWN, 1, 8, 6, 15, 11, 16, 1, 7, 5, 0, 10);
		model.face(NORTH, 4, 6, 10, 12, 8, 16, 1, 4, 12, 8, 13).face(EAST, 4, 6, 10, 12, 8, 16, 1, 4, 10, 7, 11).face(SOUTH, 4, 6, 10, 12, 8, 16, 1, 4, 13, 8, 14);
		model.face(WEST, 4, 6, 10, 12, 8, 16, 1, 4, 11, 7, 12).face(UP, 4, 6, 10, 12, 8, 16, 1, 4, 13, 0, 10).face(DOWN, 4, 6, 10, 12, 8, 16, 1, 4, 13, 0, 16);
		return model;
	}

	private static QuadModel icicleShell() {
		QuadModel model = new QuadModel();
		model.face(UP, 0, 15.9D, 0, 16, 16, 16, 2, 0, 0, 16, 16).face(DOWN, 0, 15.9D, 0, 16, 16, 16, 2, 0, 0, 16, 16);
		for (QuadModel side : new QuadModel().face(NORTH, 0, 0, 0, 16, 16, 0.1D, 1, 0, 0, 16, 16).face(SOUTH, 0, 0, 0, 16, 16, 0.1D, 1, 16, 0, 0, 16).inAllDirections()) {
			model.add(side);
		}
		return model;
	}
}
