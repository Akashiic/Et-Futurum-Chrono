package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.inventory.ContainerStonecutter;
import net.minecraft.client.renderer.RenderHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

public class GuiStonecutter extends GuiSelectionTable {

	private final ContainerStonecutter container;

	public GuiStonecutter(ContainerStonecutter container) {
		super(container, "stonecutter", "recipe", "ui.stonecutter.select_recipe", 52, 15, 3, 16, 18);
		this.container = container;
	}

	@Override
	protected void drawOption(int option, int x, int y) {
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), container.getOptions().get(option), x, y + 1);
		RenderHelper.disableStandardItemLighting();
		GL11.glColor4f(1, 1, 1, 1);
	}

	@Override
	protected void drawOptionTooltip(int option, int mouseX, int mouseY) {
		renderToolTip(container.getOptions().get(option), mouseX, mouseY);
	}
}
