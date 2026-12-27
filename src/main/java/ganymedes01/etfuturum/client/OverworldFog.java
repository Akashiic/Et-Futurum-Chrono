package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.world.overworld.biome.OverworldBiome;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import java.util.Arrays;

/**
 * Some of the new biomes have a fog of their own color. It is relative to the normal one, so that the time of day, the weather and other mods still change it.
 */
public final class OverworldFog {

	public static final OverworldFog INSTANCE = new OverworldFog();

	private final float[] normal = {(OverworldBiome.DEFAULT_FOG_COLOR >> 16 & 255) / 255F, (OverworldBiome.DEFAULT_FOG_COLOR >> 8 & 255) / 255F,
			(OverworldBiome.DEFAULT_FOG_COLOR & 255) / 255F};
	private final float[] color = new float[3];
	private final float[] prevColor = new float[3];
	private World lastWorld;

	private OverworldFog() {
	}

	public void tick(World world, EntityLivingBase viewer) {
		if (viewer == null || !world.provider.isSurfaceWorld()) {
			lastWorld = null;
			return;
		}
		System.arraycopy(color, 0, prevColor, 0, 3);
		BiomeColorSampler.sample(world, viewer.posX, viewer.posZ, OverworldFog::getFogColor, color);
		if (world != lastWorld) {
			System.arraycopy(color, 0, prevColor, 0, 3);
			lastWorld = world;
		}
	}

	private static int getFogColor(BiomeGenBase biome) {
		return biome instanceof OverworldBiome own ? own.getFogColor() : OverworldBiome.DEFAULT_FOG_COLOR;
	}

	public Vec3 apply(World world, Vec3 fog, float partialTicks) {
		if (world != lastWorld || Arrays.equals(color, normal) && Arrays.equals(prevColor, normal)) {
			return fog;
		}
		return Vec3.createVectorHelper(fog.xCoord * getFactor(0, partialTicks), fog.yCoord * getFactor(1, partialTicks), fog.zCoord * getFactor(2, partialTicks));
	}

	private float getFactor(int channel, float partialTicks) {
		return (prevColor[channel] + (color[channel] - prevColor[channel]) * partialTicks) / normal[channel];
	}
}
