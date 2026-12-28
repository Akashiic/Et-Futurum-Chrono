package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;

/**
 * The shapes of candles, signs, shelves and other furniture. An array with four models has one for each direction, in the order north, east,
 * south and west.
 */
public final class FurnitureModels {

	/** The first index is the number of candles minus 1. Icon 0 is the candle. */
	public static final QuadModel[] CANDLES = {
			candle(new QuadModel(), 8, 0, 8, 6, 0),
			candle(candle(new QuadModel(), 6, 0, 8, 5, 0), 10, 0, 7, 6, 0),
			candle(candle(candle(new QuadModel(), 8, 0, 10, 3, 0), 6, 0, 8, 5, 0), 9, 0, 7, 6, 0),
			candle(candle(candle(candle(new QuadModel(), 7, 0, 9, 3, 0), 10, 0, 9, 5, 0), 6, 0, 6, 5, 0), 9, 0, 6, 6, 0)};
	/** Icon 0 to 2 are the bottom, top and side of the cake, 3 is the candle. */
	public static final QuadModel CANDLE_CAKE = candle(new QuadModel()
			.box(1, 0, 1, 15, 8, 15, uv(0, 1, 1, 15, 15), uv(1, 1, 1, 15, 15), uv(2, 1, 8, 15, 16), uv(2, 1, 8, 15, 16), uv(2, 1, 8, 15, 16), uv(2, 1, 8, 15, 16)), 8, 8, 8, 6, 3);

	/** A sign that hangs from two chains, for each of the 16 rotations clockwise from south. Icon 0 is the sign. */
	public static final QuadModel[] HANGING_SIGN_STRAIGHT = hangingSignRotations(false);
	/** The same with chains that meet in the middle. */
	public static final QuadModel[] HANGING_SIGN_ATTACHED = hangingSignRotations(true);
	public static final QuadModel[] HANGING_SIGN_WALL = hangingSignWall().turned(2).inAllDirections();

	/** Icon 0 is the shelf. */
	public static final QuadModel[] SHELF_BODY = shelfBody().inAllDirections();
	public static final QuadModel SHELF_ITEM = shelfItem();
	/** The back of the shelf. The first index is 0 without power, else 1 for a single shelf, 2 for the left one of a row, 3 for the middle and 4 for the right. */
	public static final QuadModel[][] SHELF_BACK = {
			shelfBack(0, 2).inAllDirections(), shelfBack(8, 12).inAllDirections(), shelfBack(0, 8).inAllDirections(), shelfBack(0, 12).inAllDirections(), shelfBack(8, 8).inAllDirections()};

	/** The first index is 0 on the floor, 1 on the ceiling, 2 on a wall and 3 between two walls. Icon 0 is the bar, icon 1 are the posts. */
	public static final QuadModel[][] BELL_FRAME = {
			bellFloor().inAllDirections(), bellCeiling().inAllDirections(), bellWall().turned(3).inAllDirections(), bellBetweenWalls().turned(3).inAllDirections()};
	/** Icon 0 is the texture of the bell. */
	public static final QuadModel BELL_BODY = new QuadModel()
			.entityBox(0, 32, 0, 0, 5, 6, 5, 6, 7, 6, 0)
			.entityBox(0, 32, 0, 13, 4, 4, 4, 8, 2, 8, 0);

	/** The first index is 1 if it is lit. Icon 0 are the logs, 1 the embers and 2 the fire. */
	public static final QuadModel[][] CAMPFIRE = {campfireUnlit().turned(2).inAllDirections(), campfireLit().turned(2).inAllDirections()};

	/** The first index has a bit for each slot that has a book. Icon 0 is the front without books, 1 the front with books, 2 the side and 3 the top. */
	public static final QuadModel[][] CHISELED_BOOKSHELF = chiseledBookshelf();

	/**
	 * The first index is 0 normally, 1 with power and 2 while crafting. The second one is the orientation: 0 to 3 has the front on the bottom and the
	 * top to one of the directions, 4 to 7 the front at the top, 8 to 11 has the front to one of the directions. The icons are bottom, top, north,
	 * south, west and east, then top, south, west and east with power, and top, north, west and east while crafting.
	 */
	public static final QuadModel[][] CRAFTER = {crafter(1, 2, 3, 4, 5), crafter(6, 2, 7, 8, 9), crafter(10, 11, 7, 12, 13)};

	/** Icon 0 is the texture of everything but the sides. */
	public static final QuadModel DECORATED_POT_BASE = decoratedPotBase();
	/** Icon 0 to 3 are the back, left, right and front. */
	public static final QuadModel DECORATED_POT_SIDES = decoratedPotSides();

	/** The first index is 0 on the floor, 1 on a wall and 2 on the ceiling. Icon 0 is the leg, 1 the pivot, 2 the round side and 3 the flat side. */
	public static final QuadModel[][] GRINDSTONE = {
			grindstone().inAllDirections(), grindstone().rotateX(-90, 8, 8).inAllDirections(), grindstone().rotateX(180, 8, 8).turned(2).inAllDirections()};

