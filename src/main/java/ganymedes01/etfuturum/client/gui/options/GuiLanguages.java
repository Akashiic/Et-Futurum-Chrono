package ganymedes01.etfuturum.client.gui.options;

import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.SearchScreen;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.Language;
import net.minecraft.client.resources.LanguageManager;
import org.lwjgl.input.Keyboard;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The list of the languages. The language only changes when the player is done, because loading everything again takes long.
 */
public class GuiLanguages extends SearchScreen {

	private static final int HEADER_HEIGHT = 36;
	private static final int FOOTER_HEIGHT = 53;
	private static final int ROW_WIDTH = 270;
	private static final int ROW_HEIGHT = 18;
	private static final int WARNING_COLOR = 0xBABABA;
	private static final int FONT = 0;
	private static final int DONE = 1;

	/** The names that are different in newer versions */
	private static final Map<String, String> NAMES = new HashMap<>();

	private final LanguageManager languages;
	private LanguageList list;
	/** The code of the language */
	private String selected;

	static {
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(
				GuiLanguages.class.getResourceAsStream("/assets/etfuturum/language_names.txt"), StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (!line.startsWith("#")) {
					String[] codeAndName = line.split(" = ", 2);
					NAMES.put(codeAndName[0], codeAndName[1]);
				}
			}
		} catch (IOException e) {
			Logger.error("Could not read the names of the languages: " + e);
		}
	}

	public GuiLanguages(GuiScreen parent, LanguageManager languages) {
		super(parent, "options.language.title", "gui.language.search", 17);
		this.languages = languages;
		selected = languages.getCurrentLanguage().getLanguageCode();
	}

	@Override
	public void initGui() {
		super.initGui();
		addButton(FONT, width / 2 - 154, height - 28, "options.font");
		addButton(DONE, width / 2 + 4, height - 28, "gui.done");
		addList(list = new LanguageList());
		if (list.getSelected() != null) {
			list.center(list.getSelected());
			//Newer versions do it before the list has its final size
			list.setScroll(list.getScroll() - 2);
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == FONT) {
			mc.displayGuiScreen(OptionsScreens.createFont(this));
		} else {
			finish();
		}
	}

	@Override
	protected void close() {
		mc.displayGuiScreen(parent);
	}

	private void finish() {
		if (!selected.equals(languages.getCurrentLanguage().getLanguageCode())) {
			for (Object language : languages.getLanguages()) {
				if (((Language) language).getLanguageCode().equals(selected)) {
					change((Language) language);
					break;
				}
			}
		}
		close();
	}

	private void change(Language language) {
		languages.setCurrentLanguage(language);
		mc.gameSettings.language = language.getLanguageCode();
		mc.refreshResources();
		fontRendererObj.setUnicodeFlag(languages.isCurrentLocaleUnicode() || mc.gameSettings.forceUnicodeFont);
		fontRendererObj.setBidiFlag(languages.isCurrentLanguageBidirectional());
		mc.gameSettings.saveOptions();
	}

	@Override
	protected void filter() {
		list.fill();
	}

	@Override
	protected boolean useList(int key) {
		if (key == Keyboard.KEY_UP || key == Keyboard.KEY_DOWN) {
			list.move(key == Keyboard.KEY_UP ? -1 : 1);
			return true;
		}
		if (isFocused(list) && (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER || key == Keyboard.KEY_SPACE)) {
			finish();
			return true;
		}
		return false;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		drawCenteredString(fontRendererObj, I18n.format("options.languageAccuracyWarning"), width / 2, height - 45, WARNING_COLOR);
	}

	private class LanguageList extends MenuList<LanguageRow> {

		private LanguageList() {
			super(GuiLanguages.this.mc, GuiLanguages.this.width, HEADER_HEIGHT, GuiLanguages.this.height - FOOTER_HEIGHT, ROW_WIDTH, ROW_HEIGHT, true);
			fill();
		}

		private void fill() {
			rows.clear();
			String filter = getFilter().toLowerCase(Locale.ROOT);
			for (Object language : languages.getLanguages()) {
				LanguageRow row = new LanguageRow((Language) language);
				if (row.name.toLowerCase(Locale.ROOT).contains(filter)) {
					rows.add(row);
				}
			}
			setScroll(getScroll());
		}

		private void move(int step) {
			if (!rows.isEmpty()) {
				int index = getSelected() == null ? step > 0 ? 0 : rows.size() - 1 : Math.max(0, Math.min(rows.indexOf(getSelected()) + step, rows.size() - 1));
				selected = rows.get(index).code;
				focus(this);
				show(rows.get(index));
			}
		}

		@Override
		protected boolean canSelect() {
			return true;
		}

		@Override
		protected LanguageRow getSelected() {
			for (LanguageRow row : rows) {
				if (row.code.equals(selected)) {
					return row;
				}
			}
			return null;
		}

		@Override
		protected boolean isFocused() {
			return GuiLanguages.this.isFocused(this);
		}
	}

	private class LanguageRow extends MenuList.Row {

		private final String code;
		private final String name;
		private int left;

		private LanguageRow(Language language) {
			super(ROW_HEIGHT);
			code = language.getLanguageCode();
			name = NAMES.getOrDefault(code, language.toString());
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			left = x;
			fontRendererObj.setBidiFlag(true);
			drawCenteredString(fontRendererObj, name, x + width / 2, y + 3, 0xFFFFFF);
			fontRendererObj.setBidiFlag(languages.isCurrentLanguageBidirectional());
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			if (mouseX >= left - 2 && mouseX < left - 2 + ROW_WIDTH) {
				selected = code;
				focus(list);
				if (isDoubleClick(code)) {
					finish();
				}
			}
		}
	}
}
