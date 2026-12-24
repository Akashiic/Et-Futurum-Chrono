package ganymedes01.etfuturum.client.renderer;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityDisplay;
import ganymedes01.etfuturum.potion.PotionGlowing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.lang.reflect.Method;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Outlines what has the glowing effect, and displays that glow. The glowing entities are drawn once more into a framebuffer of our own, whose edges then
 * go over the picture. So nothing but color is written to the framebuffer of the game, whose depth and stencil stay as they are.
 */
public class GlowOutlineRenderer {

	public static final GlowOutlineRenderer INSTANCE = new GlowOutlineRenderer();

	private static final int DEFAULT_COLOR = 0xFFFFFF;
	private static final float LINES_PER_PIXEL = 540;
	private static final float MIN_WIDTH = 2;
	private static final int DIRECTIONS = 8;

	private final List<Entity> glowing = new ArrayList<>();
	private final IntBuffer viewport = BufferUtils.createIntBuffer(16);
	private Framebuffer silhouette;
	private Framebuffer outline;
	private boolean drawing;

	private Object shaderApi;
	private Method shaderPackInUse;

	private GlowOutlineRenderer() {
		try {
			Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			shaderPackInUse = api.getMethod("isShaderPackInUse");
			shaderApi = api.getMethod("getInstance").invoke(null);
		} catch (ReflectiveOperationException | LinkageError e) {
			shaderPackInUse = null;
		}
	}

	private boolean isShaderPackInUse() {
		try {
			return shaderPackInUse != null && (Boolean) shaderPackInUse.invoke(shaderApi);
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		glowing.clear();
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.theWorld != null) {
			for (Object entity : mc.theWorld.loadedEntityList) {
				if (entity instanceof EntityLivingBase living && PotionGlowing.isGlowing(living) || entity instanceof EntityDisplay display && display.isGlowing()) {
					glowing.add((Entity) entity);
				}
			}
		}
		if (glowing.isEmpty() && silhouette != null) {
			silhouette.deleteFramebuffer();
			outline.deleteFramebuffer();
			silhouette = outline = null;
			mc.getFramebuffer().bindFramebuffer(false);
		}
	}

	/**
	 * No name tags in the outline.
	 */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onRenderSpecials(RenderLivingEvent.Specials.Pre event) {
		if (drawing) {
			event.setCanceled(true);
		}
	}

	@SubscribeEvent
	public void onRenderWorldLast(RenderWorldLastEvent event) {
		if (glowing.isEmpty() || !OpenGlHelper.isFramebufferEnabled() || isShaderPackInUse()) {
			return;
		}
		Map<Integer, List<Entity>> visible = getVisible(event.partialTicks);
		if (visible.isEmpty()) {
			return;
		}
		int framebuffer = GL11.glGetInteger(GL30.GL_FRAMEBUFFER_BINDING);
		viewport.clear();
		GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
		prepareFramebuffers(viewport.get(2), viewport.get(3));
		try {
			for (Map.Entry<Integer, List<Entity>> entry : visible.entrySet()) {
				drawSilhouettes(entry.getValue(), event.partialTicks);
				beginScreen();
				drawEdges(entry.getKey());
				bindGameFramebuffer(framebuffer);
				OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
				drawTexture(outline, 0, 0);
				endScreen();
			}
		} finally {
			bindGameFramebuffer(framebuffer);
		}
	}

