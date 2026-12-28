package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.gamerule.GameRuleInfo;
import ganymedes01.etfuturum.mixins.early.moderngui.client.GuiScreenButtonsAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Chooses the game rules of a world.
 */
public class GuiGameRules extends GuiScreen {

	private static final int HEADER_HEIGHT = 36;
	private static final int FOOTER_HEIGHT = 33;
	private static final int ROW_WIDTH = 220;
	private static final int ROW_HEIGHT = 24;
	private static final int LABEL_WIDTH = 170;
	private static final int TOOLTIP_WIDTH = 150;
	private static final int INPUT_WIDTH = 44;
	private static final int TEXT_COLOR = 0xE0E0E0;
	private static final int INVALID_COLOR = 0xFF0000;

	private final GuiScreen parent;
	private final Consumer<Map<String, String>> applier;
	private final Map<String, String> defaults = GameRuleInfo.getDefaults();
	/** What was written or pressed here, which is only kept with the button that says so */
	private final Map<String, String> values;
	private ModernTextField search;
	private RuleList list;
	private GuiButton done;

	/**
	 * @param current The ones that are missing have their default value.
	 * @param applier Gets all the rules when the player is done
	 */
	public GuiGameRules(GuiScreen parent, Map<String, String> current, Consumer<Map<String, String>> applier) {
		this.parent = parent;
		this.applier = applier;
		values = new HashMap<>(defaults);
		for (String rule : defaults.keySet()) {
			if (current.containsKey(rule)) {
				values.put(rule, current.get(rule));
			}
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		String text = search == null ? "" : search.getText();
		search = new ModernTextField(fontRendererObj, width / 2 - 100, 17, 200, 15).setSearchHint("gui.game_rule.search");
		search.setText(text);
		search.setFocused(true);
		list = new RuleList();
		buttonList.clear();
		buttonList.add(done = new GuiButton(0, width / 2 - 154, height - 26, 150, 20, I18n.format("gui.done")));
		buttonList.add(new GuiButton(1, width / 2 + 4, height - 26, 150, 20, I18n.format("gui.cancel")));
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button == done) {
			applier.accept(values);
		}
		mc.displayGuiScreen(parent);
	}

