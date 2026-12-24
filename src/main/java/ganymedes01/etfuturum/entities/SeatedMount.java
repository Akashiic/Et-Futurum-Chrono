package ganymedes01.etfuturum.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

/**
 * A mob that carries more than one rider, all but the first one sit on an {@link EntityMobSeat}.
 */
public interface SeatedMount {

	/**
	 * Moves a rider to its place.
	 *
	 * @param slot 0 for the one that rides the mob itself
	 */
	void placeRider(Entity rider, int slot);

	/**
	 * Called for the first rider. The player is saved together with the mob it rides, so it has to leave it to the others.
	 */
	void onRiderLogout(EntityPlayer player);
}
