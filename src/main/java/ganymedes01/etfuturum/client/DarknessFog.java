package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.potion.ModPotions;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.NVFogDistance;

/**
 * The black fog of the darkness effect, which fades in and out and pulsates every four seconds.
 */
public class DarknessFog {

	public static final DarknessFog INSTANCE = new DarknessFog();

	private static final int FADE_TICKS = 22;
	private static final float DISTANCE = 15;
	private static final float PULSE_STRENGTH = 0.45F;

	private float strength, prevStrength;

	private DarknessFog() {
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		prevStrength = strength;
		EntityLivingBase viewer = Minecraft.getMinecraft().renderViewEntity;
		if (viewer == null) {
			strength = prevStrength = 0;
			return;
		}
		PotionEffect effect = viewer.getActivePotionEffect(ModPotions.darkness);
		float change = effect != null && effect.getDuration() > FADE_TICKS ? 1F / FADE_TICKS : -1F / FADE_TICKS;
		strength = Math.max(0, Math.min(1, strength + change));
	}

	private float getStrength(double partialTicks) {
		return prevStrength + (strength - prevStrength) * (float) partialTicks;
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
		float current = getStrength(event.renderPartialTicks);
		if (current <= 0 || event.block.getMaterial() == Material.lava || event.entity.isPotionActive(Potion.blindness)) {
			return;
		}
		float far = Minecraft.getMinecraft().gameSettings.renderDistanceChunks * 16;
		double pulse = Math.max(0, Math.cos((event.entity.ticksExisted + event.renderPartialTicks) * Math.PI * 0.025D)) * PULSE_STRENGTH * ModernOption.DARKNESS_PULSING.getScale();
		float distance = far + ((float) (DISTANCE * (1 - pulse)) - far) * current;
		GL11.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
		GL11.glFogf(GL11.GL_FOG_START, distance * 0.75F * (1 - (float) pulse * current));
		GL11.glFogf(GL11.GL_FOG_END, distance);
		if (GLContext.getCapabilities().GL_NV_fog_distance) {
			GL11.glFogi(NVFogDistance.GL_FOG_DISTANCE_MODE_NV, NVFogDistance.GL_EYE_RADIAL_NV);
		}
		event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onFogColors(EntityViewRenderEvent.FogColors event) {
		float light = 1 - getStrength(event.renderPartialTicks);
		event.red *= light * light;
		event.green *= light * light;
		event.blue *= light * light;
	}
}
