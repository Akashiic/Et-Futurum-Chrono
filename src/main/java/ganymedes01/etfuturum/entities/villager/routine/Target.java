package ganymedes01.etfuturum.entities.villager.routine;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;

/**
 * A block or an entity to look at or to go to.
 */
final class Target {

	private final ChunkCoordinates block;
	private final Entity entity;

	Target(ChunkCoordinates block) {
		this.block = block;
		entity = null;
	}

	Target(Entity entity) {
		block = null;
		this.entity = entity;
	}

	/**
	 * @return The block, or where the entity is now
	 */
	ChunkCoordinates getBlock() {
		return entity == null ? block : blockOf(entity);
	}

	double getX() {
		return entity == null ? block.posX + 0.5D : entity.posX;
	}

	double getEyeY() {
		return entity == null ? block.posY + 0.5D : entity.boundingBox.minY + entity.getEyeHeight();
	}

	double getZ() {
		return entity == null ? block.posZ + 0.5D : entity.posZ;
	}

	/**
	 * @return If it still makes sense to look there
	 */
	boolean isVisible(VillagerMind mind) {
		return entity == null || entity.isEntityAlive() && (!(entity instanceof EntityLivingBase living) || mind.canSee(living));
	}

	static ChunkCoordinates blockOf(Entity entity) {
		//Without the tolerance it would be the one below for those that stand on a block
		return new ChunkCoordinates(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY + 0.01D), MathHelper.floor_double(entity.posZ));
	}
}
