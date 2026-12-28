package ganymedes01.etfuturum.entities.dragon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;

import java.util.List;

/**
 * What dragons can do in this version, as other mods may have changed it.
 */
public interface DragonAccess {

	void etfuturum$updateCrystal();

	/**
	 * @return Between the head and the body. Dragons of this version have none.
	 */
	EntityDragonPart etfuturum$getNeck();

	void etfuturum$bite(List<Entity> entities);

	/**
	 * @return If something that it can't destroy is in there
	 */
	boolean etfuturum$destroyBlocks(AxisAlignedBB box);

	void etfuturum$hurt(DamageSource source, float amount);

	float etfuturum$getYawVelocity();

	void etfuturum$setYawVelocity(float velocity);

	/**
	 * On the client. Follows the position that the server told.
	 */
	void etfuturum$interpolate();
}
