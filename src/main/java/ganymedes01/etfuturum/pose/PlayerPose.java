package ganymedes01.etfuturum.pose;

public enum PlayerPose {
	STANDING(1.8F, 1.62F),
	CROUCHING(1.5F, 1.27F),
	/** Swimming and crawling. */
	LYING(0.6F, 0.4F);

	private static final PlayerPose[] VALUES = values();

	public final float height;
	public final float eyeHeight;

	PlayerPose(float height, float eyeHeight) {
		this.height = height;
		this.eyeHeight = eyeHeight;
	}

	public static PlayerPose byId(int id) {
		return id >= 0 && id < VALUES.length ? VALUES[id] : STANDING;
	}
}
