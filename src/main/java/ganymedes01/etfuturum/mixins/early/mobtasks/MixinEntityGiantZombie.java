package ganymedes01.etfuturum.mixins.early.mobtasks;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityGiantZombie.class)
public abstract class MixinEntityGiantZombie extends EntityMob {

	private MixinEntityGiantZombie(World world) {
		super(world);
	}

	/**
	 * Giants have no tasks in newer versions: they only stand there.
	 */
	@Override
	protected void updateEntityActionState() {
		if (!ModernMobs.isKnown(this)) {
			super.updateEntityActionState();
			return;
		}
		entityAge++;
		despawnEntity();
		moveStrafing = 0;
		moveForward = 0;
		isJumping = false;
	}
}
