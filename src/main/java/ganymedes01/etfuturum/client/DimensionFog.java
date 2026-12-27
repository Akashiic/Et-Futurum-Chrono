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
 * The fog of the biomes of the Nether, of the End, and the one inside of lava. The color of the biomes around is only looked up once per tick.
 */
public class DimensionFog {

	public static final DimensionFog INSTANCE = new DimensionFog();

	private static final float START = 10;
	private static final float END = 96;

	private final float[] color = new float[3];
	private final float[] prevColor = new float[3];
	private World lastWorld;
	private boolean isEnd;

	private DimensionFog() {
	}

	public void tick(World world, EntityLivingBase viewer) {
		boolean isNether = ConfigWorld.netherFog && NetherAmbience.isNether(world);
		isEnd = ConfigWorld.endFog && EndAmbience.isEnd(world);
		if (viewer == null || !isNether && !isEnd) {
			lastWorld = null;
			return;
		}
		System.arraycopy(color, 0, prevColor, 0, 3);
		if (isEnd) {
			color[0] = (EndAmbience.FOG_COLOR >> 16 & 255) / 255F;
			color[1] = (EndAmbience.FOG_COLOR >> 8 & 255) / 255F;
			color[2] = (EndAmbience.FOG_COLOR & 255) / 255F;
		} else {
			BiomeColorSampler.sample(world, viewer.posX, viewer.posZ, NetherAmbience::getFogColor, color);
		}
		if (world != lastWorld) {
			System.arraycopy(color, 0, prevColor, 0, 3);
			lastWorld = world;
		}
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
			if (isEnd && !DragonFightStatus.INSTANCE.isActive()) {
				//Only hides where the world ends. In 1.7.10 the End always looked as if there was a fight.
				setFog(far - MathHelper.clamp_float(far / 10, 4, 64), far);
			} else {
				setFog(START, Math.min(END, far));
			}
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
