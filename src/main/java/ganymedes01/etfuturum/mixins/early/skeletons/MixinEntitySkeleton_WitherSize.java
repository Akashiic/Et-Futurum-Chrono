package ganymedes01.etfuturum.mixins.early.skeletons;

import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The old size is set in several places, so this changes it on its way.
 */
@Mixin(EntitySkeleton.class)
public abstract class MixinEntitySkeleton_WitherSize extends EntityMob {

	@Unique
	private static final float etfuturum$OLD_WIDTH = 0.72F;
	@Unique
	private static final float etfuturum$WIDTH = 0.7F;
	@Unique
	private static final float etfuturum$HEIGHT = 2.4F;

	public MixinEntitySkeleton_WitherSize(World world) {
		super(world);
	}

	@Override
	protected void setSize(float width, float height) {
		if (width == etfuturum$OLD_WIDTH && ModernMobs.getType(this) == EntitySkeleton.class) {
			width = etfuturum$WIDTH;
			height = etfuturum$HEIGHT;
		}
		super.setSize(width, height);
	}
}
