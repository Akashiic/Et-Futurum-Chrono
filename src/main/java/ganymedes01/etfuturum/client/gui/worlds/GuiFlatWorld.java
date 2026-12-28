package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiCreateWorld;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.gen.FlatGeneratorInfo;
import net.minecraft.world.gen.FlatLayerInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.List;

/**
 * Shows the layers of the superflat world that is being created.
 */
public class GuiFlatWorld extends GuiScreen {

	private static final int REMOVE = 0;
	private static final int PRESETS = 1;
	private static final int DONE = 2;
	private static final int CANCEL = 3;

	private static final int HEADER_HEIGHT = 33;
	private static final int FOOTER_HEIGHT = 64;
	private static final int ROW_WIDTH = 220;
	private static final int ROW_HEIGHT = 24;
	private static final int TITLES_HEIGHT = 13;
	private static final int NAME_X = 23;

	private final GuiCreateWorld parent;
	private FlatGeneratorInfo info;
	private LayerList list;
	/** From the top. -1 when nothing is selected */
	private int selected = -1;
	private GuiButton remove;

	public GuiFlatWorld(GuiCreateWorld parent, String settings) {
		this.parent = parent;
		info = FlatGeneratorInfo.createFlatGeneratorFromString(settings);
	}

	FlatGeneratorInfo getInfo() {
		return info;
	}

	void setInfo(FlatGeneratorInfo info) {
		this.info = info;
	}

	@Override
	public void initGui() {
		double scroll = list == null ? 0 : list.getScroll();
		list = new LayerList();
		list.setScroll(scroll);
		buttonList.clear();
		remove = addButton(REMOVE, width / 2 - 154, height - 54, "createWorld.customize.flat.removeLayer");
		addButton(PRESETS, width / 2 + 4, height - 54, "createWorld.customize.presets");
		addButton(DONE, width / 2 - 154, height - 30, "gui.done");
		addButton(CANCEL, width / 2 + 4, height - 30, "gui.cancel");
		select(selected);
	}

	@SuppressWarnings("unchecked")
	private GuiButton addButton(int id, int x, int y, String text) {
		GuiButton button = new GuiButton(id, x, y, 150, 20, I18n.format(text));
		buttonList.add(button);
		return button;
	}

	private void select(int layer) {
		selected = Math.min(layer, info.getFlatLayers().size() - 1);
		remove.enabled = selected >= 0;
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		switch (button.id) {
			case REMOVE:
				if (selected >= 0) {
					info.getFlatLayers().remove(info.getFlatLayers().size() - 1 - selected);
					info.func_82645_d/*updateLayers*/();
					list.fill();
					select(selected);
				}
				break;
			case PRESETS:
				mc.displayGuiScreen(new GuiFlatWorldPresets(this));
				break;
			case DONE:
				parent.field_146334_a/*generatorOptions*/ = info.toString();
				mc.displayGuiScreen(parent);
				break;
			default:
				mc.displayGuiScreen(parent);
				break;
		}
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		if (button == 0) {
			list.press(mouseX, mouseY);
		}
		super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0) {
			list.release(mouseX, mouseY);
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		list.scrollWheel(Mouse.getEventDWheel());
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		list.draw(this, mouseX, mouseY);
		drawCenteredString(fontRendererObj, I18n.format("createWorld.customize.flat.title"), width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	private class LayerList extends MenuList<MenuList.Row> {

		private LayerList() {
			super(GuiFlatWorld.this.mc, GuiFlatWorld.this.width, HEADER_HEIGHT, GuiFlatWorld.this.height - FOOTER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
			fill();
		}

		private void fill() {
			rows.clear();
			rows.add(new TitlesRow());
			List<FlatLayerInfo> layers = info.getFlatLayers();
			for (int i = layers.size() - 1; i >= 0; i--) {
				rows.add(new LayerRow(layers.get(i), layers.size() - 1 - i, layers.size()));
			}
			setScroll(getScroll());
		}

		@Override
		protected MenuList.Row getSelected() {
			return selected < 0 ? null : rows.get(selected + 1);
		}

		@Override
		protected boolean isFocused() {
			return true;
		}
	}

	private class TitlesRow extends MenuList.Row {

		private TitlesRow() {
			super(TITLES_HEIGHT);
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			String layers = EnumChatFormatting.UNDERLINE + I18n.format("createWorld.customize.flat.tile");
			String heights = EnumChatFormatting.UNDERLINE + I18n.format("createWorld.customize.flat.height");
			fontRendererObj.drawStringWithShadow(layers, x, y, 0xFFFFFF);
			fontRendererObj.drawStringWithShadow(heights, x + width - fontRendererObj.getStringWidth(heights), y, 0xFFFFFF);
		}
	}

	private class LayerRow extends MenuList.Row {

		private final int layer;
		private final ItemStack icon;
		private final String name;
		private final String count;

		private LayerRow(FlatLayerInfo info, int layer, int layers) {
			super(ROW_HEIGHT);
			this.layer = layer;
			icon = FlatWorld.getIcon(info);
			name = icon == null ? info.func_151536_b/*getBlock*/().getLocalizedName() : icon.getDisplayName();
			String key = layer == 0 ? ".top" : layer == layers - 1 ? ".bottom" : "";
			count = I18n.format("createWorld.customize.flat.layer" + key, info.getLayerCount());
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			ItemSlots.draw(mc, icon, x + 1, y + 1);
			int textY = y + height / 2 - 4;
			fontRendererObj.drawStringWithShadow(name, x + NAME_X, textY, 0xFFFFFF);
			fontRendererObj.drawStringWithShadow(count, x + width - fontRendererObj.getStringWidth(count), textY, 0xFFFFFF);
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			select(layer);
		}
	}
}