	/** Icon 0 is the core. */
	public static final QuadModel HEAVY_CORE = heavyCore();

	/** Icon 0 is the base, 1 the bottom, 2 the front, 3 the sides and 4 the top. */
	public static final QuadModel[] LECTERN = lectern().inAllDirections();

	/** Icon 0 is the snow. The sides can also be seen from inside. */
	public static final QuadModel POWDER_SNOW = powderSnow();

	/** Icon 0 is the top, 1 the side and 2 the bottom. */
	public static final QuadModel SCAFFOLDING = scaffoldingStable();
	/** With a second platform at the bottom. */
	public static final QuadModel SCAFFOLDING_BOTTOM = scaffoldingUnstable();

	/** Icon 0 is the bed. The direction is the one from the foot to the head. */
	public static final QuadModel[] STRAW_BED_HEAD = strawBedHead().turned(2).inAllDirections();
	public static final QuadModel[] STRAW_BED_FOOT = strawBedFoot().turned(2).inAllDirections();

	public static final QuadModel STRAW_BED_ITEM = STRAW_BED_HEAD[0].turned(0).translate(0, 4, -8).add(STRAW_BED_FOOT[0].turned(0).translate(0, 4, 8)).scale(0.55D);

	/** The first index is the pose: standing, sitting, running and star. Icon 0 is the texture of the golem. */
	public static final QuadModel[][] COPPER_GOLEM_STATUE = {
			golemStanding().inAllDirections(), golemSitting().inAllDirections(), golemRunning().inAllDirections(), golemStar().inAllDirections()};

	private FurnitureModels() {
	}

	private static QuadModel candle(QuadModel model, double x, double y, double z, double height, int icon) {
		double[] side = uv(icon, 0, 8, 2, 8 + height);
		model.box(x - 1, y, z - 1, x + 1, y + height, z + 1, uv(icon, 0, 14, 2, 16), uv(icon, 0, 6, 2, 8), side, side, side, side);
		double wick = y + height;
		for (int angle = -45; angle <= 45; angle += 90) {
			model.add(new QuadModel().planeX(x - 0.5D, wick, x + 0.5D, wick + 1, z, icon, 0, 5, 1, 6).rotateY(angle, x, z, false));
		}
		return model;
	}

	private static QuadModel[] hangingSignRotations(boolean attached) {
		QuadModel[] models = new QuadModel[16];
		for (int i = 0; i < models.length; i++) {
			models[i] = (attached ? hangingSignAttached() : hangingSignStraight()).rotateY(-22.5D * i, 8, 8, false);
		}
		return models;
	}

	private static QuadModel shelfBack(double u, double v) {
		return new QuadModel().face(NORTH, 0, 4, 13, 16, 12, 13, 0, u, v, u + 8, v + 4);
	}

	private static QuadModel[][] chiseledBookshelf() {
		double[] slots = {0, 6, 11, 16};
		QuadModel[][] models = new QuadModel[64][];
		for (int books = 0; books < models.length; books++) {
			QuadModel model = new QuadModel()
					.box(0, 0, 0, 16, 16, 16, uv(3, 0, 0, 16, 16), uv(3, 0, 0, 16, 16), null, uv(2, 0, 0, 16, 16), uv(2, 0, 0, 16, 16), uv(2, 0, 0, 16, 16));
			for (int slot = 0; slot < 6; slot++) {
				double u1 = slots[slot % 3];
				double u2 = slots[slot % 3 + 1];
				double v = slot / 3 * 8;
				model.face(NORTH, 16 - u2, 8 - v, 0, 16 - u1, 16 - v, 0, books >> slot & 1, u1, v, u2, v + 8);
			}
			models[books] = model.inAllDirections();
		}
		return models;
	}

	private static QuadModel[] crafter(int top, int north, int south, int west, int east) {
		QuadModel model = new QuadModel()
				.box(0, 0, 0, 16, 16, 16, uv(0, 0, 0, 16, 16), uv(top, 0, 0, 16, 16, 2), uv(north, 0, 0, 16, 16), uv(south, 0, 0, 16, 16), uv(west, 0, 0, 16, 16), uv(east, 0, 0, 16, 16));
		QuadModel[] models = new QuadModel[12];
		System.arraycopy(model.turned(0).rotateX(-90, 8, 8).inAllDirections(), 0, models, 0, 4);
		System.arraycopy(model.turned(0).rotateX(90, 8, 8).turned(2).inAllDirections(), 0, models, 4, 4);
		System.arraycopy(model.inAllDirections(), 0, models, 8, 4);
		return models;
	}

