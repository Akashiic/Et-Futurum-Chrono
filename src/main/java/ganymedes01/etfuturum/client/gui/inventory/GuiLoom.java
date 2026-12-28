package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.WidgetTooltip;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityBannerRenderer;
import ganymedes01.etfuturum.inventory.ContainerLoom;
import ganymedes01.etfuturum.recipes.ModRecipes;
import ganymedes01.etfuturum.recipes.crafting.RecipeAddPattern;
import ganymedes01.etfuturum.tileentities.TileEntityBanner;
import ganymedes01.etfuturum.tileentities.TileEntityBanner.EnumBannerPattern;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class GuiLoom extends GuiSelectionTable {

	private static final ResourceLocation ERROR = getTexture("loom_error");
	private static final ResourceLocation[] EMPTY_SLOTS = {getTexture("loom_banner_slot"), getTexture("loom_dye_slot"), getTexture("loom_pattern_slot")};
	private static final int GRAY = 7;
	private static final int WHITE = 0;
	private static final int BUTTON_SIZE = 14;
	private static final int ICON_BACKGROUND = 0xFF474F52;

	private final ContainerLoom container;
	private final Map<EnumBannerPattern, TileEntityBanner> icons = new HashMap<>();
	private final TileEntityBanner preview = new TileEntityBanner();
	private ItemStack previewStack;

	public GuiLoom(ContainerLoom container) {
		super(container, "loom", "pattern", "ui.loom.select_pattern", 60, 13, 4, BUTTON_SIZE, BUTTON_SIZE);
		this.container = container;
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		super.drawGuiContainerBackgroundLayer(partialTicks, mouseX, mouseY);
		for (int i = 0; i < EMPTY_SLOTS.length; i++) {
			if (container.getInput(i) == null) {
				drawSprite(EMPTY_SLOTS[i], guiLeft + container.getSlot(i).xDisplayPosition, guiTop + container.getSlot(i).yDisplayPosition, 16, 16);
			}
		}
		ItemStack stack = container.getResult();
		if (container.hasMaxPatterns()) {
			drawSprite(ERROR, guiLeft + 138, guiTop + 52, 26, 26);
		} else if (stack != null) {
			if (stack != previewStack) {
				previewStack = stack;
				preview.setItemValues(stack);
			}
			drawBanner(preview, guiLeft + 141, guiTop + 8, 20, 40);
		}
	}

	/**
	 * Draws the front of the cloth.
	 */
	private void drawBanner(TileEntityBanner banner, double x, double y, double width, double height) {
		ResourceLocation texture = TileEntityBannerRenderer.getTexture(banner);
		if (texture == null) {
			return;
		}
		mc.getTextureManager().bindTexture(texture);
		Tessellator tessellator = Tessellator.instance;
		tessellator.startDrawingQuads();
		tessellator.addVertexWithUV(x, y + height, zLevel, 1 / 64D, 41 / 64D);
		tessellator.addVertexWithUV(x + width, y + height, zLevel, 21 / 64D, 41 / 64D);
		tessellator.addVertexWithUV(x + width, y, zLevel, 21 / 64D, 1 / 64D);
		tessellator.addVertexWithUV(x, y, zLevel, 1 / 64D, 1 / 64D);
		tessellator.draw();
	}

	@Override
	protected int getTitleY() {
		return 4;
	}

	@Override
	protected void drawOption(int option, int x, int y) {
		if (ModernGuis.areActive() && ConfigFunctions.enableNewTextures) {
			drawRect(x + 4, y + 2, x + 9, y + 12, ICON_BACKGROUND);
			GL11.glColor4f(1, 1, 1, 1);
			GuiSprites.drawPart(new ResourceLocation("textures/entity/banner/" + container.getPatterns().get(option).getPatternName() + ".png"), x + 4, y + 2, 5, 10, 0, 1, 21, 40, 64, 64);
			return;
		}
		TileEntityBanner banner = icons.computeIfAbsent(container.getPatterns().get(option), pattern -> {
			ItemStack stack = ModBlocks.BANNER.newItemStack(1, GRAY);
			TileEntityBanner.addPattern(stack, pattern, WHITE);
			TileEntityBanner icon = new TileEntityBanner();
			icon.setItemValues(stack);
			return icon;
		});
		GL11.glColor4f(1, 1, 1, 1);
		drawBanner(banner, x + 4.5D, y + 2, 5, 10);
	}

	@Override
	protected void drawOptionTooltip(int option, int mouseX, int mouseY) {
		String color = ModRecipes.dye_names[RecipeAddPattern.getDyeIndex(container.getInput(ContainerLoom.DYE))];
		String name = I18n.format("item.banner." + container.getPatterns().get(option).getPatternName() + "." + color);
		drawHoveringText(Collections.singletonList(name), mouseX, WidgetTooltip.getMouseY(mouseY, getOptionY(option), BUTTON_SIZE, 1, height), fontRendererObj);
	}
}
