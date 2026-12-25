package ganymedes01.etfuturum.client.renderer.item;

import ganymedes01.etfuturum.items.BundleContents;
import ganymedes01.etfuturum.items.ItemBundle;
import ganymedes01.etfuturum.storage.ItemCooldowns;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

/**
 * What is drawn over items in slots, like the durability.
 */
public final class ItemOverlays {

	private static final int SIZE = 16;
	private static final int BAR_WIDTH = 13;
	private static final int BAR_COLOR = 0x7087FF;
	private static final int FULL_BAR_COLOR = 0xFF5555;

	private ItemOverlays() {
	}

	public static void render(ItemStack stack, int x, int y) {
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (stack == null || player == null) {
			return;
		}
		if (ItemBundle.isBundle(stack) && stack.hasTagCompound()) {
			BundleContents contents = new BundleContents(stack);
			if (!contents.isEmpty()) {
				boolean full = contents.isFull();
				int width = Math.min(1 + (int) (contents.getWeight() * (BAR_WIDTH - 1)), BAR_WIDTH);
				begin();
				fill(x + 2, y + 13, BAR_WIDTH, 2, 0, 255);
				fill(x + 2, y + 13, full ? BAR_WIDTH : width, 1, full ? FULL_BAR_COLOR : BAR_COLOR, 255);
				end();
			}
		}
		float cooldown = ItemCooldowns.getRemaining(player, stack.getItem(), Minecraft.getMinecraft().timer.renderPartialTicks);
		if (cooldown > 0) {
			begin();
			fill(x, y + MathHelper.floor_float(SIZE * (1 - cooldown)), SIZE, MathHelper.ceiling_float_int(SIZE * cooldown), 0xFFFFFF, 127);
			end();
		}
	}

	private static void begin() {
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
	}

	private static void end() {
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glColor4f(1, 1, 1, 1);
	}

	private static void fill(int x, int y, int width, int height, int color, int alpha) {
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.setColorRGBA_I(color, alpha);
		tessellator.addVertex(x, y, 0);
		tessellator.addVertex(x, y + height, 0);
		tessellator.addVertex(x + width, y + height, 0);
		tessellator.addVertex(x + width, y, 0);
		tessellator.draw();
	}
}
