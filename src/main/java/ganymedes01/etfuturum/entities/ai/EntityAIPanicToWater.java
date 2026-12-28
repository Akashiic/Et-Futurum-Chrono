package ganymedes01.etfuturum.entities.ai;

import ganymedes01.etfuturum.entities.PanicCauses;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.util.MathHelper;

/**
 * Runs into the closest water after it was hurt, or anywhere else if there is none.
 */
public class EntityAIPanicToWater extends EntityAIPanic {

	private static final int RANGE = 7;
	private static final int HEIGHT = 1;

	private final EntityCreature entity;
	private final double speed;
	private boolean toWater;
	private int waterX, waterY, waterZ;

	public EntityAIPanicToWater(EntityCreature entity, double speed) {
		super(entity, speed);
		this.entity = entity;
		this.speed = speed;
	}

	@Override
	public boolean shouldExecute() {
		if (entity.getAITarget() == null && !PanicCauses.isAlarmed(entity)) {
			return false;
		}
		toWater = findWater();
		return toWater || super.shouldExecute();
	}

	@Override
	public void startExecuting() {
		if (toWater) {
			entity.getNavigator().tryMoveToXYZ(waterX + 0.5D, waterY, waterZ + 0.5D, speed);
		} else {
			super.startExecuting();
		}
	}

	private boolean findWater() {
		int x = MathHelper.floor_double(entity.posX);
		int y = MathHelper.floor_double(entity.boundingBox.minY);
		int z = MathHelper.floor_double(entity.posZ);
		int closest = Integer.MAX_VALUE;
		for (int i = -RANGE; i <= RANGE; i++) {
			for (int j = -HEIGHT; j <= HEIGHT; j++) {
				for (int k = -RANGE; k <= RANGE; k++) {
					int distance = i * i + j * j + k * k;
					if (distance < closest && entity.worldObj.getBlock(x + i, y + j, z + k).getMaterial() == Material.water) {
						closest = distance;
						waterX = x + i;
						waterY = y + j;
						waterZ = z + k;
					}
				}
			}
		}
		return closest != Integer.MAX_VALUE;
	}
}
