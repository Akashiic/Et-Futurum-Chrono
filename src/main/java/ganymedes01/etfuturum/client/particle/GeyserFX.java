package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

/**
 * Invisible, shows the particles of a geyser for one second.
 */
public class GeyserFX extends EtFuturumFXParticle {

	private static final int DURATION = 20;
	private static final int BASE_INTERVAL = 2;
	private static final int BASE_AMOUNT = 2;
	private static final float BASE_SPEED = 1.5F;
	private static final int POOF_INTERVAL = 10;
	private static final int POOF_AMOUNT = 20;
	private static final float POOF_SPEED = 2.0F;

	private final int waterHeight;

	/**
	 * @param waterHeight The number of water blocks above the geyser, it is stronger if there are more of them
	 */
	public GeyserFX(World world, double x, double y, double z, int waterHeight) {
		super(world, x, y, z, 0, 0, 0, DURATION, 1, 0, null, 0);
		this.waterHeight = waterHeight;
	}

	@Override
	public void onUpdate() {
		if (particleAge++ >= particleMaxAge) {
			setDead();
			return;
		}
		if (particleAge % BASE_INTERVAL == 0) {
			for (int i = 0; i < BASE_AMOUNT; i++) {
				CustomParticles.spawnParticle(worldObj, new GeyserSteamFX(worldObj, posX, posY, posZ, waterHeight, BASE_SPEED, "textures/particles/geyser_base.png"));
			}
		}
		for (int i = 0; i < waterHeight + 2; i++) {
			CustomParticles.spawnParticle(worldObj, new GeyserPlumeFX(worldObj, posX, posY, posZ, waterHeight));
		}
		if (particleAge % POOF_INTERVAL == 0) {
			for (int i = 0; i < POOF_AMOUNT; i++) {
				CustomParticles.spawnParticle(worldObj, new GeyserSteamFX(worldObj, posX, posY, posZ, waterHeight, POOF_SPEED, "textures/particles/geyser_poof.png"));
			}
		}
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
	}
}
