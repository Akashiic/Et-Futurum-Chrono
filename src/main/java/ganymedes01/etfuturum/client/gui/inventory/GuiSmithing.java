package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.client.gui.modern.EntityPortrait;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.entities.EntityArmourStand;
import ganymedes01.etfuturum.inventory.ContainerSmithing;
import ganymedes01.etfuturum.items.ItemSmithingTemplate;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.List;

public class GuiSmithing extends GuiContainer {

	private static final ResourceLocation TEXTURE = getTexture("smithing");
	private static final ResourceLocation ERROR = getTexture("smithing_error");
	private static final ResourceLocation[] TEMPLATE_ICONS = getSlotTextures("armor_trim", "netherite_upgrade");
	private static final ResourceLocation[] ARMOR_ICONS = getSlotTextures("helmet", "chestplate", "leggings", "boots");
	private static final ResourceLocation[] DIAMOND_ICONS = getSlotTextures("helmet", "sword", "chestplate", "pickaxe", "leggings", "axe", "boots", "hoe", "shovel");
	private static final ResourceLocation[] TRIM_ICONS = getSlotTextures("ingot", "redstone_dust", "lapis_lazuli", "quartz", "diamond", "emerald", "amethyst_shard");
	private static final ResourceLocation[] INGOT_ICONS = getSlotTextures("ingot");
	private static final int TEXT_COLOR = 0x404040;
	private static final int ICON_TICKS = 30;
	private static final int[] INPUTS = {ContainerSmithing.TEMPLATE, ContainerSmithing.BASE, ContainerSmithing.ADDITION};
	private static final int ERROR_WIDTH = 115;
	private static final int SLOT_TOOLTIP_WIDTH = 170;

	private final ContainerSmithing container;
	private EntityArmourStand preview;
	private ItemStack previewStack;
	private int ticks;

	public GuiSmithing(ContainerSmithing container) {
		super(container);
		this.container = container;
	}

	private static ResourceLocation getTexture(String name) {
		return new ResourceLocation("textures/gui/" + name + ".png");
	}

	private static ResourceLocation[] getSlotTextures(String... names) {
		ResourceLocation[] textures = new ResourceLocation[names.length];
		for (int i = 0; i < names.length; i++) {
			textures[i] = getTexture("smithing_" + names[i] + "_slot");
		}
		return textures;
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		ticks++;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		ItemStack template = container.getInput(ContainerSmithing.TEMPLATE);
		drawEmptySlot(ContainerSmithing.TEMPLATE, TEMPLATE_ICONS);
		if (template != null) {
			boolean netherite = ItemSmithingTemplate.isNetheriteUpgrade(template);
			drawEmptySlot(ContainerSmithing.BASE, netherite ? DIAMOND_ICONS : ARMOR_ICONS);
			drawEmptySlot(ContainerSmithing.ADDITION, netherite ? INGOT_ICONS : TRIM_ICONS);
		}
		if (container.isInvalid()) {
			drawSprite(ERROR, 65, 46, 28, 21);
		}
		if (ConfigBlocksItems.enableArmourStand) {
			drawPreview(guiLeft + 141, guiTop + 75, 25);
		}
	}

	private void drawEmptySlot(int index, ResourceLocation[] icons) {
		Slot slot = container.getSlot(index);
		if (!slot.getHasStack()) {
			drawSprite(icons[ticks / ICON_TICKS % icons.length], slot.xDisplayPosition, slot.yDisplayPosition, 16, 16);
		}
	}

