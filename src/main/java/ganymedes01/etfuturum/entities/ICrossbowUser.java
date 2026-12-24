package ganymedes01.etfuturum.entities;

/**
 * A mob that shoots with a crossbow. {@link ganymedes01.etfuturum.entities.ai.EntityAICrossbowAttack} does the rest.
 */
public interface ICrossbowUser {

	void setChargingCrossbow(boolean charging);

	boolean isChargingCrossbow();

	/**
	 * How far it has drawn the crossbow, 0 to 1. For the client.
	 */
	float getCrossbowCharge(float partialTicks);

	default void onCrossbowAttackPerformed() {
	}
}
