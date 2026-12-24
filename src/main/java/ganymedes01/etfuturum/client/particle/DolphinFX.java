package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityAuraFX;
import net.minecraft.world.World;

/**
 * The trail behind dolphins that swim fast.
 */
public class DolphinFX extends EntityAuraFX {

	public DolphinFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0);
		setRBGColorF(0.3F, 0.5F, 1);
		setAlphaF(1 - rand.nextFloat() * 0.7F);
		particleMaxAge /= 2;
	}
}
