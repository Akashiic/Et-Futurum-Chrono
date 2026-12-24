package ganymedes01.etfuturum.client.gui;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

/**
 * Shows how far the dash of a nautilus is charged. It is there instead of the experience bar while it is needed.
 */
public final class NautilusDashBar {

	public static final NautilusDashBar INSTANCE = new NautilusDashBar();

	private static final ResourceLocation COOLDOWN_TEXTURE = new ResourceLocation("textures/gui/nautilus_dash_cooldown.png");
	private static final int WIDTH = 182;
	private static final int HEIGHT = 5;

	private NautilusDashBar() {
	}

	@SubscribeEvent
	public void onRenderExperience(RenderGameOverlayEvent.Pre event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE || mc.thePlayer == null || !(mc.thePlayer.ridingEntity instanceof EntityAbstractNautilus nautilus)
				|| !nautilus.isSaddled() || nautilus.getDashCooldown() <= 0 && nautilus.getDashCharge() <= 0) {
			return;
		}
		event.setCanceled(true);
		int x = event.resolution.getScaledWidth() / 2 - WIDTH / 2;
		int y = event.resolution.getScaledHeight() - 29;
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_BLEND);
		mc.getTextureManager().bindTexture(Gui.icons);
		mc.ingameGUI.drawTexturedModalRect(x, y, 0, 84, WIDTH, HEIGHT);
		if (nautilus.getDashCooldown() > 0) {
			mc.getTextureManager().bindTexture(COOLDOWN_TEXTURE);
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
			mc.getTextureManager().bindTexture(Gui.icons);
		} else {
			mc.ingameGUI.drawTexturedModalRect(x, y, 0, 89, Math.round(nautilus.getDashCharge() * WIDTH), HEIGHT);
		}
		GL11.glEnable(GL11.GL_BLEND);
	}
}
