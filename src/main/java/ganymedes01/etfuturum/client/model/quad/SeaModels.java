package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;
import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.UP;

/**
 * The shapes of the blocks that grow in the sea. If nothing else is said, icon 0 is the only texture.
 */
public final class SeaModels {

	private static final double FAN_ANGLE = 22.5D;

	public static final QuadModel CROSS = new QuadModel().cross(0, 0);
	/** Uses icon 1. */
	public static final QuadModel KELP_STEM = new QuadModel().cross(0, 1);
	public static final QuadModel SEAGRASS = seagrass(0);
	/** Uses icon 1. */
	public static final QuadModel TALL_SEAGRASS_TOP = seagrass(1);
	public static final QuadModel CORAL_FAN = coralFan();
	/** One for each direction the fan points in, in the order north, east, south and west. */
	public static final QuadModel[] CORAL_WALL_FAN = coralWallFan().inAllDirections();

	/** The position and height of each pickle, the first index is the number of pickles minus 1. */
	private static final double[][][] PICKLES = {
			{{6, 6, 6}},
			{{3, 3, 6}, {8, 8, 4}},
			{{6, 9, 6}, {2, 2, 4}, {8, 4, 6}},
			{{2, 2, 6}, {9, 10, 4}, {9, 2, 6}, {2, 8, 7}}
	};
	/** The first index is the number of pickles minus 1. */
	public static final QuadModel[] SEA_PICKLES = seaPickles(true);
	/** Out of water they don't have the glowing part. */
	public static final QuadModel[] DRY_SEA_PICKLES = seaPickles(false);

	private SeaModels() {
	}

	private static QuadModel seagrass(int icon) {
		QuadModel planes = new QuadModel().planeX(0, 0, 16, 16, 4, icon, 0, 0, 16, 16).planeX(0, 0, 16, 16, 12, icon, 0, 0, 16, 16).unshaded();
		return planes.add(planes.turned(1));
	}

	private static QuadModel coralFan() {
		QuadModel east = new QuadModel().face(UP, 8, 0, 0, 24, 0, 16, 0, 0, 0, 16, 16, 1).face(DOWN, 8, 0, 0, 24, 0, 16, 0, 0, 16, 16, 0, 3).rotateZ(FAN_ANGLE, 8, 0);
		QuadModel west = new QuadModel().face(UP, -8, 0, 0, 8, 0, 16, 0, 0, 0, 16, 16, 3).face(DOWN, -8, 0, 0, 8, 0, 16, 0, 0, 16, 16, 0, 1).rotateZ(-FAN_ANGLE, 8, 0);
		QuadModel south = new QuadModel().face(UP, 0, 0, 8, 16, 0, 24, 0, 16, 16, 0, 0).face(DOWN, 0, 0, 8, 16, 0, 24, 0, 16, 0, 0, 16).rotateX(-FAN_ANGLE, 0, 8);
		QuadModel north = new QuadModel().face(UP, 0, 0, -8, 16, 0, 8, 0, 0, 0, 16, 16).face(DOWN, 0, 0, -8, 16, 0, 8, 0, 0, 16, 16, 0).rotateX(FAN_ANGLE, 0, 8);
		return east.add(west).add(south).add(north).unshaded();
	}

	private static QuadModel coralWallFan() {
		return coralWallFanHalf(FAN_ANGLE).add(coralWallFanHalf(-FAN_ANGLE)).unshaded();
	}

	/**
	 * The planes are stretched so that they still reach from one side of the block to the other after the rotation.
	 */
	private static QuadModel coralWallFanHalf(double angle) {
		double stretch = 1 / Math.cos(Math.toRadians(angle));
		double minZ = 14 - 14 * stretch;
		double maxZ = 14 + 2 * stretch;
		return new QuadModel().face(UP, 0, 8, minZ, 16, 8, maxZ, 0, 0, 0, 16, 16).face(DOWN, 0, 8, minZ, 16, 8, maxZ, 0, 16, 16, 0, 0).rotateX(angle, 8, 14);
	}

	private static QuadModel[] seaPickles(boolean glowing) {
		QuadModel[] models = new QuadModel[PICKLES.length];
		for (int i = 0; i < models.length; i++) {
			models[i] = new QuadModel();
			for (double[] pickle : PICKLES[i]) {
				addSeaPickle(models[i], pickle[0], pickle[1], pickle[2], glowing);
			}
		}
		return models;
	}

	private static void addSeaPickle(QuadModel model, double x, double z, double height, boolean glowing) {
		double bottom = 5 + height;
		model.box(x, 0, z, x + 4, height, z + 4, uv(0, 8, 1, 12, 5), uv(0, 4, 1, 8, 5), uv(0, 4, 5, 8, bottom), uv(0, 0, 5, 4, bottom), uv(0, 8, 5, 12, bottom), uv(0, 12, 5, 16, bottom));
		model.face(UP, x, height - 0.05D, z, x + 4, height - 0.05D, z + 4, 0, 8, 1, 12, 5);
		if (glowing) {
			QuadModel tip = new QuadModel().planeX(x + 1.5D, height - 0.8D, x + 2.5D, height + 2.7D, z + 2, 0, 1, 0, 3, 5);
			QuadModel other = new QuadModel().planeX(x + 1.5D, height - 0.8D, x + 2.5D, height + 2.7D, z + 2, 0, 13, 0, 15, 5).rotateY(90, x + 2, z + 2, false);
			model.add(tip.add(other).rotateY(45, x + 2, z + 2, true).unshaded());
		}
	}
}
