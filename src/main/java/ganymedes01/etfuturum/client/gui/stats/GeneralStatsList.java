package ganymedes01.etfuturum.client.gui.stats;

import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.TabBar;
import net.minecraft.client.Minecraft;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;

import java.util.Comparator;

class GeneralStatsList extends MenuList<MenuList.Row> {

	private static final int ROW_HEIGHT = 14;

	private final StatFileWriter stats;

	GeneralStatsList(Minecraft mc, StatFileWriter stats, int width, int bottom) {
		super(mc, width, TabBar.HEIGHT, bottom, GuiStatistics.ROW_WIDTH, ROW_HEIGHT, false);
		this.stats = stats;
		StatList.generalStats.stream().map(StatRow::new).sorted(Comparator.comparing(row -> row.name)).forEach(rows::add);
	}

	private class StatRow extends Row {

		private final String name;
		private final String value;

		private StatRow(StatBase stat) {
			super(ROW_HEIGHT);
			name = stat.func_150951_e().getUnformattedText();
			value = stat.func_75968_a(stats.writeStat(stat));
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			int color = index % 2 == 0 ? 0xFFFFFF : GuiStatistics.DARK_TEXT;
			int textY = y + height / 2 - 4;
			mc.fontRenderer.drawStringWithShadow(name, x + 2, textY, color);
			mc.fontRenderer.drawStringWithShadow(value, x + width - mc.fontRenderer.getStringWidth(value) - 4, textY, color);
		}
	}
}