	private static QuadModel decoratedPotBase() {
		return new QuadModel()
				.entityBox(0, 32, 0, 0, 4, 17, 4, 8, 3, 8, -0.1D)
				.entityBox(0, 32, 0, 5, 5, 20, 5, 6, 1, 6, 0.2D)
				.pose(0, 37, 16, Math.PI, 0, 0)
				.box(1, 0, 1, 15, 16, 15, uv(0, 0, 6.5D, 7, 13.5D), uv(0, 14, 13.5D, 7, 6.5D));
	}

	private static QuadModel decoratedPotSides() {
		return new QuadModel()
				.box(1, 0, 1, 15, 16, 15, null, null, uv(0, 1, 0, 15, 16), uv(3, 1, 0, 15, 16), uv(1, 1, 0, 15, 16), uv(2, 1, 0, 15, 16));
	}

	/**
	 * The model of the entity is upside down and has its center at the origin.
	 */
	private static QuadModel golem(QuadModel model) {
		return model.rotateZ(180, 0, 0).translate(8, 0, 8).entityShaded();
	}

	private static QuadModel hangingSignWall() {
		return new QuadModel()
			.add(new QuadModel().box(1, 0, 7, 15, 10, 9, uv(0, 1, 13, 8, 14), uv(0, 1, 7, 8, 8), uv(0, 9, 8, 16, 13), uv(0, 1, 8, 8, 13), uv(0, 0, 8, 1, 13), uv(0, 8, 8, 9, 13)))
			.add(new QuadModel().box(0, 14, 6, 16, 16, 10, uv(0, 8, 4.5, 0, 6.5), uv(0, 0, 0, 8, 2), uv(0, 0, 3.5, 8, 4.5), uv(0, 0, 2, 8, 3), uv(0, 8, 3.5, 10, 4.5), uv(0, 8, 2, 10, 3)))
			.add(new QuadModel().box(1.5, 10, 8, 4.5, 12, 8, null, null, uv(0, 12.5, 5.5, 11, 6.5), uv(0, 11, 5.5, 12.5, 6.5)).rotateY(45, 3, 8, false))
			.add(new QuadModel().box(1.5, 11, 8, 4.5, 14, 8, null, null, uv(0, 15.5, 4.5, 14, 6), uv(0, 14, 4.5, 15.5, 6)).rotateY(-45, 3, 8, false))
			.add(new QuadModel().box(11.5, 10, 8, 14.5, 12, 8, null, null, uv(0, 12.5, 5.5, 11, 6.5), uv(0, 11, 5.5, 12.5, 6.5)).rotateY(45, 13, 8, false))
			.add(new QuadModel().box(11.5, 11, 8, 14.5, 14, 8, null, null, uv(0, 15.5, 4.5, 14, 6), uv(0, 14, 4.5, 15.5, 6)).rotateY(-45, 13, 8, false));
	}

	private static QuadModel hangingSignStraight() {
		return new QuadModel()
			.box(1, 0, 7, 15, 10, 9, uv(0, 1, 13, 8, 14), uv(0, 1, 7, 8, 8), uv(0, 9, 8, 16, 13), uv(0, 1, 8, 8, 13), uv(0, 0, 8, 1, 13), uv(0, 8, 8, 9, 13))
			.add(new QuadModel().box(2.9645, 10, 4.4645, 5.9645, 16, 4.4645, null, null, uv(0, 12.5, 3.5, 11, 6.5), uv(0, 11, 3.5, 12.5, 6.5)).rotateY(45, 8, 8, false))
			.add(new QuadModel().box(2.9645, 11, 11.5355, 5.9645, 15, 11.5355, null, null, uv(0, 15.5, 4, 14, 6), uv(0, 14, 4, 15.5, 6)).rotateY(-45, 8, 8, false))
			.add(new QuadModel().box(10.0355, 10, 11.5355, 13.0355, 16, 11.5355, null, null, uv(0, 12.5, 3.5, 11, 6.5), uv(0, 11, 3.5, 12.5, 6.5)).rotateY(45, 8, 8, false))
			.add(new QuadModel().box(10.0355, 11, 4.4645, 13.0355, 15, 4.4645, null, null, uv(0, 15.5, 4, 14, 6), uv(0, 14, 4, 15.5, 6)).rotateY(-45, 8, 8, false));
	}

	private static QuadModel hangingSignAttached() {
		return new QuadModel()
			.box(1, 0, 7, 15, 10, 9, uv(0, 1, 13, 8, 14), uv(0, 1, 7, 8, 8), uv(0, 9, 8, 16, 13), uv(0, 1, 8, 8, 13), uv(0, 0, 8, 1, 13), uv(0, 8, 8, 9, 13))
			.box(2, 10, 8, 14, 16, 8, null, null, uv(0, 16, 0, 10, 3), uv(0, 10, 0, 16, 3));
	}

