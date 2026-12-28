package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.client.hand.Gloves;
import ganymedes01.etfuturum.client.hand.HandMirror;
import ganymedes01.etfuturum.client.hand.MapBackground;
import ganymedes01.etfuturum.mixins.early.offhand.client.ItemRendererAccessor;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.MinecraftForgeClient;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Draws a map that is held with only one hand, with the numbers of newer versions.
 */
@SideOnly(Side.CLIENT)
final class OffhandMapRenderer {

	private static final ResourceLocation BACKGROUND = new ResourceLocation("textures/map/map_background.png");
	private static final float PI = (float) Math.PI;
	private static final int MAP_SIZE = 128;
	private static final int BORDER = 7;

	private OffhandMapRenderer() {
	}

	static void render(ItemRenderer renderer, float partialTicks, boolean offhand, boolean leftHand) {
		Minecraft mc = Minecraft.getMinecraft();
		EntityClientPlayerMP player = mc.thePlayer;
		ItemRendererAccessor accessor = (ItemRendererAccessor) renderer;
		float height = interpolate(accessor.etfuturum$getPrevEquippedProgress(), accessor.etfuturum$getEquippedProgress(), partialTicks);
		float swing = Offhand.getState(player).isSwinging() == offhand ? player.getSwingProgress(partialTicks) : 0;
		float side = leftHand ? -1 : 1;
		prepare(mc, player, partialTicks);
		GL11.glTranslatef(side * 0.125F, -0.125F, 0);
		if (!player.isInvisible()) {
			GL11.glPushMatrix();
			if (leftHand) {
				HandMirror.mirror();
			}
			GL11.glRotatef(10, 0, 0, 1);
			renderArm(mc, player, height, swing);
			GL11.glPopMatrix();
			HandMirror.setMirrored(false);
		}
		renderMap(mc, player, accessor.etfuturum$getItemToRender(), side, height, swing);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
	}

	private static float interpolate(float from, float to, float partialTicks) {
		return from + (to - from) * partialTicks;
	}

	/**
	 * The light and the movement of the arms, like in ItemRenderer.
	 */
	private static void prepare(Minecraft mc, EntityClientPlayerMP player, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glRotatef(interpolate(player.prevRotationPitch, player.rotationPitch, partialTicks), 1, 0, 0);
		GL11.glRotatef(interpolate(player.prevRotationYaw, player.rotationYaw, partialTicks), 0, 1, 0);
		RenderHelper.enableStandardItemLighting();
		GL11.glPopMatrix();
		GL11.glRotatef((player.rotationPitch - interpolate(player.prevRenderArmPitch, player.renderArmPitch, partialTicks)) * 0.1F, 1, 0, 0);
		GL11.glRotatef((player.rotationYaw - interpolate(player.prevRenderArmYaw, player.renderArmYaw, partialTicks)) * 0.1F, 0, 1, 0);
		int light = mc.theWorld.getLightBrightnessForSkyBlocks(MathHelper.floor_double(player.posX), MathHelper.floor_double(player.posY), MathHelper.floor_double(player.posZ), 0);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
	}

	/**
	 * Like ItemRenderer does for an empty hand.
	 */
	private static void renderArm(Minecraft mc, EntityClientPlayerMP player, float height, float swing) {
		float root = MathHelper.sqrt_float(swing);
		GL11.glTranslatef(-0.3F * MathHelper.sin(root * PI), 0.4F * MathHelper.sin(root * PI * 2), -0.4F * MathHelper.sin(swing * PI));
		GL11.glTranslatef(0.64F, -0.6F - (1 - height) * 0.6F, -0.72F);
		GL11.glRotatef(45, 0, 1, 0);
		GL11.glRotatef(MathHelper.sin(root * PI) * 70, 0, 1, 0);
		GL11.glRotatef(MathHelper.sin(swing * swing * PI) * -20, 0, 0, 1);
		mc.getTextureManager().bindTexture(player.getLocationSkin());
		GL11.glTranslatef(-1, 3.6F, 3.5F);
		GL11.glRotatef(120, 0, 0, 1);
		GL11.glRotatef(200, 1, 0, 0);
		GL11.glRotatef(-135, 0, 1, 0);
		GL11.glTranslatef(5.6F, 0, 0);
		RenderPlayer renderPlayer = (RenderPlayer) RenderManager.instance.getEntityRenderObject(player);
		renderPlayer.renderFirstPersonArm(player);
		Gloves.draw(renderPlayer, player);
	}

	private static void renderMap(Minecraft mc, EntityClientPlayerMP player, ItemStack stack, float side, float height, float swing) {
		float root = MathHelper.sqrt_float(swing);
		float sine = MathHelper.sin(root * PI);
		GL11.glPushMatrix();
		GL11.glTranslatef(side * 0.51F, -0.08F - (1 - height) * 1.2F, -0.75F);
		GL11.glTranslatef(side * -0.5F * sine, 0.4F * MathHelper.sin(root * PI * 2) - 0.3F * sine, -0.3F * MathHelper.sin(swing * PI));
		GL11.glRotatef(sine * -45, 1, 0, 0);
		GL11.glRotatef(side * sine * -30, 0, 1, 0);
		GL11.glRotatef(180, 0, 1, 0);
		GL11.glRotatef(180, 0, 0, 1);
		GL11.glScalef(0.38F, 0.38F, 0.38F);
		GL11.glTranslatef(-0.5F, -0.5F, 0);
		GL11.glScalef(1F / MAP_SIZE, 1F / MAP_SIZE, 1F / MAP_SIZE);
		GL11.glDisable(GL11.GL_LIGHTING); // Maps are as bright from each side
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(MapBackground.get(stack, BACKGROUND));
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(-BORDER, MAP_SIZE + BORDER, 0, 0, 1);
		tessellator.addVertexWithUV(MAP_SIZE + BORDER, MAP_SIZE + BORDER, 0, 1, 1);
		tessellator.addVertexWithUV(MAP_SIZE + BORDER, -BORDER, 0, 1, 0);
		tessellator.addVertexWithUV(-BORDER, -BORDER, 0, 0, 0);
		tessellator.draw();
		MapData data = ((ItemMap) stack.getItem()).getMapData(stack, mc.theWorld);
		IItemRenderer custom = MinecraftForgeClient.getItemRenderer(stack, ItemRenderType.FIRST_PERSON_MAP);
		if (custom != null) {
			custom.renderItem(ItemRenderType.FIRST_PERSON_MAP, stack, player, mc.getTextureManager(), data);
		} else if (data != null) {
			mc.entityRenderer.getMapItemRenderer().func_148250_a/*renderMap*/(data, false);
		}
		GL11.glPopMatrix();
	}
}
