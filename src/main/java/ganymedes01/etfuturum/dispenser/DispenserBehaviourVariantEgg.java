package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntityVariantEgg;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.world.World;

public class DispenserBehaviourVariantEgg extends BehaviorProjectileDispense {

	private final boolean isCold;

	public DispenserBehaviourVariantEgg(boolean isCold) {
		this.isCold = isCold;
	}

	@Override
	protected IProjectile getProjectileEntity(World world, IPosition position) {
		EntityVariantEgg egg = new EntityVariantEgg(world, position.getX(), position.getY(), position.getZ());
		egg.setCold(isCold);
		return egg;
	}
}
