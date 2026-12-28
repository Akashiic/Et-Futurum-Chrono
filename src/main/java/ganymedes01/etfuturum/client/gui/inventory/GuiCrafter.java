package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.inventory.ContainerCrafter;
import ganymedes01.etfuturum.tileentities.TileEntityCrafter;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collections;

public class GuiCrafter extends GuiContainer {

	private static final ResourceLocation TEXTURE = new ResourceLocation("textures/gui/crafter.png");
	private static final ResourceLocation DISABLED_SLOT_TEXTURE = new ResourceLocation("textures/gui/crafter_disabled_slot.png");
	private static final ResourceLocation POWERED_TEXTURE = new ResourceLocation("textures/gui/crafter_powered_redstone.png");
	private static final ResourceLocation UNPOWERED_TEXTURE = new ResourceLocation("textures/gui/crafter_unpowered_redstone.png");
	private static final ResourceLocation CLICK_SOUND = new ResourceLocation("gui.button.press");
	private static final int TEXT_COLOR = 0x404040;
	private static final int CLICK_MODE = 0;
	private static final int HOTBAR_MODE = 2;

	private final ContainerCrafter container;

	public GuiCrafter(ContainerCrafter container) {
		super(container);
		this.container = container;
	}

	private static boolean isCrafterSlot(Slot slot) {
		return slot != null && slot.slotNumber < TileEntityCrafter.SLOTS;
	}

	@Override
	protected void handleMouseClick(Slot slot, int slotId, int button, int mode) {
		if (isCrafterSlot(slot) && !slot.getHasStack()) {
			boolean disabled = container.isSlotDisabled(slot.slotNumber);
			if (mode == CLICK_MODE && (disabled || mc.thePlayer.inventory.getItemStack() == null)) {
				setSlotDisabled(slot.slotNumber, !disabled);
			} else if (mode == HOTBAR_MODE && disabled && mc.thePlayer.inventory.getStackInSlot(button) != null) {
				setSlotDisabled(slot.slotNumber, false);
			}
		}
		super.handleMouseClick(slot, slotId, button, mode);
	}

	private void setSlotDisabled(int slot, boolean disabled) {
		container.setSlotDisabled(slot, disabled);
		mc.playerController.sendEnchantPacket(container.windowId, ContainerCrafter.getButton(slot, disabled));
		mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a/*createPositionedSoundRecord*/(CLICK_SOUND, disabled ? 0.75F : 1));
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		mc.getTextureManager().bindTexture(DISABLED_SLOT_TEXTURE);
		for (int i = 0; i < TileEntityCrafter.SLOTS; i++) {
			if (container.isSlotDisabled(i)) {
				Slot slot = container.getSlot(i);
				Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + slot.xDisplayPosition - 1, guiTop + slot.yDisplayPosition - 1, 0, 0, 18, 18, 18, 18);
			}
		}
		mc.getTextureManager().bindTexture(container.isTriggered() ? POWERED_TEXTURE : UNPOWERED_TEXTURE);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + 97, guiTop + 35, 0, 0, 16, 16, 16, 16);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String title = I18n.format("container.etfuturum.crafter");
		fontRendererObj.drawString(title, (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
		if (mc.thePlayer.inventory.getItemStack() == null) {
			for (int i = 0; i < TileEntityCrafter.SLOTS; i++) {
				Slot slot = container.getSlot(i);
				if (!slot.getHasStack() && !container.isSlotDisabled(i) && func_146978_c/*isPointInRegion*/(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, mouseX, mouseY)) {
					func_146283_a/*drawHoveringText*/(Collections.singletonList(I18n.format("gui.etfuturum.togglable_slot")), mouseX - guiLeft,
							WidgetTooltip.getMouseY(mouseY, guiTop + slot.yDisplayPosition - 1, 18, 1, height) - guiTop);
					GL11.glDisable(GL11.GL_LIGHTING);
				}
			}
		}
	}
}
