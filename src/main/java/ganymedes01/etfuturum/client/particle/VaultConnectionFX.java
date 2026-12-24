package ganymedes01.etfuturum.client.particle;

import net.minecraft.world.World;

/**
 * Flies from a player to a vault and fades in.
 */
public class VaultConnectionFX extends NautilusFX {

	private static final float MAX_ALPHA = 0.6F;

	public VaultConnectionFX(World world, double x, double y, double z, double offsetX, double offsetY, double offsetZ) {
		super(world, x, y, z, offsetX, offsetY, offsetZ, "textures/particles/vault_connection.png");
		particleScale *= 1.5F;
		setAlphaF(0);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();
		setAlphaF(Math.max((float) particleAge / particleMaxAge - 0.25F, 0) / 0.75F * MAX_ALPHA);
	}

	@Override
	public int getBrightnessForRender(float partialTicks) {
		return super.getBrightnessForRender(partialTicks) & 0xFF0000 | 0xF0;
	}
}
