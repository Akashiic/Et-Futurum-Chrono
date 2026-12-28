package ganymedes01.etfuturum.client.model.quad;

import static ganymedes01.etfuturum.client.model.quad.QuadModel.uv;

/**
 * The shapes of the blocks that mobs hatch from, and of the ones from trial chambers.
 */
public final class MobBlockModels {

	/** How many icons each stage of the dried ghast has: bottom, top, north, south, west, east and tentacles. */
	public static final int DRIED_GHAST_ICONS = 7;
	/** How many icons each stage of the sniffer egg has: bottom, top, north, south, west and east. */
	public static final int SNIFFER_EGG_ICONS = 6;

	/** Icon 0 is the texture. */
	public static final QuadModel FROGSPAWN = new QuadModel().box(0, 0.25D, 0, 16, 0.25D, 16, uv(0, 0, 16, 16, 0), uv(0, 0, 0, 16, 16));

	/** The first index is how wet it is, the second one the direction. */
	public static final QuadModel[][] DRIED_GHAST = driedGhasts();

	/** The index is how far it is cracked. */
	public static final QuadModel[] SNIFFER_EGG = {snifferEgg(0), snifferEgg(SNIFFER_EGG_ICONS), snifferEgg(SNIFFER_EGG_ICONS * 2)};

	/** The first index is how far they are cracked, which is also the number of the icon. The second one is the number of eggs minus 1. */
	public static final QuadModel[][] TURTLE_EGGS = {turtleEggs(0), turtleEggs(1), turtleEggs(2)};

	/** How many icons a normal vault has: bottom, front (off, on and ejecting), side (off and on) and top (normal and ejecting). The ominous one has the same after them. */
	public static final int VAULT_ICONS = 8;
	/** The first index is 1 if it is ominous, the second is the state and the third the direction. The inside of the cage can be seen through the holes. */
	public static final QuadModel[][][] VAULT = {vaults(0), vaults(VAULT_ICONS)};

	/** The inner sides of the spawner, which has no other icon. */
	public static final QuadModel SPAWNER_INSIDE = spawnerInside();

	/** How many icons a normal trial spawner has: side (inactive and active) and top (inactive, active and ejecting). The ominous one has the same after them, the bottom comes last. */
	public static final int TRIAL_SPAWNER_ICONS = 5;
	/** The first index is 1 if it is ominous. The second is 0 if it is inactive, 1 if it is active and 2 if it ejects a reward. */
	public static final QuadModel[][] TRIAL_SPAWNER = {trialSpawners(0), trialSpawners(TRIAL_SPAWNER_ICONS)};

	private MobBlockModels() {
	}

	private static QuadModel[][] driedGhasts() {
		QuadModel[][] models = new QuadModel[4][];
		for (int i = 0; i < models.length; i++) {
			models[i] = driedGhast(i * DRIED_GHAST_ICONS).inAllDirections();
		}
		return models;
	}

	private static QuadModel driedGhast(int icon) {
		int legs = icon + 6;
		return new QuadModel()
				.box(3, 0, 3, 13, 10, 13, uv(icon, 10, 0, 0, 10), uv(icon + 1, 0, 0, 10, 10, 2), uv(icon + 2, 0, 0, 10, 10), uv(icon + 3, 0, 0, 10, 10), uv(icon + 4, 0, 0, 10, 10), uv(icon + 5, 0, 0, 10, 10))
				.box(0, 0, 5, 3, 1, 7, uv(legs, 2.5D, 1.5D, 3.5D, 0, 1), uv(legs, 2.5D, 1.5D, 1.5D, 0, 1), uv(legs, 1, 1.5D, 2.5D, 2), uv(legs, 3.5D, 1.5D, 5, 2), uv(legs, 2.5D, 1.5D, 3.5D, 2), uv(legs, 0, 1.5D, 1, 2))
				.box(0, 0, 9, 3, 1, 11, uv(legs, 2.5D, 3.5D, 3.5D, 2, 1), uv(legs, 2.5D, 3.5D, 1.5D, 2, 1), uv(legs, 1, 3.5D, 2.5D, 4), uv(legs, 3.5D, 3.5D, 5, 4), uv(legs, 2.5D, 3.5D, 3.5D, 4), uv(legs, 0, 3.5D, 1, 4))
				.box(13, 0, 5, 16, 1, 7, uv(legs, 2.5D, 6, 3.5D, 7.5D, 1), uv(legs, 2.5D, 6, 1.5D, 7.5D, 1), uv(legs, 2.5D, 7.5D, 1, 8), uv(legs, 5, 7.5D, 3.5D, 8), uv(legs, 1, 7.5D, 0, 8), uv(legs, 3.5D, 7.5D, 2.5D, 8))
				.box(13, 0, 9, 16, 1, 11, uv(legs, 2.5D, 4, 3.5D, 5.5D, 1), uv(legs, 2.5D, 4, 1.5D, 5.5D, 1), uv(legs, 2.5D, 5.5D, 1, 6), uv(legs, 5, 5.5D, 3.5D, 6), uv(legs, 1, 5.5D, 0, 6), uv(legs, 3.5D, 5.5D, 2.5D, 6))
				.box(9, 0, 13, 11, 1, 16, uv(legs, 7.5D, 1.5D, 9, 2.5D, 3), uv(legs, 6, 2.5D, 7.5D, 1.5D, 1), uv(legs, 6, 2.5D, 5, 3), uv(legs, 8.5D, 2.5D, 7.5D, 3), uv(legs, 10, 2.5D, 8.5D, 3), uv(legs, 7.5D, 2.5D, 6, 3))
				.box(5, 0, 13, 7, 1, 16, uv(legs, 7.5D, 0, 9, 1, 3), uv(legs, 6, 1, 7.5D, 0, 1), uv(legs, 6, 1, 5, 1.5D), uv(legs, 8.5D, 1, 7.5D, 1.5D), uv(legs, 10, 1, 8.5D, 1.5D), uv(legs, 7.5D, 1, 6, 1.5D));
	}

