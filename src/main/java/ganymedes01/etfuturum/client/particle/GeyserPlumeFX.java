package ganymedes01.etfuturum.client.particle;

import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Water that a geyser shoots up. It gets slower and bigger on its way, and ends at a height that depends on the water above the geyser.
 */
public class GeyserPlumeFX extends EtFuturumFXParticle {

	private static final int TEXTURES = 8;
	private static final int TICKS_AFTER_END = 5;

	private final double startY;
	private final double maxY;
	private final double startSpeed;
	private final double sprayX;
	private final double sprayZ;
	private final float minScale;
	private final float maxScale;
	private boolean ended;

	public GeyserPlumeFX(World world, double x, double y, double z, int waterHeight) {
		super(world, x, y, z, 0, 0, 0, 1, 1, 0xFFFFFFFF, "textures/particles/geyser_plume.png", TEXTURES);
		int height = 5 * Math.max(1, waterHeight);
		setPosition(x + (rand.nextFloat() - 0.5D) * 0.2D, y + rand.nextFloat(), z + (rand.nextFloat() - 0.5D) * 0.2D);
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		noClip = false;
		particleMaxAge = height * 5;
		startY = posY;
		maxY = startY + height - 1;
		startSpeed = (waterHeight == 1 ? 1.5D : 1) * height * 1.45D * 0.04D;
		motionX = 0;
		motionY = startSpeed;
		motionZ = 0;
		sprayX = (rand.nextFloat() - 0.5D) * 0.2D;
		sprayZ = (rand.nextFloat() - 0.5D) * 0.2D;
		float scale = (rand.nextFloat() * 0.5F + 0.5F) * 1.5F;
		minScale = scale * (2 + height / 8.0F);
		maxScale = scale * (3 + height / 8.0F);
		particleScale = minScale;
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (particleAge++ >= particleMaxAge) {
			setDead();
			return;
		}
		double progress = MathHelper.clamp_double((posY - startY) / (maxY - startY), 0, 1);
		motionY = ended ? 0 : motionY - startSpeed * progress * progress * progress * 0.12D;
		motionX = progress * sprayX;
		motionZ = progress * sprayZ;
		moveEntity(motionX, motionY, motionZ);
		if (!ended && (motionY <= 0 || posY > maxY || posY == prevPosY)) {
			ended = true;
			particleMaxAge = Math.min(particleMaxAge, particleAge + TICKS_AFTER_END);
		}
		particleScale = minScale + (float) progress * (maxScale - minScale);
		currentTexture = Math.min(particleAge * textures / Math.max(particleMaxAge, 1), textures - 1);
	}
}
