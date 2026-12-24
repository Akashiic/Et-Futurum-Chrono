package ganymedes01.etfuturum.dispenser;

import ganymedes01.etfuturum.entities.EntitySpectralArrow;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.world.World;

public class DispenserBehaviourSpectralArrow extends BehaviorProjectileDispense {

	@Override
	protected IProjectile getProjectileEntity(World world, IPosition pos) {
		EntitySpectralArrow arrow = new EntitySpectralArrow(world, pos.getX(), pos.getY(), pos.getZ());
		arrow.canBePickedUp = 1;
		return arrow;
	}
}
