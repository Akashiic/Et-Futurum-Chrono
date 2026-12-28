package ganymedes01.etfuturum.client.hand;

import ganymedes01.etfuturum.client.model.quad.ModernModels.DisplayTransform;

import java.util.Map;

/**
 * What the display section of an item model says about the first person view. Each hand has its own angles, and the position is in pixels.
 */
public final class ItemDisplay {

	private static final double PIXEL = 1 / 16D;

	/** item/generated */
	public static final ItemDisplay GENERATED = symmetric(0, -90, 25, 1.13D, 3.2D, 1.13D, 0.68D);
	/** item/handheld */
	public static final ItemDisplay HANDHELD = GENERATED.withLeft(0, 90, -25, 1.13D, 3.2D, 1.13D);
	/** item/handheld_rod */
	public static final ItemDisplay ROD = symmetric(0, 90, 25, 0, 1.6D, 0.8D, 0.68D).withLeft(0, -90, -25, 0, 1.6D, 0.8D);
	/** block/block */
	public static final ItemDisplay BLOCK = symmetric(0, 45, 0, 0, 0, 0, 0.4D).withLeft(0, 225, 0, 0, 0, 0);
	/** block/thin_block */
	public static final ItemDisplay THIN_BLOCK = symmetric(0, 45, 0, 0, 4.2D, 0, 0.4D).withLeft(0, 225, 0, 0, 4.2D, 0);
	/** block/orientable */
	public static final ItemDisplay BLOCK_WITH_FRONT = symmetric(0, 135, 0, 0, 0, 0, 0.4D).withLeft(0, 225, 0, 0, 0, 0);
	/** item/chest */
	public static final ItemDisplay CHEST = symmetric(0, 315, 0, 0, 0, 0, 0.4D);
	/** block/pointed_dripstone */
	public static final ItemDisplay SPIKE = symmetric(0, 100, 0, 0, -2, 0, 0.9D);
	public static final ItemDisplay AMETHYST_BUD = symmetric(0, -90, 25, 0, 5, 0, 0.68D);
	public static final ItemDisplay SMALL_AMETHYST_BUD = symmetric(0, -90, 25, 0, 6, 0, 0.68D);
	public static final ItemDisplay HANGING_ROOTS = symmetric(0, -90, 25, 1.13D, 0, 1.13D, 0.68D);
	/** item/tooting_goat_horn */
	public static final ItemDisplay TOOTING_HORN = symmetric(0, -55, -5, -1, -2.5D, -7.5D, 1).withLeft(0, 115, 5, 0, -2.5D, -7.5D);

	private static final ItemDisplay NONE = symmetric(0, 0, 0, 0, 0, 0, 1);

	private final double[] right;
	private final double[] left;
	private final double scale;

	private ItemDisplay(double[] right, double[] left, double scale) {
		this.right = right;
		this.left = left;
		this.scale = scale;
	}

	/**
	 * Models that say nothing about the left hand are the same there, but mirrored.
	 */
	private static ItemDisplay symmetric(double rotationX, double rotationY, double rotationZ, double x, double y, double z, double scale) {
		double[] numbers = {rotationX, rotationY, rotationZ, x, y, z};
		return new ItemDisplay(numbers, numbers, scale);
	}

	private ItemDisplay withLeft(double rotationX, double rotationY, double rotationZ, double x, double y, double z) {
		return new ItemDisplay(right, new double[]{rotationX, rotationY, rotationZ, x, y, z}, scale);
	}

	/**
	 * Takes the numbers from a model.
	 */
	public static ItemDisplay of(Map<String, DisplayTransform> displays) {
		DisplayTransform right = displays.get("firstperson_righthand");
		DisplayTransform left = displays.getOrDefault("firstperson_lefthand", right);
		return right == null ? NONE : new ItemDisplay(getNumbers(right), getNumbers(left), right.scale[0]);
	}

	private static double[] getNumbers(DisplayTransform display) {
		return new double[]{display.rotation[0], display.rotation[1], display.rotation[2], display.translation[0], display.translation[1], display.translation[2]};
	}

	/**
	 * @param leftHand If the matrix is a mirror image. The one of the item is not after this.
	 */
	void apply(HandMatrix matrix, boolean leftHand) {
		double[] numbers = leftHand ? left : right;
		matrix.translate(numbers[3] * PIXEL, numbers[4] * PIXEL, numbers[5] * PIXEL)
				.rotateX(numbers[0]).rotateY(numbers[1]).rotateZ(numbers[2])
				.scale(leftHand ? -scale : scale, scale, scale);
	}
}
