package ganymedes01.etfuturum.client.hand;

/**
 * Where newer versions hold things in the first person view (FirstPersonHandsAndItemsRenderer and the display section of the models). It is
 * written as what is left to do after the transforms of 1.7.10, so that the code of the game and the mods that change it still run.
 *
 * <p>The numbers are for the right hand. The left one is drawn as its mirror image, see {@link HandMirror}.
 */
public final class HandTransform {

	/**
	 * What the hand does with the item.
	 */
	public enum Use {
		NOTHING,
		/** Things that are eaten, and everything that has no movement of its own. */
		HOLD,
		BLOCK,
		BOW,
		BRUSH,
		/** Attacks with a trident with riptide */
		SPIN
	}

	private static final double PIXEL = 1 / 16D;
	private static final double BRUSH_STROKE = 10;

	private HandTransform() {
	}

	/**
	 * For what 1.7.10 draws with the icon of the item.
	 *
	 * @param swing  How far the arm has swung, from 0 to 1
	 * @param used   Ticks since the player has started to use the item
	 * @param turned If the game turns the item around (shouldRotateAroundWhenRendering)
	 */
	public static HandMatrix icon(ItemDisplay display, boolean leftHand, Use use, double swing, double used, boolean turned) {
		HandMatrix matrix = moveToHand(use, swing, used, turned);
		display.apply(matrix, leftHand);
		//The game draws the icon mirrored and from 0 back to -1 / 16. In a model it is in the middle.
		return matrix.translate(-0.5D, -0.5D, -0.5D).translate(1, 0, 7.5D * PIXEL).rotateY(180).multiply(oldIcon().inverse());
	}

	/**
	 * For what 1.7.10 draws with {@code RenderBlocks.renderBlockAsItem}.
	 *
	 * @param modelYaw Angle between the block model and what the game draws
	 */
	public static HandMatrix block(ItemDisplay display, boolean leftHand, Use use, double swing, double used, double modelYaw) {
		HandMatrix matrix = moveToHand(use, swing, used, false);
		display.apply(matrix, leftHand);
		matrix.rotateY(-modelYaw);
		//This is done when the block is drawn, see MixinRenderBlocks
		return leftHand ? matrix.scale(-1, 1, 1) : matrix;
	}

	private static HandMatrix moveToHand(Use use, double swing, double used, boolean turned) {
		return oldHand(use, swing, used, turned).inverse().multiply(newHand(use, swing, used));
	}

	private static double getSwingTurn(double swing) {
		return Math.sin(swing * swing * Math.PI);
	}

	private static double getSwingReach(double swing) {
		return Math.sin(Math.sqrt(swing) * Math.PI);
	}

	private static double getBowPower(double ticks) {
		double seconds = ticks / 20;
		return Math.min(1, (seconds * seconds + seconds * 2) / 3);
	}

	/**
	 * What 1.7.10 does after it has moved to the hand.
	 */
	static HandMatrix oldHand(Use use, double swing, double used, boolean turned) {
		double reach = getSwingReach(swing);
		HandMatrix matrix = new HandMatrix().rotateY(45)
				.rotateY(-20 * getSwingTurn(swing)).rotateZ(-20 * reach).rotateX(-80 * reach)
				.scale(0.4D);
		if (use == Use.BLOCK) {
			matrix.translate(-0.5D, 0.2D, 0).rotateY(30).rotateX(-80).rotateY(60);
		} else if (use == Use.BOW) {
			matrix.rotateZ(-18).rotateY(-12).rotateX(-8).translate(-0.9D, 0.2D, 0);
			double power = getBowPower(used);
			if (power > 0.1D) {
				matrix.translate(0, Math.sin((used - 0.1D) * 1.3D) * 0.01D * (power - 0.1D), 0);
			}
			matrix.translate(0, 0, power * 0.1D)
					.rotateZ(-335).rotateY(-50).translate(0, 0.5D, 0)
					.scale(1, 1, 1 + power * 0.2D)
					.translate(0, -0.5D, 0).rotateY(50).rotateZ(335);
		}
		return turned ? matrix.rotateY(180) : matrix;
	}

	/**
	 * What 1.7.10 does before it draws an icon.
	 */
	static HandMatrix oldIcon() {
		return new HandMatrix().translate(0, -0.3D, 0).scale(1.5D).rotateY(50).rotateZ(335).translate(-0.9375D, -0.0625D, 0);
	}

