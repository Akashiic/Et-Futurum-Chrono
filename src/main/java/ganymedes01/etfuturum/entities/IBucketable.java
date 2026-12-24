package ganymedes01.etfuturum.entities;

import ganymedes01.etfuturum.items.ItemMobBucket;
import net.minecraft.nbt.NBTTagCompound;

/**
 * A mob that can be carried in a bucket of water, see {@link ItemMobBucket}. The bucket keeps the name and the health of each mob.
 */
public interface IBucketable {

	/**
	 * Saves what is special about this mob.
	 */
	void writeToBucket(NBTTagCompound nbt);

	/**
	 * @param nbt What was saved in the bucket, empty if it is one from the creative inventory
	 */
	void readFromBucket(NBTTagCompound nbt);
}
