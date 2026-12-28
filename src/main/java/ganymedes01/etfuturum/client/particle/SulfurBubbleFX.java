package ganymedes01.etfuturum.client.particle;

import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class SulfurBubbleFX extends DeferredBubbleFX {

	private static final double HEIGHT = 3;
	private static final float MAX_SCALE = 1.5F;

	private final double startY;
	private final float startScale;

	public SulfurBubbleFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0);
		motionX = (rand.nextFloat() * 2 - 1) * 0.02D;
		motionY = 0;
		motionZ = (rand.nextFloat() * 2 - 1) * 0.02D;
		startY = y;
		startScale = 0.2F + 0.2F * rand.nextFloat();
		particleScale = startScale;
	}

	@Override
	public boolean isWhite() {
		return true;
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		motionY += 0.0016D;
		moveEntity(motionX, motionY, motionZ);
		motionX = motionX * 0.85D + getWiggle();
		motionY *= 0.85D;
		motionZ = motionZ * 0.85D + getWiggle();
		boolean inWater = worldObj.getBlock(MathHelper.floor_double(posX), MathHelper.floor_double(posY), MathHelper.floor_double(posZ)).getMaterial() == Material.water;
		if (!inWater || posY >= startY + HEIGHT || posY <= prevPosY) {
			setDead();
			return;
		}
		moveEntity(motionX, 0, motionZ);
		particleScale = startScale + (float) ((posY - startY) / HEIGHT) * (MAX_SCALE - startScale);
	}

	private double getWiggle() {
		return rand.nextFloat() * 0.0015D * (rand.nextBoolean() ? 1 : -1);
	}
}
