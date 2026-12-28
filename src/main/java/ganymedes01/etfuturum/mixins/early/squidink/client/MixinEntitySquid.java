package ganymedes01.etfuturum.mixins.early.squidink.client;

import ganymedes01.etfuturum.client.particle.CustomParticles;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * What the server tells about squids.
 */
@Mixin(EntitySquid.class)
public abstract class MixinEntitySquid extends EntityWaterMob {

	@Unique
	private static final byte etfuturum$STATE_SYNC_TENTACLES = 19;
	@Unique
	private static final byte etfuturum$STATE_INK = 20;
	@Unique
	private static final int etfuturum$INK_COLOR = 0xFF000000;

	@Shadow
	public float squidRotation;
	@Shadow
	public float prevSquidPitch;

	public MixinEntitySquid(World world) {
		super(world);
	}

	@Override
	public void handleHealthUpdate(byte state) {
		if (state == etfuturum$STATE_SYNC_TENTACLES && (Class<?>) getClass() == EntitySquid.class) {
			squidRotation = 0;
		} else if (state == etfuturum$STATE_INK && (Class<?>) getClass() == EntitySquid.class) {
			CustomParticles.spawnSquidInk(this, prevSquidPitch, etfuturum$INK_COLOR);
		} else {
			super.handleHealthUpdate(state);
		}
	}
}