	private void drawSprite(ResourceLocation texture, int x, int y, int width, int height) {
		mc.getTextureManager().bindTexture(texture);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + x, guiTop + y, 0, 0, width, height, width, height);
	}

	private void updatePreview() {
		if (preview == null) {
			preview = new EntityArmourStand(mc.theWorld);
			preview.setShowArms(true);
			preview.setNoBasePlate(true);
			preview.renderYawOffset = preview.prevRenderYawOffset = 210;
			preview.rotationYaw = preview.prevRotationYaw = 210;
			preview.rotationYawHead = preview.prevRotationYawHead = 210;
		}
		ItemStack stack = container.getResult();
		if (stack != previewStack) {
			previewStack = stack;
			for (int slot = 0; slot < 5; slot++) {
				preview.setCurrentItemOrArmor(slot, null);
			}
			if (stack != null) {
				preview.setCurrentItemOrArmor(stack.getItem() instanceof ItemArmor ? 4 - ((ItemArmor) stack.getItem()).armorType : 0, stack.copy());
			}
		}
	}

	private void drawPreview(int x, int y, int scale) {
		updatePreview();
		GL11.glEnable(GL11.GL_COLOR_MATERIAL);
		GL11.glPushMatrix();
		GL11.glTranslatef(x, y, 50);
		GL11.glScalef(scale, scale, -scale);
		GL11.glRotatef(180, 0, 0, 1);
		GL11.glRotatef(135, 0, 1, 0);
		RenderHelper.enableStandardItemLighting();
		if (ModernGuis.areActive()) {
			EntityPortrait.moveLights();
		}
		GL11.glRotatef(-135, 0, 1, 0);
		GL11.glRotatef(-25, 1, 0, 0);
		float viewY = RenderManager.instance.playerViewY;
		RenderManager.instance.playerViewY = 180;
		RenderManager.instance.renderEntityWithPosYaw(preview, 0, 0, 0, 0, 1);
		RenderManager.instance.playerViewY = viewY;
		GL11.glPopMatrix();
		RenderHelper.disableStandardItemLighting();
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(I18n.format("gui.smithing.upgrade"), 44, 15, TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (mc.thePlayer.inventory.getItemStack() == null) {
			String text = getTooltip(mouseX, mouseY);
			if (text != null) {
				Slot slot = getEmptySlotAt(mouseX, mouseY);
				List<String> lines = fontRendererObj.listFormattedStringToWidth(I18n.format(text), slot == null ? ERROR_WIDTH : SLOT_TOOLTIP_WIDTH);
				int y = slot == null ? mouseY : WidgetTooltip.getMouseY(mouseY, guiTop + slot.yDisplayPosition - 1, 18, lines.size(), height);
				WidgetTooltip.setPlain(true);
				drawHoveringText(lines, mouseX, y, fontRendererObj);
				WidgetTooltip.setPlain(false);
			}
		}
	}

	private String getTooltip(int mouseX, int mouseY) {
		if (container.isInvalid() && func_146978_c/*isPointInRegion*/(65, 46, 28, 21, mouseX, mouseY)) {
			return "container.etfuturum.smithing.error";
		}
		ItemStack template = container.getInput(ContainerSmithing.TEMPLATE);
		if (isOverEmptySlot(ContainerSmithing.TEMPLATE, mouseX, mouseY)) {
			return "container.etfuturum.smithing.missing_template";
		}
		if (template != null && isOverEmptySlot(ContainerSmithing.BASE, mouseX, mouseY)) {
			return ItemSmithingTemplate.getTextKey(template) + "base_slot";
		}
		if (template != null && isOverEmptySlot(ContainerSmithing.ADDITION, mouseX, mouseY)) {
			return ItemSmithingTemplate.getTextKey(template) + "additions_slot";
		}
		return null;
	}

	private Slot getEmptySlotAt(int mouseX, int mouseY) {
		for (int index : INPUTS) {
			if (isOverEmptySlot(index, mouseX, mouseY)) {
				return container.getSlot(index);
			}
		}
		return null;
	}

	private boolean isOverEmptySlot(int index, int mouseX, int mouseY) {
		Slot slot = container.getSlot(index);
		return !slot.getHasStack() && func_146978_c/*isPointInRegion*/(slot.xDisplayPosition, slot.yDisplayPosition, 16, 16, mouseX, mouseY);
	}
}
