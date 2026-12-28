package ganymedes01.etfuturum.mixins.early.animals;

import ganymedes01.etfuturum.entities.AgeableGroupData;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(EntityAgeable.class)
public abstract class MixinEntityAgeable extends EntityCreature {

	protected MixinEntityAgeable(World world) {
		super(world);
	}

	/**
	 * Some of a group are babies.
	 */
	@Override
	public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
		return AgeableGroupData.joinByType((EntityAgeable) (Object) this, super.onSpawnWithEgg(data));
	}
}