	private static QuadModel shelfBody() {
		return new QuadModel()
			.box(0, 0, 13, 16, 16, 16, uv(0, 16, 6, 8, 4.5), uv(0, 16, 5, 8, 3.5), null, uv(0, 8, 0, 16, 8), uv(0, 14.5, 0, 16, 8), uv(0, 8, 0, 9.5, 8))
			.box(0, 0, 11, 16, 4, 13, uv(0, 16, 4.5, 8, 3.5), uv(0, 8, 3.5, 16, 4.5), uv(0, 0, 6, 8, 8), null, uv(0, 5.5, 6, 6.5, 8), uv(0, 1.5, 6, 2.5, 8))
			.box(0, 12, 11, 16, 16, 13, uv(0, 8, 5, 16, 6), uv(0, 16, 6, 8, 5), uv(0, 0, 0, 8, 2), null, uv(0, 5.5, 0, 6.5, 2), uv(0, 1.5, 0, 2.5, 2));
	}

	private static QuadModel shelfItem() {
		return new QuadModel()
			.box(0, 0, 13, 16, 16, 16, uv(0, 16, 6, 8, 4.5), uv(0, 16, 5, 8, 3.5), uv(0, 0, 2, 8, 6), uv(0, 8, 0, 16, 8), uv(0, 14.5, 0, 16, 8), uv(0, 8, 0, 9.5, 8))
			.box(0, 0, 11, 16, 4, 13, uv(0, 16, 4.5, 8, 3.5), uv(0, 8, 3.5, 16, 4.5), uv(0, 0, 6, 8, 8), uv(0, 0, 0, 8, 1), uv(0, 5.5, 6, 6.5, 8), uv(0, 1.5, 6, 2.5, 8))
			.box(0, 12, 11, 16, 16, 13, uv(0, 8, 5, 16, 6), uv(0, 16, 6, 8, 5), uv(0, 0, 0, 8, 2), uv(0, 0, 0, 8, 1), uv(0, 5.5, 0, 6.5, 2), uv(0, 1.5, 0, 2.5, 2));
	}

	private static QuadModel bellFloor() {
		return new QuadModel()
			.box(2, 13, 7, 14, 15, 9, uv(0, 2, 3, 14, 5), uv(0, 2, 3, 14, 5), uv(0, 2, 2, 14, 4), uv(0, 2, 3, 14, 5))
			.box(14, 0, 6, 16, 16, 10, uv(1, 0, 0, 2, 4), uv(1, 0, 0, 2, 4), uv(1, 0, 1, 2, 16), uv(1, 0, 1, 2, 16), uv(1, 0, 1, 4, 16), uv(1, 0, 1, 4, 16))
			.box(0, 0, 6, 2, 16, 10, uv(1, 0, 0, 2, 4), uv(1, 0, 0, 2, 4), uv(1, 0, 1, 2, 16), uv(1, 0, 1, 2, 16), uv(1, 0, 1, 4, 16), uv(1, 0, 1, 4, 16));
	}

	private static QuadModel bellWall() {
		return new QuadModel()
			.box(3, 13, 7, 16, 15, 9, uv(0, 2, 3, 14, 5), uv(0, 2, 3, 14, 5), uv(0, 2, 2, 14, 4), uv(0, 2, 3, 14, 5), uv(0, 5, 4, 7, 6), uv(0, 5, 4, 7, 6));
	}

	private static QuadModel bellCeiling() {
		return new QuadModel()
			.box(7, 13, 7, 9, 16, 9, null, uv(0, 1, 3, 3, 5), uv(0, 7, 2, 9, 5), uv(0, 6, 2, 8, 5), uv(0, 4, 2, 6, 5), uv(0, 1, 2, 3, 5));
	}

	private static QuadModel bellBetweenWalls() {
		return new QuadModel()
			.box(0, 13, 7, 16, 15, 9, uv(0, 2, 3, 14, 5), uv(0, 2, 3, 14, 5), uv(0, 2, 2, 14, 4), uv(0, 2, 3, 14, 5), uv(0, 5, 4, 7, 6), uv(0, 5, 4, 7, 6));
	}