	private boolean isValid(String rule) {
		if (GameRuleInfo.isBoolean(defaults.get(rule))) {
			return true;
		}
		try {
			return Integer.parseInt(values.get(rule)) >= 0;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	@Override
	public void updateScreen() {
		search.updateCursorCounter();
		list.updateFields();
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
			return;
		}
		if (list.type(character, key)) {
			done.enabled = values.keySet().stream().allMatch(this::isValid);
		} else if (search.textboxKeyTyped(character, key)) {
			list.fill();
			list.setScroll(0);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		search.mouseClicked(mouseX, mouseY, button);
		list.unfocus();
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
		list.hovered = null;
		list.draw(this, mouseX, mouseY);
		drawCenteredString(fontRendererObj, I18n.format("editGamerule.title"), width / 2, 4, 0xFFFFFF);
		search.drawTextBox();
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (list.hovered != null) {
			((GuiScreenButtonsAccessor) this).etfuturum$drawText(list.hovered.getTooltip(), mouseX, mouseY);
		}
	}

	private static String getName(String rule) {
		String key = "gamerule." + rule;
		return StatCollector.canTranslate(key) ? I18n.format(key) : rule;
	}

	private static String getDescription(String rule) {
		String key = "gamerule." + rule + ".description";
		return StatCollector.canTranslate(key) ? I18n.format(key).replace("\\n", "\n") : "";
	}

	private static String getCategoryName(String category) {
		return I18n.format("gamerule.category." + category);
	}

	private class RuleList extends MenuList<MenuList.Row> {

		private RuleRow hovered;

		private RuleList() {
			super(GuiGameRules.this.mc, GuiGameRules.this.width, HEADER_HEIGHT, GuiGameRules.this.height - FOOTER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
			fill();
		}

		private void fill() {
			rows.clear();
			Map<String, List<String>> categories = new TreeMap<>();
			String filter = search.getText().toLowerCase(Locale.ROOT);
			for (String rule : defaults.keySet()) {
				String category = GameRuleInfo.getCategory(rule);
				String text = rule + '\n' + getName(rule) + '\n' + getCategoryName(category) + '\n' + getDescription(rule);
				if (text.toLowerCase(Locale.ROOT).contains(filter)) {
					categories.computeIfAbsent(category, key -> new ArrayList<>()).add(rule);
				}
			}
			categories.forEach((category, rules) -> {
				rows.add(new CategoryRow(getCategoryName(category)));
				for (String rule : rules) {
					rows.add(new RuleRow(rule));
				}
			});
		}

		private void updateFields() {
			for (MenuList.Row row : rows) {
				if (row instanceof RuleRow && ((RuleRow) row).input != null) {
					((RuleRow) row).input.updateCursorCounter();
				}
			}
		}

		private void unfocus() {
			for (MenuList.Row row : rows) {
				if (row instanceof RuleRow && ((RuleRow) row).input != null) {
					((RuleRow) row).input.setFocused(false);
				}
			}
		}

		/**
		 * @return Whether it was written in one of the numbers
		 */
		private boolean type(char character, int key) {
			for (MenuList.Row row : rows) {
				if (row instanceof RuleRow && ((RuleRow) row).type(character, key)) {
					return true;
				}
			}
			return false;
		}
	}

	private class CategoryRow extends MenuList.Row {

		private final String name;

		private CategoryRow(String name) {
			super(ROW_HEIGHT);
			this.name = EnumChatFormatting.YELLOW + "" + EnumChatFormatting.BOLD + EnumChatFormatting.UNDERLINE + name;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			fontRendererObj.drawStringWithShadow(name, x + (width - fontRendererObj.getStringWidth(name)) / 2, y + (height - fontRendererObj.FONT_HEIGHT) / 2 + 1, 0xFFFFFF);
		}
	}

	private class RuleRow extends MenuList.Row {

		private final String rule;
		private final List<String> label;
		/** Null when the rule is a number */
		private GuiButton button;
		private ModernTextField input;

		@SuppressWarnings("unchecked")
		private RuleRow(String rule) {
			super(ROW_HEIGHT);
			this.rule = rule;
			label = fontRendererObj.listFormattedStringToWidth(getName(rule), LABEL_WIDTH);
			if (GameRuleInfo.isBoolean(defaults.get(rule))) {
				button = new GuiButton(0, 0, 0, INPUT_WIDTH, 20, "");
				updateButton();
			} else {
				input = new ModernTextField(fontRendererObj, 0, 0, INPUT_WIDTH, 20);
				input.setText(values.get(rule));
				updateColor();
			}
		}

		private void updateButton() {
			button.displayString = I18n.format("true".equals(values.get(rule)) ? "options.on" : "options.off");
		}

		private void updateColor() {
			input.setTextColor(isValid(rule) ? TEXT_COLOR : INVALID_COLOR);
		}

		private boolean type(char character, int key) {
			if (input == null || !input.isFocused()) {
				return false;
			}
			input.textboxKeyTyped(character, key);
			values.put(rule, input.getText());
			updateColor();
			return true;
		}

		@SuppressWarnings("unchecked")
		private List<String> getTooltip() {
			List<String> lines = new ArrayList<>();
			lines.add(EnumChatFormatting.YELLOW + rule);
			String description = getDescription(rule);
			if (!description.isEmpty()) {
				for (String line : (List<String>) fontRendererObj.listFormattedStringToWidth(description, TOOLTIP_WIDTH)) {
					lines.add(EnumChatFormatting.WHITE + line);
				}
			}
			lines.add(EnumChatFormatting.GRAY + I18n.format("editGamerule.default", defaults.get(rule)));
			return lines;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			if (isHovered) {
				list.hovered = this;
			}
			if (label.size() == 1) {
				fontRendererObj.drawStringWithShadow(label.get(0), x, y + 5, 0xFFFFFF);
			} else {
				fontRendererObj.drawStringWithShadow(label.get(0), x, y, 0xFFFFFF);
				fontRendererObj.drawStringWithShadow(label.get(1), x, y + 10, 0xFFFFFF);
			}
			int inputX = x + width - INPUT_WIDTH - 1;
			if (button == null) {
				input.setPosition(inputX, y);
				input.drawTextBox();
			} else {
				button.xPosition = inputX;
				button.yPosition = y;
				button.drawButton(mc, mouseX, mouseY);
			}
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			if (button == null) {
				input.mouseClicked(mouseX, mouseY, 0);
				if (input.isFocused()) {
					search.setFocused(false);
				}
			} else if (button.mousePressed(mc, mouseX, mouseY)) {
				button.func_146113_a(Minecraft.getMinecraft().getSoundHandler());
				values.put(rule, String.valueOf(!"true".equals(values.get(rule))));
				updateButton();
			}
		}
	}
}
