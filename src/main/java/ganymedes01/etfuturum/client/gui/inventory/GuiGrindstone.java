package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.inventory.ContainerGrindstone;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiGrindstone extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/grindstone.png");
	private static final ResourceLocation ERROR_TEXTURE = new ResourceLocation("textures/gui/grindstone_error.png");
	private static final int TEXT_COLOR = 0x404040;

	private final ContainerGrindstone container;

	public GuiGrindstone(ContainerGrindstone container) {
		super(container);
		this.container = container;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (container.isInvalid()) {
			mc.getTextureManager().bindTexture(ERROR_TEXTURE);
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + 92, guiTop + 31, 0, 0, 28, 21, 28, 21);
		}
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(I18n.format("container.etfuturum.grindstone"), 8, 6, TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
	}
}
