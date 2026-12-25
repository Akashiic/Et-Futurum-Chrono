package ganymedes01.etfuturum.pose;

/**
 * It is not saved, the pose follows from where the player is and what it does.
 */
public final class PoseState {

	private static final float SWIM_AMOUNT_STEP = 0.09F;

	PlayerPose pose = PlayerPose.STANDING;
	boolean swimming;
	int ticksUntilTaller;

	private float swimAmount;
	private float lastSwimAmount;
	private float cameraDrop;
	private float lastCameraDrop;

	public PlayerPose getPose() {
		return pose;
	}

	public boolean isSwimming() {
		return swimming;
	}

	void animate(float wantedCameraDrop) {
		lastSwimAmount = swimAmount;
		swimAmount = pose == PlayerPose.LYING ? Math.min(1, swimAmount + SWIM_AMOUNT_STEP) : Math.max(0, swimAmount - SWIM_AMOUNT_STEP);
		lastCameraDrop = cameraDrop;
		cameraDrop += (wantedCameraDrop - cameraDrop) * 0.5F;
	}

	/**
	 * @return How far the player lies, 0 to 1
	 */
	public float getSwimAmount(float partialTicks) {
		return lastSwimAmount + (swimAmount - lastSwimAmount) * partialTicks;
	}

	public float getCameraDrop(float partialTicks) {
		return lastCameraDrop + (cameraDrop - lastCameraDrop) * partialTicks;
	}
}
