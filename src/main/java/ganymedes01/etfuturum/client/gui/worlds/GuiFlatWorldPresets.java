package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.world.gen.FlatGeneratorInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Chooses the layers of a superflat world from the ones that come with the game, or from the text that someone else shared.
 */
class GuiFlatWorldPresets extends GuiScreen {

	private static final int LIST_TOP = 80;
	private static final int LIST_MARGIN = 37;
	private static final int ROW_WIDTH = 220;
	private static final int ROW_HEIGHT = 24;
	private static final int NAME_X = 23;
	private static final int MAX_LENGTH = 1230;
	private static final int LABEL_COLOR = 0xA0A0A0;

	private final GuiFlatWorld parent;
	private FlatGeneratorInfo info;
	private ModernTextField text;
	private PresetList list;
	private FlatWorld.Preset selected;
	private boolean isTextFocused;
	private GuiButton use;

	GuiFlatWorldPresets(GuiFlatWorld parent) {
		this.parent = parent;
		info = parent.getInfo();
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		String written = text == null ? FlatWorld.write(info) : text.getText();
		text = new ModernTextField(fontRendererObj, 50, 40, width - 100, 20);
		text.setMaxStringLength(MAX_LENGTH);
		text.setText(written);
		text.setCursorPositionZero();
		double scroll = list == null ? 0 : list.getScroll();
		list = new PresetList();
		list.setScroll(scroll);
		buttonList.clear();
		buttonList.add(use = new GuiButton(0, width / 2 - 155, height - 28, 150, 20, I18n.format("createWorld.customize.presets.select")));
		buttonList.add(new GuiButton(1, width / 2 + 5, height - 28, 150, 20, I18n.format("gui.cancel")));
		updateButton();
	}

	private void updateButton() {
		use.enabled = selected != null || text.getText().length() > 1;
	}

	private void select(FlatWorld.Preset preset) {
		selected = preset;
		isTextFocused = false;
		info = preset.info;
		text.setText(FlatWorld.write(info));
		text.setCursorPositionZero();
		updateButton();
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == use) {
			//The biome could be another one with the same name
			boolean isSame = text.getText().equals(FlatWorld.write(info));
			parent.setInfo(isSame ? FlatWorld.copy(info) : FlatWorld.read(text.getText(), info));
		}
		mc.displayGuiScreen(parent);
	}

	@Override
	public void updateScreen() {
		text.updateCursorCounter();
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		} else if (text.textboxKeyTyped(character, key)) {
			updateButton();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		text.mouseClicked(mouseX, mouseY, button);
		isTextFocused = text.isFocused();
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
		drawCenteredString(fontRendererObj, I18n.format("createWorld.customize.presets.title"), width / 2, 8, 0xFFFFFF);
		fontRendererObj.drawStringWithShadow(I18n.format("createWorld.customize.presets.share"), 51, 30, LABEL_COLOR);
		fontRendererObj.drawStringWithShadow(I18n.format("createWorld.customize.presets.list"), 51, 68, LABEL_COLOR);
		text.drawTextBox();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	private class PresetList extends MenuList<PresetRow> {

		private PresetList() {
			super(GuiFlatWorldPresets.this.mc, GuiFlatWorldPresets.this.width, LIST_TOP, GuiFlatWorldPresets.this.height - LIST_MARGIN, ROW_WIDTH, ROW_HEIGHT, true);
			for (FlatWorld.Preset preset : FlatWorld.getPresets()) {
				rows.add(new PresetRow(preset));
			}
		}

		@Override
		protected PresetRow getSelected() {
			for (PresetRow row : rows) {
				if (selected != null && row.preset.name.equals(selected.name)) {
					return row;
				}
			}
			return null;
		}

		@Override
		protected boolean isFocused() {
			return !isTextFocused;
		}
	}

	private class PresetRow extends MenuList.Row {

		private final FlatWorld.Preset preset;

		private PresetRow(FlatWorld.Preset preset) {
			super(ROW_HEIGHT);
			this.preset = preset;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			ItemSlots.draw(mc, preset.icon, x + 1, y + 1);
			fontRendererObj.drawStringWithShadow(I18n.format(preset.name), x + NAME_X, y + 6, 0xFFFFFF);
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			select(preset);
		}
	}
}
