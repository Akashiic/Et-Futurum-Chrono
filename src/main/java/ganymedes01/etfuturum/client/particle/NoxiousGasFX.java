package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

public class NoxiousGasFX extends EtFuturumFXParticle {

	private static final int TEXTURES = 8;

	public NoxiousGasFX(World world, double x, double y, double z) {
		super(world, x, y, z, 0, 0, 0, (int) (18 / (particleRand.nextFloat() * 0.5D + 0.5D)), (particleRand.nextFloat() * 0.5F + 0.5F) * 4.5F, 0xFFFFFFFF, "textures/particles/noxious_gas.png", TEXTURES);
		particleGravity = -0.02F;
		fadeAway = true;
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		currentTexture = Math.min(particleAge * textures / particleMaxAge, textures - 1);
	}
}
