package ganymedes01.etfuturum.mixins.early.sounds;

import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * The sound itself is set by {@link ganymedes01.etfuturum.core.handlers.MobSoundHandler}.
 */
@Mixin(EntityOcelot.class)
public abstract class MixinEntityOcelot extends EntityTameable {

	@Unique
	private static final int etfuturum$WILD_SOUND_INTERVAL = 900;

	protected MixinEntityOcelot(World world) {
		super(world);
	}

	@Override
	public int getTalkInterval() {
		return (Class<?>) getClass() == EntityOcelot.class && !isTamed() ? etfuturum$WILD_SOUND_INTERVAL : super.getTalkInterval();
	}
}
