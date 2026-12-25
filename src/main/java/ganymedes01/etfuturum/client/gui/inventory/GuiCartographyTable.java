package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.inventory.ContainerCartographyTable;
import ganymedes01.etfuturum.inventory.ContainerCartographyTable.Action;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class GuiCartographyTable extends GuiContainer {

	private static final ResourceLocation TEXTURE = getTexture("");
	private static final ResourceLocation ERROR = getTexture("_error");
	private static final ResourceLocation MAP = getTexture("_map");
	private static final ResourceLocation SCALED_MAP = getTexture("_scaled_map");
	private static final ResourceLocation DUPLICATED_MAP = getTexture("_duplicated_map");
	private static final ResourceLocation LOCKED = getTexture("_locked");
	private static final int TEXT_COLOR = 0x404040;

	private final ContainerCartographyTable container;

	public GuiCartographyTable(ContainerCartographyTable container) {
		super(container);
		this.container = container;
	}

	private static ResourceLocation getTexture(String suffix) {
		return new ResourceLocation("textures/gui/cartography_table" + suffix + ".png");
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(TEXTURE);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		ItemStack map = container.getInput(0);
		Action action = Action.get(container.getInput(1));
		MapData data = map == null ? null : Items.filled_map.getMapData(map, mc.theWorld);
		if (container.isInvalid()) {
			drawSprite(ERROR, 35, 31, 28, 21);
		}
		if (action == Action.SCALE && !container.isInvalid()) {
			drawSprite(SCALED_MAP, 67, 13, 66, 66);
			drawMap(data, 85, 31, 0.226F, 1);
		} else if (action == Action.COPY) {
			drawSprite(DUPLICATED_MAP, 83, 13, 50, 66);
			drawMap(data, 86, 16, 0.34F, 1);
			GL11.glPushMatrix();
			GL11.glTranslatef(0, 0, 2);
			drawSprite(DUPLICATED_MAP, 67, 29, 50, 66);
			GL11.glPopMatrix();
			drawMap(data, 70, 32, 0.34F, 3);
		} else {
			drawSprite(MAP, 67, 13, 66, 66);
			drawMap(data, 71, 17, 0.45F, 1);
			if (action == Action.LOCK) {
				GL11.glPushMatrix();
				GL11.glTranslatef(0, 0, 2);
				drawSprite(LOCKED, 118, 60, 10, 14);
				GL11.glPopMatrix();
			}
		}
	}

	private void drawSprite(ResourceLocation texture, int x, int y, int width, int height) {
		mc.getTextureManager().bindTexture(texture);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(guiLeft + x, guiTop + y, 0, 0, width, height, width, height);
	}

	private void drawMap(MapData data, int x, int y, float scale, float z) {
		if (data == null) {
			return;
		}
		GL11.glPushMatrix();
		GL11.glTranslatef(guiLeft + x, guiTop + y, z);
		GL11.glScalef(scale, scale, 1);
		mc.entityRenderer.getMapItemRenderer().func_148250_a/*renderMap*/(data, true);
		GL11.glPopMatrix();
		GL11.glColor4f(1, 1, 1, 1);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		fontRendererObj.drawString(I18n.format("container.etfuturum.cartography_table"), 8, 4, TEXT_COLOR);
		fontRendererObj.drawString(I18n.format("container.inventory"), 8, ySize - 94, TEXT_COLOR);
	}
}