	private static QuadModel campfireLit() {
		return new QuadModel()
			.box(1, 0, 0, 5, 4, 16, uv(0, 0, 0, 16, 4, 1), uv(0, 0, 0, 16, 4, 1), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8), uv(0, 16, 0, 0, 4), uv(1, 0, 1, 16, 5))
			.box(0, 3, 11, 16, 7, 15, uv(1, 0, 4, 16, 8), uv(0, 0, 0, 16, 4, 2), uv(1, 16, 0, 0, 4), uv(1, 0, 0, 16, 4), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8))
			.box(11, 0, 0, 15, 4, 16, uv(0, 0, 0, 16, 4, 1), uv(0, 0, 0, 16, 4, 1), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8), uv(1, 16, 1, 0, 5), uv(0, 0, 0, 16, 4))
			.box(0, 3, 1, 16, 7, 5, uv(1, 0, 4, 16, 8), uv(0, 0, 0, 16, 4, 2), uv(1, 0, 0, 16, 4), uv(1, 16, 0, 0, 4), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8))
			.box(5, 0, 0, 11, 1, 16, uv(0, 0, 8, 16, 14, 1), uv(1, 0, 8, 16, 14, 1), uv(0, 0, 15, 6, 16), uv(0, 10, 15, 16, 16))
			.add(new QuadModel().box(0.8, 1, 8, 15.2, 17, 8, null, null, uv(2, 0, 0, 16, 16), uv(2, 0, 0, 16, 16)).rotateY(45, 8, 8, true))
			.add(new QuadModel().box(8, 1, 0.8, 8, 17, 15.2, null, null, null, null, uv(2, 0, 0, 16, 16), uv(2, 0, 0, 16, 16)).rotateY(45, 8, 8, true));
	}

	private static QuadModel campfireUnlit() {
		return new QuadModel()
			.box(1, 0, 0, 5, 4, 16, uv(0, 0, 0, 16, 4, 1), uv(0, 0, 0, 16, 4, 1), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8), uv(0, 16, 0, 0, 4), uv(0, 0, 1, 16, 5))
			.box(0, 3, 11, 16, 7, 15, uv(0, 0, 0, 16, 4), uv(0, 0, 0, 16, 4, 2), uv(0, 16, 0, 0, 4), uv(0, 0, 0, 16, 4), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8))
			.box(11, 0, 0, 15, 4, 16, uv(0, 0, 0, 16, 4, 1), uv(0, 0, 0, 16, 4, 1), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8), uv(0, 16, 1, 0, 5), uv(0, 0, 0, 16, 4))
			.box(0, 3, 1, 16, 7, 5, uv(0, 0, 0, 16, 4), uv(0, 0, 0, 16, 4, 2), uv(0, 0, 0, 16, 4), uv(0, 16, 0, 0, 4), uv(0, 0, 4, 4, 8), uv(0, 0, 4, 4, 8))
			.box(5, 0, 0, 11, 1, 16, uv(0, 0, 8, 16, 14, 1), uv(0, 0, 8, 16, 14, 1), uv(0, 0, 15, 6, 16), uv(0, 10, 15, 16, 16));
	}

	private static QuadModel heavyCore() {
		return new QuadModel()
			.box(4, 0, 4, 12, 8, 12, uv(0, 8, 0, 16, 8), uv(0, 0, 0, 8, 8), uv(0, 0, 8, 8, 16), uv(0, 0, 8, 8, 16), uv(0, 0, 8, 8, 16), uv(0, 0, 8, 8, 16));
	}

	private static QuadModel powderSnow() {
		return new QuadModel()
			.box(0, 15.998, 0, 16, 16, 16, uv(0, 0, 16, 16, 0), uv(0, 0, 0, 16, 16))
			.box(0, 0, 0, 16, 0.002, 16, uv(0, 0, 0, 16, 16), uv(0, 0, 16, 16, 0))
			.box(0, 0, 0, 16, 16, 0.002, null, null, uv(0, 0, 0, 16, 16), uv(0, 16, 0, 0, 16))
			.box(0, 0, 15.998, 16, 16, 16, null, null, uv(0, 16, 0, 0, 16), uv(0, 0, 0, 16, 16))
			.box(0, 0, 0, 0.002, 16, 16, null, null, null, null, uv(0, 0, 0, 16, 16), uv(0, 16, 0, 0, 16))
			.box(15.998, 0, 0, 16, 16, 16, null, null, null, null, uv(0, 16, 0, 0, 16), uv(0, 0, 0, 16, 16));
	}

	private static QuadModel lectern() {
		return new QuadModel()
			.box(0, 0, 0, 16, 2, 16, uv(1, 0, 0, 16, 16), uv(0, 0, 0, 16, 16, 2), uv(0, 0, 14, 16, 16), uv(0, 0, 6, 16, 8), uv(0, 0, 6, 16, 8), uv(0, 0, 6, 16, 8))
			.box(4, 2, 4, 12, 15, 12, null, null, uv(2, 0, 0, 8, 13), uv(2, 8, 3, 16, 16), uv(3, 2, 8, 15, 16, 1), uv(3, 2, 16, 15, 8, 1))
			.add(new QuadModel().box(0.0125, 12, 3, 15.9875, 16, 16, uv(1, 0, 0, 16, 13), uv(4, 0, 1, 16, 14, 2), uv(3, 0, 0, 16, 4), uv(3, 0, 4, 16, 8), uv(3, 0, 4, 13, 8), uv(3, 0, 4, 13, 8)).rotateX(-22.5, 8, 8));
	}

	private static QuadModel grindstone() {
		return new QuadModel()
			.box(12, 0, 6, 14, 7, 10, uv(0, 12, 6, 14, 10), null, uv(0, 2, 9, 4, 16), uv(0, 12, 9, 14, 16), uv(0, 6, 9, 10, 16), uv(0, 10, 16, 6, 9))
			.box(2, 0, 6, 4, 7, 10, uv(0, 2, 6, 4, 10), null, uv(0, 12, 9, 14, 16), uv(0, 2, 9, 4, 16), uv(0, 6, 9, 10, 16), uv(0, 10, 16, 6, 9))
			.box(12, 7, 5, 14, 13, 11, uv(1, 8, 0, 10, 6), uv(1, 8, 0, 10, 6), uv(1, 6, 0, 8, 6), uv(1, 6, 0, 8, 6), null, uv(1, 0, 0, 6, 6))
			.box(2, 7, 5, 4, 13, 11, uv(1, 8, 0, 10, 6), uv(1, 8, 0, 10, 6), uv(1, 6, 0, 8, 6), uv(1, 6, 0, 8, 6), uv(1, 0, 0, 6, 6))
			.box(4, 4, 2, 12, 16, 14, uv(2, 0, 0, 8, 12), uv(2, 0, 0, 8, 12), uv(2, 0, 0, 8, 12), uv(2, 0, 0, 8, 12), uv(3, 0, 0, 12, 12), uv(3, 0, 0, 12, 12));
	}

	private static QuadModel scaffoldingStable() {
		return new QuadModel()
			.box(0, 15.99, 0, 16, 16, 16, uv(0, 0, 16, 16, 0), uv(0, 0, 0, 16, 16))
			.box(0, 0, 0, 2, 16, 2, uv(2, 0, 14, 2, 16), null, uv(1, 14, 0, 16, 16), uv(1, 0, 0, 2, 16), uv(1, 0, 0, 2, 16), uv(1, 14, 0, 16, 16))
			.box(0, 0, 14, 2, 16, 16, uv(2, 0, 0, 2, 2), null, uv(1, 14, 0, 16, 16), uv(1, 0, 0, 2, 16), uv(1, 14, 0, 16, 16), uv(1, 0, 0, 2, 16))
			.box(14, 0, 14, 16, 16, 16, uv(2, 14, 0, 16, 2), null, uv(1, 0, 0, 2, 16), uv(1, 14, 0, 16, 16), uv(1, 14, 0, 16, 16), uv(1, 0, 0, 2, 16))
			.box(14, 0, 0, 16, 16, 2, uv(2, 14, 14, 16, 16), null, uv(1, 0, 0, 2, 16), uv(1, 14, 0, 16, 16), uv(1, 0, 0, 2, 16), uv(1, 14, 0, 16, 16))
			.box(2, 14, 0, 14, 16, 2, uv(2, 2, 14, 14, 16), null, uv(1, 2, 0, 14, 2), uv(1, 2, 2, 14, 4))
			.box(2, 14, 14, 14, 16, 16, uv(2, 2, 0, 14, 2), null, uv(1, 14, 0, 2, 2), uv(1, 2, 0, 14, 2))
			.box(14, 14, 2, 16, 16, 14, uv(2, 14, 2, 16, 14), null, null, null, uv(1, 14, 2, 2, 4), uv(1, 14, 0, 2, 2))
			.box(0, 14, 2, 2, 16, 14, uv(2, 0, 2, 2, 14), null, null, null, uv(1, 14, 0, 2, 2), uv(1, 2, 0, 14, 2));
	}

	private static QuadModel scaffoldingUnstable() {
		return scaffoldingStable()
			.box(0, 1.99, 0, 16, 2, 16, uv(0, 0, 16, 16, 0), uv(0, 0, 0, 16, 16))
			.box(2, 0, 0, 14, 2, 2, uv(2, 2, 14, 14, 16), null, uv(1, 2, 0, 14, 2), uv(1, 2, 2, 14, 4))
			.box(2, 0, 14, 14, 2, 16, uv(2, 2, 0, 14, 2), null, uv(1, 14, 0, 2, 2), uv(1, 2, 0, 14, 2))
			.box(14, 0, 2, 16, 2, 14, uv(2, 14, 2, 16, 14), null, null, null, uv(1, 14, 2, 2, 4), uv(1, 14, 0, 2, 2))
			.box(0, 0, 2, 2, 2, 14, uv(2, 0, 2, 2, 14), null, null, null, uv(1, 14, 0, 2, 2), uv(1, 2, 0, 14, 2));
	}

	private static QuadModel strawBedHead() {
		return new QuadModel()
			.box(0, 0, 0, 16, 4, 8, uv(0, 10, 3.25, 6, 5.25), uv(0, 6, 5.25, 2, 3.25), uv(0, 2, 5.25, 6, 6.25), uv(0, 8, 5.25, 12, 6.25), uv(0, 6, 5.25, 8, 6.25), uv(0, 0, 5.25, 2, 6.25))
			.box(-2, 0.065, 8, 0, 0.065, 16, uv(0, 2, 6.25, 1.5, 8.25), uv(0, 1.5, 8.25, 1, 6.25))
			.box(-2, 4.96, 8, 0, 4.96, 16, uv(0, 11, 0, 10.5, 2), uv(0, 10.5, 2, 10, 0))
			.box(-2, 0.065, 8.025, 0, 4.95, 8.025, null, null, uv(0, 1, 8.25, 1.5, 9.4812), uv(0, 2, 8.25, 1.5, 9.4812))
			.box(-2, 0.065, 15.985, 0, 4.95, 15.985, null, null, uv(0, 10, 3.25, 10.5, 4.4812), uv(0, 10.5, 3.25, 11, 4.4812))
			.box(16, 0.05, 8, 18, 0.05, 16, uv(0, 0.5, 6.25, 1, 8.25), uv(0, 0.5, 8.25, 0, 6.25))
			.box(16, 4.975, 8, 18, 4.975, 16, uv(0, 0.5, 0, 1, 2), uv(0, 0.5, 2, 0, 0))
			.box(16, 0.05, 8, 18, 4.975, 8, null, null, uv(0, 0, 8.25, 0.5, 9.4812), uv(0, 1, 8.25, 0.5, 9.4812))
			.box(16, 0.05, 15.975, 18, 4.975, 15.975, null, null, uv(0, 0, 3.25, 0.5, 4.4813), uv(0, 1, 3.25, 0.5, 4.4813))
			.box(0, 0, 8, 16, 5, 16, uv(0, 10, 0, 6, 2), uv(0, 6, 2, 2, 0), uv(0, 2, 2, 6, 3.25), uv(0, 8, 2, 12, 3.25), uv(0, 6, 2, 8, 3.25), uv(0, 0, 2, 2, 3.25))
			.box(16, 0.05, 0, 19, 0.05, 8, uv(0, 13.5, 4.25, 12.75, 6.25), uv(0, 12.75, 6.25, 12, 4.25))
			.box(-3, 0.065, 0, 0, 0.065, 8, uv(0, 15, 4.25, 14.25, 6.25), uv(0, 14.25, 6.25, 13.5, 4.25));
	}

	private static QuadModel strawBedFoot() {
		return new QuadModel()
			.box(0, 0, 0, 16, 4, 16, uv(0, 12, 6.25, 8, 10.25), uv(0, 8, 10.25, 4, 6.25), uv(0, 4, 10.25, 8, 11.25), null, uv(0, 8, 10.25, 12, 11.25), uv(0, 0, 10.25, 4, 11.25))
			.box(0, 0.125, -3, 16, 0.125, 0, uv(0, 0, 12.75, 4, 12, 2), uv(0, 0, 11.25, 4, 12, 2))
			.box(16, 0.105, 0, 19, 0.105, 16, uv(0, 12.75, 10.25, 13.5, 6.25, 2), uv(0, 12, 6.25, 12.75, 10.25, 2))
			.box(-3, 0.115, 0, 0, 0.115, 16, uv(0, 14.25, 6.25, 15, 10.25, 2), uv(0, 13.5, 10.25, 14.25, 6.25, 2));
	}

	private static QuadModel golemStanding() {
		return golem(new QuadModel()
				.add(new QuadModel()
				.entityBox(0, 64, 0, 15, -4, -6, -3, 8, 6, 6, 0)
				.add(new QuadModel()
					.entityBox(0, 64, 0, 0, -4, -5, -5, 8, 5, 10, 0.015)
					.entityBox(0, 64, 56, 0, -1, -2, -6, 2, 3, 2, 0)
					.entityBox(0, 64, 37, 8, -1, -9, -1, 2, 4, 2, -0.015)
					.entityBox(0, 64, 37, 0, -2, -13, -2, 4, 4, 4, -0.015)
					.translate(0, -6, 0))
				.add(new QuadModel()
					.entityBox(0, 64, 36, 16, -3, -1, -2, 3, 10, 4, 0)
					.translate(-4, -6, 0))
				.add(new QuadModel()
					.entityBox(0, 64, 50, 16, 0, -1, -2, 3, 10, 4, 0)
					.translate(4, -6, 0))
				.translate(0, -5, 0))
				.add(new QuadModel()
				.entityBox(0, 64, 0, 27, -4, 0, -2, 4, 5, 4, 0)
				.translate(0, -5, 0))
				.add(new QuadModel()
				.entityBox(0, 64, 16, 27, 0, 0, -2, 4, 5, 4, 0)
				.translate(0, -5, 0)));
	}

	private static QuadModel golemSitting() {
		return golem(new QuadModel()
				.add(new QuadModel()
				.entityBox(0, 64, 3, 19, -3, -4, -4.525, 6, 1, 6, 0)
				.entityBox(0, 64, 0, 15, -4, -3, -3.525, 8, 6, 6, 0)
				.add(new QuadModel()
					.entityBox(0, 64, 3, 18, -4, -3, -2.2, 8, 6, 3, 0)
					.pose(0, -1, -4.325, 0, 0, -3.1416))
				.add(new QuadModel()
					.entityBox(0, 64, 37, 8, -1, -7, -3.3, 2, 4, 2, -0.015)
					.entityBox(0, 64, 37, 0, -2, -11, -4.3, 4, 4, 4, -0.015)
					.entityBox(0, 64, 0, 0, -4, -3, -7.325, 8, 5, 10, 0)
					.entityBox(0, 64, 56, 0, -1, 0, -8.325, 2, 3, 2, 0)
					.translate(0, -6, -0.2))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 36, 16, -3.075, -0.9733, -1.9966, 3, 10, 4, 0)
						.pose(0, 0.0893, 0.1198, -1.0472, 0, 0))
					.pose(-4, -5.6, -1.8, 0.4363, 0, 0))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 50, 16, 0.075, -1.0443, -1.8997, 3, 10, 4, 0)
						.pose(0, -0.0015, -0.0808, -1.0472, 0, 0))
					.pose(4, -5.6, -1.7, 0.4363, 0, 0))
				.translate(0, -3, 2.325))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 0, 27, -2, 0.975, 0, 4, 5, 4, 0)
					.pose(0.05, -1.9, 1.075, -1.5708, 0, 0))
				.translate(-2.1, -2.1, -2.075))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 16, 27, -2, 0.975, 0, 4, 5, 4, 0)
					.pose(0.05, -2, 1.075, -1.5708, 0, 0))
				.translate(2, -2, -2.075)));
	}

	private static QuadModel golemRunning() {
		return golem(new QuadModel()
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 0, 15, -4.02, -6.116, -3.5, 8, 6, 6, 0)
					.pose(1.1, 0.1, 0.7, 0.1204, -0.0064, -0.0779))
				.add(new QuadModel()
					.entityBox(0, 64, 0, 0, -4, -5.1, -5, 8, 5, 10, 0)
					.entityBox(0, 64, 56, 0, -1.02, -2.1, -6, 2, 3, 2, 0)
					.entityBox(0, 64, 37, 8, -1.02, -9.1, -1, 2, 4, 2, -0.015)
					.entityBox(0, 64, 37, 0, -2, -13.1, -2, 4, 4, 4, -0.015)
					.translate(0.7, -5.6, -1.8))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 36, 16, -3.052, -1.11, -2.036, 3, 10, 4, 0)
						.pose(0.7, -0.248, -1.62, 1.0036, 0, 0))
					.translate(-4, -6, 0))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 50, 16, 0.032, -1.1, -2, 3, 10, 4, 0)
						.pose(0.732, 0, 0, -0.8715, -0.0535, -0.0449))
					.translate(4, -6, 0))
				.translate(-1.064, -5, 0))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 0, 27, -1.856, -0.1, -1.09, 4, 5, 4, 0)
					.pose(1.048, 0, -0.9, -0.8727, 0, 0))
				.translate(-3.064, -5, 0))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 16, 27, -2.088, -0.1, -2, 4, 5, 4, 0)
					.pose(1, 0, 0, 0.7854, 0, 0))
				.translate(0.936, -5, 0)));
	}

	private static QuadModel golemStar() {
		return golem(new QuadModel()
				.add(new QuadModel()
				.entityBox(0, 64, 0, 15, -4, -6, -3, 8, 6, 6, 0)
				.add(new QuadModel()
					.entityBox(0, 64, 0, 0, -4, -5, -5, 8, 5, 10, 0)
					.entityBox(0, 64, 56, 0, -1, -2, -6, 2, 3, 2, 0)
					.entityBox(0, 64, 37, 8, -1, -9, -1, 2, 4, 2, -0.015)
					.entityBox(0, 64, 37, 0, -2, -13, -2, 4, 4, 4, -0.015)
					.translate(0, -6, 0))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 36, 16, -1.5, -5, -2, 3, 10, 4, 0)
						.pose(1, 1, 0, 0, 0, 1.9199))
					.translate(-4, -6, 0))
				.add(new QuadModel()
					.add(new QuadModel()
						.entityBox(0, 64, 50, 16, -1.5, -5, -2, 3, 10, 4, 0)
						.pose(-1, 1, 0, 0, 0, -1.9199))
					.translate(4, -6, 0))
				.translate(0, -5, 0))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 0, 27, -2, -2.5, -2, 4, 5, 4, 0)
					.pose(0.35, 2, 0.01, 0, 0, 0.2618))
				.translate(-3, -5, 0))
				.add(new QuadModel()
				.add(new QuadModel()
					.entityBox(0, 64, 16, 27, -2, -2.5, -2, 4, 5, 4, 0)
					.pose(1.65, 2, 0, 0, 0, -0.2618))
				.translate(1, -5, 0)));
	}
}