	private static QuadModel snifferEgg(int icon) {
		return new QuadModel().box(1, 0, 2, 15, 16, 14, uv(icon, 0, 0, 14, 12), uv(icon + 1, 0, 0, 14, 12), uv(icon + 2, 0, 0, 14, 16), uv(icon + 3, 0, 0, 14, 16), uv(icon + 4, 0, 0, 12, 16), uv(icon + 5, 0, 0, 12, 16));
	}

	private static QuadModel[] turtleEggs(int icon) {
		QuadModel[] eggs = {
				turtleEgg(5, 4, 4, 7, uv(icon, 0, 0, 4, 4), uv(icon, 1, 4, 5, 11)),
				turtleEgg(1, 7, 4, 5, uv(icon, 6, 7, 10, 11), uv(icon, 10, 10, 14, 15)),
				turtleEgg(11, 7, 3, 4, uv(icon, 5, 0, 8, 3), uv(icon, 8, 3, 11, 7)),
				turtleEgg(6, 9, 4, 4, uv(icon, 0, 11, 4, 15), uv(icon, 4, 11, 8, 15))
		};
		QuadModel[] models = new QuadModel[eggs.length];
		for (int i = 0; i < models.length; i++) {
			models[i] = new QuadModel();
			for (int egg = 0; egg <= i; egg++) {
				models[i].add(eggs[egg]);
			}
		}
		return models;
	}

	private static QuadModel turtleEgg(double x, double z, double width, double height, double[] end, double[] side) {
		return new QuadModel().box(x, 0, z, x + width, height, z + width, end, end, side, side, side, side);
	}

	private static QuadModel[][] vaults(int icon) {
		return new QuadModel[][]{
				vault(icon, icon + 1, icon + 4, icon + 6).inAllDirections(),
				vault(icon, icon + 2, icon + 5, icon + 6).inAllDirections(),
				vault(icon, icon + 3, icon + 5, icon + 6).inAllDirections(),
				vault(icon, icon + 3, icon + 5, icon + 7).inAllDirections()
		};
	}

	private static QuadModel vault(int bottom, int front, int side, int top) {
		double[] outer = uv(side, 0, 0, 16, 16);
		double[] inner = uv(side, 16, 0, 0, 13);
		return new QuadModel()
				.box(0, 0, 0, 16, 16, 16, uv(bottom, 0, 0, 16, 16), uv(top, 0, 0, 16, 16), uv(front, 0, 0, 16, 16), outer, outer, outer)
				.box(15.998D, 3.002D, 0.002D, 0.002D, 15.998D, 15.998D, uv(bottom, 0, 0, 16, 16), uv(top, 16, 0, 0, 16), uv(front, 16, 0, 0, 13), inner, inner, inner);
	}

	private static QuadModel spawnerInside() {
		double[] inner = uv(0, 16, 0, 0, 16);
		return new QuadModel().box(15.998D, 0.002D, 0.002D, 0.002D, 15.998D, 15.998D, inner, inner, inner, inner, inner, inner);
	}

	private static QuadModel[] trialSpawners(int icon) {
		return new QuadModel[]{trialSpawner(icon, icon + 2), trialSpawner(icon + 1, icon + 3), trialSpawner(icon + 1, icon + 4)};
	}

	private static QuadModel trialSpawner(int side, int top) {
		int bottom = TRIAL_SPAWNER_ICONS * 2;
		double[] outer = uv(side, 0, 0, 16, 16);
		double[] inner = uv(side, 16, 0, 0, 16);
		return new QuadModel()
				.box(0, 0, 0, 16, 16, 16, uv(bottom, 0, 0, 16, 16), uv(top, 0, 0, 16, 16), outer, outer, outer, outer)
				.box(15.998D, 0.002D, 0.002D, 0.002D, 15.998D, 15.998D, uv(bottom, 16, 0, 0, 16), uv(top, 16, 0, 0, 16), inner, inner, inner, inner);
	}
}
