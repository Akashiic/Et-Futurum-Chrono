package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.client.gui.modern.EntityPortrait;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.entities.EntityAbstractNautilus;
import ganymedes01.etfuturum.inventory.ContainerNautilus;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Uses the texture of the horse screen when the modern screens are off.
 */
public class GuiNautilus extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/container/horse.png");
	private static final ResourceLocation MODERN_TEXTURE = new ResourceLocation("textures/gui/container/nautilus.png");
	private static final ResourceLocation SADDLE_TEXTURE = new ResourceLocation("textures/gui/nautilus_saddle_slot.png");
	private static final ResourceLocation ARMOR_TEXTURE = new ResourceLocation("textures/gui/nautilus_armor_slot.png");
	private static final int TEXT_COLOR = 0x404040;
	private static final int SLOT_SIZE = 18;

	private final ContainerNautilus container;

	public GuiNautilus(ContainerNautilus container) {
		super(container);
		this.container = container;
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(container.nautilus.getInventory().getInventoryName(), 8, 6, TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(ModernGuis.areActive() ? MODERN_TEXTURE : TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		//The first slot of the player has no picture in it
		drawTexturedModalRect(guiLeft + 7, guiTop + 17, 7, 83, SLOT_SIZE, SLOT_SIZE);
		drawTexturedModalRect(guiLeft + 7, guiTop + 35, 7, 83, SLOT_SIZE, SLOT_SIZE);
		drawSlotPicture(EntityAbstractNautilus.SADDLE_SLOT, 18, SADDLE_TEXTURE);
		drawSlotPicture(EntityAbstractNautilus.ARMOR_SLOT, 36, ARMOR_TEXTURE);
		if (ModernGuis.areActive()) {
			EntityPortrait.draw(guiLeft + 26, guiTop + 18, guiLeft + 78, guiTop + 70, 17, 0.25F, mouseX, mouseY, height, container.nautilus);
		} else {
			GuiInventory.func_147046_a/*drawEntityOnScreen*/(guiLeft + 51, guiTop + 60, 17, guiLeft + 51 - mouseX, guiTop + 25 - mouseY, container.nautilus);
		}
	}

	private void drawSlotPicture(int slot, int y, ResourceLocation texture) {
		if (container.getSlot(slot).getHasStack()) {
			return;
		}
		mc.getTextureManager().bindTexture(texture);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + 8, guiTop + y, 0, 0, 16, 16, 16, 16);
		GL11.glDisable(GL11.GL_BLEND);
	}
}
