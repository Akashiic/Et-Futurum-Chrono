package ganymedes01.etfuturum.entities;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.world.World;

/**
 * Lightning that neither hurts nor burns anything. Clients get an ordinary bolt, which only flashes there.
 */
public class EntityVisualLightning extends EntityLightningBolt {

	/** The constructor of lightning places fire, unless it is outside of the world. */
	private static final double OUTSIDE = -4096;
	private static final int LIFE = 5;

	public EntityVisualLightning(World world, double x, double y, double z) {
		super(world, x, OUTSIDE, z);
		setLocationAndAngles(x, y, z, 0, 0);
	}

	@Override
	public void onUpdate() {
		onEntityUpdate();
		if (ticksExisted == 1) {
			worldObj.playSoundEffect(posX, posY, posZ, "ambient.weather.thunder", 10000, 0.8F + rand.nextFloat() * 0.2F);
			worldObj.playSoundEffect(posX, posY, posZ, "random.explode", 2, 0.5F + rand.nextFloat() * 0.2F);
		} else if (ticksExisted > LIFE) {
			setDead();
		}
	}
}
