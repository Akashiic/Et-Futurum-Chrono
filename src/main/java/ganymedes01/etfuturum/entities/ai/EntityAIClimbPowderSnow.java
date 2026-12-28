package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

/**
 * Jumps until it is on top of the powder snow, for mobs that can walk there.
 */
public class EntityAIClimbPowderSnow extends EntityAIBase {

	private final EntityLiving mob;

	public EntityAIClimbPowderSnow(EntityLiving mob) {
		this.mob = mob;
		setMutexBits(4);
	}

	@Override
	public boolean shouldExecute() {
		if (!BlockPowderSnow.isInside(mob)) {
			return false;
		}
		int x = MathHelper.floor_double(mob.posX);
		int y = MathHelper.floor_double(mob.boundingBox.minY) + 1;
		int z = MathHelper.floor_double(mob.posZ);
		Block above = mob.worldObj.getBlock(x, y, z);
		return above instanceof BlockPowderSnow || above.getCollisionBoundingBoxFromPool(mob.worldObj, x, y, z) == null;
	}

	@Override
	public void updateTask() {
		mob.getJumpHelper().setJumping();
	}
}
