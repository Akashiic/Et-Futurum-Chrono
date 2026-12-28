package ganymedes01.etfuturum.client.options;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

/**
 * Says in a corner that the world is being saved.
 */
public final class AutosaveIndicator {

	private static final float CHANGE = 0.2F;
	private static final int MARGIN = 5;
	private static final int LINE_HEIGHT = 9;
	/** The font draws texts with less than that as if they were opaque */
	private static final int MIN_ALPHA = 4;

	private static volatile boolean isSaving;
	private static volatile boolean isDone;

	private float strength;
	private float prevStrength;

	private AutosaveIndicator() {
	}

	public static void register() {
		AutosaveIndicator indicator = new AutosaveIndicator();
		FMLCommonHandler.instance().bus().register(indicator);
		MinecraftForge.EVENT_BUS.register(indicator);
	}

	/**
	 * On the thread of the server.
	 */
	public static void onStart() {
		isDone = false;
		isSaving = true;
	}

	/**
	 * It stays until it was seen in a tick, because most worlds are saved in less time than that.
	 */
	public static void onEnd() {
		isDone = true;
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.START) {
			return;
		}
		prevStrength = strength;
		strength += CHANGE * ((isSaving ? 1 : 0) - strength);
		if (isDone) {
			isSaving = false;
		}
	}

	@SubscribeEvent
	public void onDrawText(RenderGameOverlayEvent.Post event) {
		if (event.type != RenderGameOverlayEvent.ElementType.TEXT || !ModernOption.AUTOSAVE_INDICATOR.isOn()) {
			return;
		}
		int alpha = (int) (255 * Math.min(1, prevStrength + (strength - prevStrength) * event.partialTicks));
		if (alpha < MIN_ALPHA) {
			return;
		}
		FontRenderer font = Minecraft.getMinecraft().fontRenderer;
		String text = I18n.format("menu.savingLevel");
		int x = event.resolution.getScaledWidth() - font.getStringWidth(text) - MARGIN;
		int y = event.resolution.getScaledHeight() - LINE_HEIGHT - MARGIN;
		TextBackground.draw(font, text, x, y, alpha);
		GL11.glEnable(GL11.GL_BLEND);
		font.drawStringWithShadow(text, x, y, alpha << 24 | 0xFFFFFF);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
