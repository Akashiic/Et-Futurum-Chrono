package ganymedes01.etfuturum.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * One of the rings that rise from a sculk shrieker.
 */
public class ShriekFX extends OrientedFX {

	private static final float SIZE = 0.85F;
	private static final float ANGLE = 1.0472F;

	private int delay;

	public ShriekFX(World world, double x, double y, double z, int delay) {
		super(world, x, y, z, 30, "textures/particles/shriek.png");
		this.delay = delay;
		this.motionY = 0.1D;
	}

	@Override
	public void onUpdate() {
		if (delay > 0) {
			delay--;
		} else {
			super.onUpdate();
		}
	}

	@Override
	protected void addQuads(Tessellator tessellator, double x, double y, double z, float partialTicks) {
		if (delay > 0) {
			return;
		}
		float progress = MathHelper.clamp_float((particleAge + partialTicks) / particleMaxAge, 0.0F, 1.0F);
		float size = SIZE * progress * 0.75F;
		tessellator.setColorRGBA_F(1, 1, 1, 1 - progress);
		addQuad(tessellator, x, y, z, size, 0, -ANGLE, 0, 0, 1);
		addQuad(tessellator, x, y, z, size, (float) -Math.PI, ANGLE, 0, 0, 1);
	}
}
