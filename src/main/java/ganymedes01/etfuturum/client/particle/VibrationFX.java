package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Flies from where a vibration was made to the block that hears it and arrives there at the end of its lifetime.
 */
public class VibrationFX extends OrientedFX {

	private static final int FRAMES = 7;
	private static final float SIZE = 0.3F;
	private static final float PI = (float) Math.PI;

	private final double targetX;
	private final double targetY;
	private final double targetZ;
	private final float yaw;
	private final float pitch;

	public VibrationFX(World world, double x, double y, double z, double targetX, double targetY, double targetZ, int travelTime) {
		super(world, x, y, z, travelTime, "textures/particles/vibration.png");
		this.targetX = targetX;
		this.targetY = targetY;
		this.targetZ = targetZ;
		double distanceX = x - targetX;
		double distanceY = y - targetY;
		double distanceZ = z - targetZ;
		yaw = (float) Math.atan2(distanceX, distanceZ);
		pitch = (float) Math.atan2(distanceY, Math.sqrt(distanceX * distanceX + distanceZ * distanceZ)) + PI / 2;
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		if (++particleAge >= particleMaxAge) {
			setDead();
			return;
		}
		double progress = 1.0D / (particleMaxAge - particleAge);
		setPosition(posX + (targetX - posX) * progress, posY + (targetY - posY) * progress, posZ + (targetZ - posZ) * progress);
	}

	@Override
	protected void addQuads(Tessellator tessellator, double x, double y, double z, float partialTicks) {
		float sway = MathHelper.sin((particleAge + partialTicks - PI * 2) * 0.05F) * 2.0F;
		double frame = worldObj.getTotalWorldTime() % FRAMES;
		tessellator.setColorRGBA_F(1, 1, 1, 1);
		addQuad(tessellator, x, y, z, SIZE, yaw, -pitch, sway, frame / FRAMES, (frame + 1) / FRAMES);
		addQuad(tessellator, x, y, z, SIZE, yaw - PI, pitch, sway, frame / FRAMES, (frame + 1) / FRAMES);
	}
}
