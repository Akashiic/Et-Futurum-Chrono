package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Shows what is in the off hand to the left of the hotbar.
 */
@SideOnly(Side.CLIENT)
public final class OffhandHud {

	public static final OffhandHud INSTANCE = new OffhandHud();

	private static final ResourceLocation SLOT = new ResourceLocation("textures/gui/sprites/hud/hotbar_offhand_left.png");
	private static final int WIDTH = 29;
	private static final int HEIGHT = 24;
	private static final int HOTBAR_HALF_WIDTH = 91;

	private final RenderItem renderItem = new RenderItem();

	private OffhandHud() {
	}

	@SubscribeEvent
	public void onOverlay(RenderGameOverlayEvent.Post event) {
		Minecraft mc = Minecraft.getMinecraft();
		ItemStack stack = event.type == ElementType.HOTBAR && mc.renderViewEntity instanceof EntityPlayer player ? Offhand.get(player) : null;
		if (stack == null) {
			return;
		}
		int left = event.resolution.getScaledWidth() / 2 - HOTBAR_HALF_WIDTH - WIDTH;
		int bottom = event.resolution.getScaledHeight();
		GL11.glEnable(GL11.GL_BLEND);
		OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(SLOT);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(left, bottom - HEIGHT + 1, 0, 0, WIDTH, HEIGHT, WIDTH, HEIGHT);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.enableGUIStandardItemLighting();
		drawItem(mc, stack, left + 3, bottom - 19, event.partialTicks);
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		GL11.glColor4f(1, 1, 1, 1);
	}

	/**
	 * Like GuiIngame does for the hotbar.
	 */
	private void drawItem(Minecraft mc, ItemStack stack, int x, int y, float partialTicks) {
		float animation = stack.animationsToGo - partialTicks;
		if (animation > 0) {
			float scale = 1 + animation / 5;
			GL11.glPushMatrix();
			GL11.glTranslatef(x + 8, y + 12, 0);
			GL11.glScalef(1 / scale, (scale + 1) / 2, 1);
			GL11.glTranslatef(-(x + 8), -(y + 12), 0);
		}
		renderItem.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
		if (animation > 0) {
			GL11.glPopMatrix();
		}
		renderItem.renderItemOverlayIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
	}
}
