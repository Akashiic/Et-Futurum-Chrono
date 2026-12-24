package ganymedes01.etfuturum.vibration;

import net.minecraft.entity.Entity;

/**
 * A block or an entity that hears vibrations. Give it to {@link VibrationManager#addListener}, and use a {@link VibrationReceiver} to let them travel.
 */
public interface VibrationListener {

	double getListenerX();

	double getListenerY();

	double getListenerZ();

	int getListenerRadius();

	/**
	 * @return false if it does not exist anymore, it is forgotten then
	 */
	default boolean isListening() {
		return true;
	}

	/**
	 * @param x      Position of the block the vibration comes from
	 * @param source Can be null
	 */
	boolean canReceiveVibration(VibrationEvent event, int x, int y, int z, Entity source);

	/**
	 * Lets it hear a vibration without checking if it is able to.
	 */
	void scheduleVibration(VibrationEvent event, double x, double y, double z, Entity source);

	/**
	 * @param x      Position of the block the vibration came from
	 * @param source Can be null
	 */
	void onVibrationArrived(VibrationEvent event, int x, int y, int z, Entity source);
}
