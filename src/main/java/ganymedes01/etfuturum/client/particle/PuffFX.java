package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * Puffs, flakes and dust, drawn with the first eight sprites of the sheet of vanilla. There can be thousands of these, so they are drawn
 * together with the ones of vanilla.
 */
public class PuffFX extends EntityFX {

	private static final int SPRITES = 8;
	private static final int DUST_COLOR = 0xBAB1C2;

	private final int firstSprite;
	private final int lastSprite;
	private final boolean growsIn;
	private float size;
	private double gravity;
	private double friction = 0.96D;
	private double gravityChange = 1;
	private double frictionChange = 1;
	private int brightness = -1;

	/**
	 * Moves randomly at first, like any particle.
	 */
	private PuffFX(World world, double x, double y, double z, int firstSprite, int lastSprite, boolean growsIn) {
		super(world, x, y, z, 0, 0, 0);
		this.firstSprite = firstSprite;
		this.lastSprite = lastSprite;
		this.growsIn = growsIn;
		noClip = true;
		size = particleScale;
		updateSprite();
	}

	private void setMotion(double x, double y, double z) {
		motionX = x;
		motionY = y;
		motionZ = z;
	}

	private void setLifetime(double ticks) {
		particleMaxAge = Math.max((int) (ticks / (rand.nextFloat() * 0.8D + 0.2D)), 1);
	}

	static PuffFX createDragonBreath(World world, double x, double y, double z, double mX, double mY, double mZ) {
		PuffFX particle = new PuffFX(world, x, y, z, 5, 7, true);
		particle.setMotion(mX, mY, mZ);
		particle.setRBGColorF(0.7176F + particle.rand.nextFloat() * 0.1569F, 0, 0.8235F + particle.rand.nextFloat() * 0.1529F);
		particle.size *= 0.75F;
		particle.setLifetime(20);
		return particle;
	}

	/**
	 * What comes out of a decorated pot when something is put into it.
	 */
	static PuffFX createDustPlume(World world, double x, double y, double z) {
		PuffFX particle = new PuffFX(world, x, y, z, 7, 0, true);
		particle.setMotion(particle.motionX * 0.7D, particle.motionY * 0.6D + 0.15D, particle.motionZ * 0.7D);
		particle.setColor(DUST_COLOR, particle.rand.nextFloat() * 0.2F);
		particle.size *= 0.75F;
		particle.setLifetime(7);
		particle.gravity = 0.02D;
		particle.gravityChange = 0.88D;
		particle.frictionChange = 0.92D;
		return particle;
	}

	/**
	 * @param white Falls slower and gets blown around, like in basalt deltas
	 */
	static PuffFX createAsh(World world, double x, double y, double z, boolean white) {
		PuffFX particle = new PuffFX(world, x, y, z, 0, 0, true);
		particle.setMotion(particle.motionX * 0.1D, particle.motionY * -0.1D, particle.motionZ * 0.1D);
		if (white) {
			particle.motionX -= particle.randomDirection() * particle.randomDirection() * 0.19D;
			particle.motionY -= particle.rand.nextFloat() * particle.rand.nextFloat() * 0.25D;
			particle.motionZ -= particle.randomDirection() * particle.randomDirection() * 0.19D;
			particle.setColor(DUST_COLOR, 0);
			particle.gravity = 0.0005D;
		} else {
			float brightness = particle.rand.nextFloat() * 0.5F;
			particle.setRBGColorF(brightness, brightness, brightness);
			particle.gravity = 0.004D;
		}
		particle.size *= 0.75F;
		particle.setLifetime(20);
		return particle;
	}

	static PuffFX createSnowflake(World world, double x, double y, double z, double mX, double mY, double mZ) {
		PuffFX particle = new PuffFX(world, x, y, z, 7, 0, false);
		particle.setMotion(mX + particle.randomDirection() * 0.05D, mY + particle.randomDirection() * 0.05D, mZ + particle.randomDirection() * 0.05D);
		particle.setRBGColorF(0.923F, 0.964F, 0.999F);
		particle.size = particle.rand.nextFloat() * particle.rand.nextFloat() + 1;
		particle.setLifetime(16);
		particle.particleMaxAge += 2;
		particle.gravity = 0.009D;
		particle.friction = 0.95D;
		particle.noClip = false;
		return particle;
	}

	private double randomDirection() {
		return rand.nextFloat() * 2 - 1;
	}

	private void setColor(int color, float darker) {
		setRBGColorF((color >> 16 & 255) / 255F - darker, (color >> 8 & 255) / 255F - darker, (color & 255) / 255F - darker);
	}

	private void updateSprite() {
		int step = Math.min(particleAge * (Math.abs(lastSprite - firstSprite) + 1) / Math.max(particleMaxAge, 1), SPRITES - 1);
		setParticleTextureIndex(firstSprite <= lastSprite ? Math.min(firstSprite + step, lastSprite) : Math.max(firstSprite - step, lastSprite));
	}

	@Override
	public void onUpdate() {
		prevPosX = posX;
		prevPosY = posY;
		prevPosZ = posZ;
		brightness = -1;
		if (particleAge++ >= particleMaxAge) {
			setDead();
			return;
		}
		updateSprite();
		gravity *= gravityChange;
		friction *= frictionChange;
		motionY -= gravity;
		moveEntity(motionX, motionY, motionZ);
		motionX *= friction;
		motionY *= friction;
		motionZ *= friction;
	}

	/**
	 * Looked up once per tick instead of every frame.
	 */
	@Override
	public int getBrightnessForRender(float partialTicks) {
		if (brightness == -1) {
			brightness = super.getBrightnessForRender(partialTicks);
		}
		return brightness;
	}

	@Override
	public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rxz, float rz, float ryz, float rxy) {
		particleScale = growsIn ? size * MathHelper.clamp_float((particleAge + partialTicks) / particleMaxAge * 32, 0, 1) : size;
		super.renderParticle(tessellator, partialTicks, rx, rxz, rz, ryz, rxy);
	}
}
