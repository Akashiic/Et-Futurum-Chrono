package ganymedes01.etfuturum.client.renderer.item;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.items.ItemSpyglass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

/**
 * What the player sees through a spyglass, and what others see.
 */
public final class SpyglassView {

	public static final SpyglassView INSTANCE = new SpyglassView();

	private static final ResourceLocation SCOPE = new ResourceLocation("textures/misc/spyglass_scope.png");
	private static final float ZOOM = 0.1F;
	private static final float START_SCALE = 0.5F;
	private static final float SCALE = 1.125F;
	private static final float PIXEL = 0.0625F;

	private float scale = START_SCALE;
	private float lastPartialTicks;

	private SpyglassView() {
	}

	/**
	 * @return If the player of this client looks through one
	 */
	public static boolean isActive() {
		Minecraft mc = Minecraft.getMinecraft();
		return mc.thePlayer != null && mc.gameSettings.thirdPersonView == 0 && mc.renderViewEntity == mc.thePlayer && isUsing(mc.thePlayer);
	}

	public static boolean isUsing(EntityPlayer player) {
		return player.isUsingItem() && ItemSpyglass.isSpyglass(player.getItemInUse());
	}

	@SubscribeEvent
	public void onFov(FOVUpdateEvent event) {
		if (isActive()) {
			event.newfov = ZOOM;
		}
	}

	@SubscribeEvent
	public void onHand(RenderHandEvent event) {
		if (isActive()) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.START) {
			return;
		}
		float passed = event.renderTickTime - lastPartialTicks;
		lastPartialTicks = event.renderTickTime;
		if (!isActive()) {
			scale = START_SCALE;
		} else {
			scale += (SCALE - scale) * Math.min((passed < 0 ? passed + 1 : passed) * 0.5F, 1);
		}
	}

	@SubscribeEvent
	public void onOverlay(RenderGameOverlayEvent.Pre event) {
		if (event.type != RenderGameOverlayEvent.ElementType.HELMET || !isActive()) {
			return;
		}
		int width = event.resolution.getScaledWidth();
		int height = event.resolution.getScaledHeight();
		int size = (int) (Math.min(width, height) * scale);
		int left = (width - size) / 2;
		int top = (height - size) / 2;
		int right = left + size;
		int bottom = top + size;
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glColor4f(1, 1, 1, 1);
		Minecraft.getMinecraft().getTextureManager().bindTexture(SCOPE);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(left, bottom, -90, 0, 1);
		tessellator.addVertexWithUV(right, bottom, -90, 1, 1);
		tessellator.addVertexWithUV(right, top, -90, 1, 0);
		tessellator.addVertexWithUV(left, top, -90, 0, 0);
		tessellator.draw();
		int black = 0xFF000000;
		Gui.drawRect(0, bottom, width, height, black);
		Gui.drawRect(0, 0, width, top, black);
		Gui.drawRect(0, top, left, bottom, black);
		Gui.drawRect(right, top, width, bottom, black);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glColor4f(1, 1, 1, 1);
	}

	/**
	 * It is held to the eye, so it moves with the head and not with the arm.
	 */
	@SubscribeEvent
	public void onPlayer(RenderPlayerEvent.Specials.Post event) {
		if (!isUsing(event.entityPlayer)) {
			return;
		}
		GL11.glPushMatrix();
		event.renderer.modelBipedMain.bipedHead.postRender(PIXEL);
		GL11.glTranslatef(0, -0.25F, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glScalef(0.625F, -0.625F, -0.625F);
		GL11.glTranslatef(2.5F * PIXEL, -PIXEL, 0);
		HandTransforms.display(90, 0, 0, 0, 0, -16, 1.6F);
		ItemSpyglassRenderer.renderModel(event.entityPlayer.getItemInUse());
		GL11.glPopMatrix();
	}
}