	private Map<Integer, List<Entity>> getVisible(float partialTicks) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityLivingBase viewer = mc.renderViewEntity;
		Map<Integer, List<Entity>> visible = new HashMap<>();
		if (viewer == null) {
			return visible;
		}
		Vec3 eyes = viewer.getPosition(partialTicks);
		Frustrum frustum = new Frustrum();
		frustum.setPosition(RenderManager.renderPosX, RenderManager.renderPosY, RenderManager.renderPosZ);
		for (Entity entity : glowing) {
			boolean isOwnView = entity == viewer && mc.gameSettings.thirdPersonView == 0 && !viewer.isPlayerSleeping();
			if (!entity.isDead && !isOwnView && entity.isInRangeToRender3d(eyes.xCoord, eyes.yCoord, eyes.zCoord)
					&& (entity.ignoreFrustumCheck || frustum.isBoundingBoxInFrustum(entity.boundingBox))) {
				visible.computeIfAbsent(getColor(entity), color -> new ArrayList<>()).add(entity);
			}
		}
		return visible;
	}

	/**
	 * That of the team or the display, if it has one.
	 */
	private static int getColor(Entity entity) {
		if (entity instanceof EntityDisplay display) {
			return display.getGlowColor();
		}
		if (!(entity instanceof EntityLivingBase living) || !(living.getTeam() instanceof ScorePlayerTeam team)) {
			return DEFAULT_COLOR;
		}
		String prefix = team.getColorPrefix();
		for (int i = prefix.length() - 2; i >= 0; i--) {
			int code = prefix.charAt(i) == '\u00A7' ? "0123456789abcdef".indexOf(Character.toLowerCase(prefix.charAt(i + 1))) : -1;
			if (code >= 0) {
				int light = (code >> 3 & 1) * 85;
				int red = (code >> 2 & 1) * 170 + light + (code == 6 ? 85 : 0);
				return red << 16 | (code >> 1 & 1) * 170 + light << 8 | (code & 1) * 170 + light;
			}
		}
		return DEFAULT_COLOR;
	}

	private void prepareFramebuffers(int width, int height) {
		if (silhouette == null) {
			silhouette = new Framebuffer(width, height, false);
			outline = new Framebuffer(width, height, false);
			silhouette.setFramebufferColor(0, 0, 0, 0);
			outline.setFramebufferColor(0, 0, 0, 0);
		} else if (silhouette.framebufferWidth != width || silhouette.framebufferHeight != height) {
			silhouette.createBindFramebuffer(width, height);
			outline.createBindFramebuffer(width, height);
		}
	}

	private void bindGameFramebuffer(int framebuffer) {
		OpenGlHelper.func_153171_g/*glBindFramebuffer*/(OpenGlHelper.field_153198_e, framebuffer);
		GL11.glViewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
	}

	private void drawSilhouettes(List<Entity> entities, float partialTicks) {
		Minecraft mc = Minecraft.getMinecraft();
		GL11.glColorMask(true, true, true, true);
		silhouette.framebufferClear();
		silhouette.bindFramebuffer(true);
		RenderHelper.enableStandardItemLighting();
		mc.entityRenderer.enableLightmap(partialTicks);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
		drawing = true;
		try {
			for (Entity entity : entities) {
				GL11.glColor4f(1, 1, 1, 1);
				drawEntity(entity, partialTicks);
			}
		} finally {
			drawing = false;
			mc.entityRenderer.disableLightmap(partialTicks);
			RenderHelper.disableStandardItemLighting();
		}
	}

	private static void drawEntity(Entity entity, float partialTicks) {
		Render renderer = RenderManager.instance.getEntityRenderObject(entity);
		if (renderer == null) {
			return;
		}
		double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks - RenderManager.renderPosX;
		double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks - RenderManager.renderPosY;
		double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks - RenderManager.renderPosZ;
		float yaw = entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks;
		//Those that are invisible glow as well
		boolean invisible = entity.isInvisible();
		if (invisible) {
			entity.setInvisible(false);
		}
		try {
			renderer.doRender(entity, x, y, z, yaw, partialTicks);
		} finally {
			if (invisible) {
				entity.setInvisible(true);
			}
		}
	}

	private static void beginScreen() {
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glOrtho(0, 1, 0, 1, -1, 1);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(false);
		GL11.glDisable(GL11.GL_CULL_FACE);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
		GL11.glEnable(GL11.GL_BLEND);
	}

	private static void endScreen() {
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glDepthMask(true);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPopMatrix();
	}

	/**
	 * The silhouette moved to all sides, without the silhouette itself, in one color.
	 */
	private void drawEdges(int color) {
		outline.framebufferClear();
		outline.bindFramebuffer(true);
		float width = Math.max(MIN_WIDTH, silhouette.framebufferHeight / LINES_PER_PIXEL);
		OpenGlHelper.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ONE);
		for (int i = 0; i < DIRECTIONS; i++) {
			double angle = i * 2 * Math.PI / DIRECTIONS;
			drawTexture(silhouette, Math.cos(angle) * width / silhouette.framebufferWidth, Math.sin(angle) * width / silhouette.framebufferHeight);
		}
		OpenGlHelper.glBlendFunc(GL11.GL_ZERO, GL11.GL_ZERO, GL11.GL_ZERO, GL11.GL_ZERO);
		drawTexture(silhouette, 0, 0);

		GL11.glColorMask(true, true, true, false);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		OpenGlHelper.glBlendFunc(GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE, GL11.GL_ZERO);
		drawQuad(color, 0, 0);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glColorMask(true, true, true, true);
	}

	private static void drawTexture(Framebuffer source, double offsetX, double offsetY) {
		source.bindFramebufferTexture();
		drawQuad(0xFFFFFF, offsetX, offsetY);
	}

	private static void drawQuad(int color, double offsetX, double offsetY) {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorOpaque_I(color);
		tessellator.addVertexWithUV(offsetX, offsetY, 0, 0, 0);
		tessellator.addVertexWithUV(offsetX + 1, offsetY, 0, 1, 0);
		tessellator.addVertexWithUV(offsetX + 1, offsetY + 1, 0, 1, 1);
		tessellator.addVertexWithUV(offsetX, offsetY + 1, 0, 0, 1);
		tessellator.draw();
	}
}
