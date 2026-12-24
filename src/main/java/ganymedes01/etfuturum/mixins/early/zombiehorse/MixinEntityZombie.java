package ganymedes01.etfuturum.mixins.early.zombiehorse;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityZombie.class)
public abstract class MixinEntityZombie extends EntityMob {

	protected MixinEntityZombie(World world) {
		super(world);
	}

	/**
	 * Zombies would float above a horse, only players and skeletons sit on it.
	 */
	@Override
	public double getYOffset() {
		return super.getYOffset() - (ridingEntity != null && ridingEntity.getClass() == EntityHorse.class && !isChild() ? 0.5D : 0);
	}
}