	/**
	 * What newer versions do between moving to the hand and the display of the model.
	 */
	static HandMatrix newHand(Use use, double swing, double used) {
		HandMatrix matrix = new HandMatrix();
		switch (use) {
			case NOTHING -> {
				double reach = getSwingReach(swing);
				matrix.rotateY(45 - 20 * getSwingTurn(swing)).rotateZ(-20 * reach).rotateX(-80 * reach).rotateY(-45);
			}
			case BLOCK -> matrix.translate(-0.14142136D, 0.08D, 0.14142136D).rotateX(-102.25D).rotateY(13.365D).rotateZ(78.05D);
			case BOW -> {
				matrix.translate(-0.2785682D, 0.18344387D, 0.15731531D).rotateX(-13.935D).rotateY(35.3D).rotateZ(-9.785D);
				double power = getBowPower(used);
				if (power > 0.1D) {
					matrix.translate(0, Math.sin((used - 0.1D) * 1.3D) * (power - 0.1D) * 0.004D, 0);
				}
				matrix.translate(0, 0, power * 0.04D).scale(1, 1, 1 + power * 0.2D).rotateY(-45);
			}
			case BRUSH -> matrix.translate(-0.25D, 0.22D, 0.35D).rotateX(-80).rotateY(90)
					.rotateX(-15 + 75 * Math.cos(used / BRUSH_STROKE * 2 * Math.PI));
			case SPIN -> matrix.translate(-0.4D, 0.8D, 0.3D).rotateY(65).rotateZ(-85);
			default -> {
			}
		}
		return matrix;
	}

	//The map in both hands

	private static double getMapTilt(double pitch) {
		double tilt = Math.max(0, Math.min(1, 1 - pitch / 45 + 0.1D));
		return 0.5D - 0.5D * Math.cos(tilt * Math.PI);
	}

	private static HandMatrix oldMap(double swing, double pitch, double height) {
		double tilt = getMapTilt(pitch);
		return new HandMatrix()
				.translate(-0.4D * getSwingReach(swing), 0.2D * Math.sin(Math.sqrt(swing) * Math.PI * 2), -0.2D * Math.sin(swing * Math.PI))
				.translate(0, 0.04D - (1 - height) * 1.2D - tilt * 0.5D, -0.72D)
				.rotateY(90).rotateZ(-85 * tilt);
	}

	private static HandMatrix newMap(double swing, double pitch, double height) {
		double tilt = getMapTilt(pitch);
		return new HandMatrix()
				.translate(0, 0.1D * Math.sin(swing * Math.PI), -0.4D * getSwingReach(swing))
				.translate(0, 0.04D - (1 - height) * 1.2D - tilt * 0.5D, -0.72D)
				.rotateX(-85 * tilt);
	}

	/**
	 * For one of the arms that hold the map. The left one has to be mirrored after this.
	 *
	 * @param leftHand If it is the second arm that the game draws
	 * @param height   Of the hand, from 0 to 1
	 */
	public static HandMatrix mapArm(boolean leftHand, double swing, double pitch, double height) {
		double oldSide = leftHand ? 1 : -1;
		HandMatrix old = oldMap(swing, pitch, height).translate(0, -0.6D, 1.1D * oldSide)
				.rotateX(-45 * oldSide).rotateZ(-90).rotateZ(59).rotateY(-65 * oldSide);
		double side = leftHand ? -1 : 1;
		return old.inverse().multiply(newMap(swing, pitch, height))
				.rotateY(90).rotateY(92).rotateX(45).rotateZ(-41 * side).translate(0.3D * side, -1.1D, 0.45D);
	}

	/**
	 * For the map itself, before its background is drawn.
	 */
	public static HandMatrix mapPaper(double swing, double pitch, double height) {
		double reach = getSwingReach(swing);
		HandMatrix old = oldMap(swing, pitch, height)
				.rotateY(-20 * getSwingTurn(swing)).rotateZ(-20 * reach).rotateX(-80 * reach)
				.scale(0.38D).rotateY(90).rotateZ(180).translate(-1, -1, 0).scale(1 / 64D);
		return old.inverse().multiply(newMap(swing, pitch, height))
				.rotateX(20 * reach).scale(2)
				.rotateY(180).rotateZ(180).scale(0.38D).translate(-0.5D, -0.5D, 0).scale(1 / 128D);
	}

	/**
	 * Where the fishing line starts, with x to the left, y up and z ahead of the camera.
	 */
	public static double[] getLineStart(double fov, double aspectRatio) {
		double up = Math.tan(Math.toRadians(fov) / 2) * 0.05D;
		double scale = 960 / fov;
		return new double[]{-0.525D * up * aspectRatio * scale, -0.1D * up * scale, 0.05D * scale};
	}
}
