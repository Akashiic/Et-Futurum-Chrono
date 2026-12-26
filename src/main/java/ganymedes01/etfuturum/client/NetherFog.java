package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigWorld;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.NVFogDistance;

/**
 * The fog of the biomes of the Nether, and the one inside of lava. The color of the biomes around is only looked up once per tick.
 */
public class NetherFog {

	public static final NetherFog INSTANCE = new NetherFog();

	private static final float START = 10;
	private static final float END = 96;

	/**
	 * Biomes are sampled every four blocks, with these weights.
	 */
	private static final double[] KERNEL = {0, 1, 4, 6, 4, 1, 0};
	private static final int SAMPLES = 6;

	private final float[] color = new float[3];
	private final float[] prevColor = new float[3];
	private World lastWorld;

	private NetherFog() {
	}

	public void tick(World world, EntityLivingBase viewer) {
		if (viewer == null || !ConfigWorld.netherFog || !NetherAmbience.isNether(world)) {
			lastWorld = null;
			return;
		}
		System.arraycopy(color, 0, prevColor, 0, 3);
		sampleColor(world, viewer.posX, viewer.posZ);
		if (world != lastWorld) {
			System.arraycopy(color, 0, prevColor, 0, 3);
			lastWorld = world;
		}
	}

	private void sampleColor(World world, double posX, double posZ) {
		double x = posX / 4 - 0.5D;
		double z = posZ / 4 - 0.5D;
		int firstX = MathHelper.floor_double(x);
		int firstZ = MathHelper.floor_double(z);
		double offsetX = x - firstX;
		double offsetZ = z - firstZ;
		double red = 0, green = 0, blue = 0, total = 0;
		for (int i = 0; i < SAMPLES; i++) {
			double weightX = getWeight(i, offsetX);
			for (int j = 0; j < SAMPLES; j++) {
				double weight = weightX * getWeight(j, offsetZ);
				int fog = NetherAmbience.getFogColor(world.getBiomeGenForCoords((firstX - 2 + i) * 4 + 2, (firstZ - 2 + j) * 4 + 2));
				red += (fog >> 16 & 255) * weight;
				green += (fog >> 8 & 255) * weight;
				blue += (fog & 255) * weight;
				total += weight;
			}
		}
		color[0] = (float) (red / total / 255);
		color[1] = (float) (green / total / 255);
		color[2] = (float) (blue / total / 255);
	}

	private static double getWeight(int sample, double offset) {
		return KERNEL[sample + 1] + (KERNEL[sample] - KERNEL[sample + 1]) * offset;
	}

	/**
	 * Replaces the color of vanilla, which also gets darker the darker the place of the player is. The rest is the same as in vanilla.
	 */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void onFogColors(EntityViewRenderEvent.FogColors event) {
		Material material = event.block.getMaterial();
		if (lastWorld == null || event.entity.worldObj != lastWorld || material == Material.lava || material == Material.water) {
			return;
		}
		float partialTicks = (float) event.renderPartialTicks;
		float light = getSkyFactor() * getDarkness(event.entity, partialTicks);
		float red = interpolate(0, partialTicks) * light;
		float green = interpolate(1, partialTicks) * light;
		float blue = interpolate(2, partialTicks) * light;

		float boss = event.renderer.bossColorModifier <= 0 ? 0
				: event.renderer.bossColorModifierPrev + (event.renderer.bossColorModifier - event.renderer.bossColorModifierPrev) * partialTicks;
		red *= 1 - 0.3F * boss;
		green *= 1 - 0.4F * boss;
		blue *= 1 - 0.4F * boss;

		float brightest = Math.max(red, Math.max(green, blue));
		if (brightest > 0 && event.entity.isPotionActive(Potion.nightVision)) {
			int duration = event.entity.getActivePotionEffect(Potion.nightVision).getDuration();
			float strength = duration > 200 ? 1 : 0.7F + MathHelper.sin((duration - partialTicks) * (float) Math.PI * 0.2F) * 0.3F;
			float scale = 1 + (1 / brightest - 1) * strength;
			red *= scale;
			green *= scale;
			blue *= scale;
		}

		if (Minecraft.getMinecraft().gameSettings.anaglyph) {
			float left = (red * 30 + green * 59 + blue * 11) / 100;
			green = (red * 30 + green * 70) / 100;
			blue = (red * 30 + blue * 70) / 100;
			red = left;
		}
		event.red = red;
		event.green = green;
		event.blue = blue;
	}

	private float interpolate(int channel, float partialTicks) {
		return prevColor[channel] + (color[channel] - prevColor[channel]) * partialTicks;
	}

	/**
	 * The shorter the render distance, the more of the black sky is mixed in.
	 */
	private static float getSkyFactor() {
		float distance = Math.min(Minecraft.getMinecraft().gameSettings.renderDistanceChunks / 32F, 1);
		return (float) Math.pow(0.25F + 0.75F * distance, 0.25D);
	}

	private static float getDarkness(EntityLivingBase entity, float partialTicks) {
		double light = (entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks) * entity.worldObj.provider.getVoidFogYFactor();
		if (entity.isPotionActive(Potion.blindness)) {
			int duration = entity.getActivePotionEffect(Potion.blindness).getDuration();
			light = duration < 20 ? light * (1 - duration / 20F) : 0;
		}
		light = MathHelper.clamp_double(light, 0, 1);
		return (float) (light * light);
	}

	/**
	 * After the darkness effect, which has its own fog. Canceling it keeps other mods from changing the distance later.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
		if (event.entity.isPotionActive(Potion.blindness)) {
			return;
		}
		Material material = event.block.getMaterial();
		float far = Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16;
		if (material == Material.lava) {
			if (!ConfigWorld.lavaFog) {
				return;
			}
			if (event.entity instanceof EntityPlayer player && SpectatorMode.isSpectator(player)) {
				setFog(-8, far * 0.5F);
			} else if (event.entity.isPotionActive(Potion.fireResistance)) {
				setFog(0, 5);
			} else {
				setFog(0.25F, 1);
			}
		} else if (lastWorld != null && event.entity.worldObj == lastWorld && material != Material.water) {
			setFog(START, Math.min(END, far));
		} else {
			return;
		}
		event.setCanceled(true);
	}

	private static void setFog(float start, float end) {
		GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
		GL11.glFogf(GL11.GL_FOG_START, start);
		GL11.glFogf(GL11.GL_FOG_END, end);
		if (GLContext.getCapabilities().GL_NV_fog_distance) {
			GL11.glFogi(NVFogDistance.GL_FOG_DISTANCE_MODE_NV, NVFogDistance.GL_EYE_RADIAL_NV);
		}
	}
}
