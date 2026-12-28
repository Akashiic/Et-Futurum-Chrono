package ganymedes01.etfuturum.client.gui.stats;

import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.TabBar;
import ganymedes01.etfuturum.core.handlers.StatsHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;

class MobStatsList extends MenuList<MenuList.Row> {

	private static final int ROW_HEIGHT = 36;
	private static final int NO_VALUE_TEXT = 0x808080;

	private final StatFileWriter stats;

	MobStatsList(Minecraft mc, StatFileWriter stats, int width, int bottom) {
		super(mc, width, TabBar.HEIGHT, bottom, GuiStatistics.ROW_WIDTH, ROW_HEIGHT, false);
		this.stats = stats;
		for (StatsHandler.MobStats mob : StatsHandler.INSTANCE.getMobs()) {
			addMob(mob.name, mob.killed, mob.killedBy);
		}
	}

	private void addMob(String name, StatBase killed, StatBase killedBy) {
		int kills = stats.writeStat(killed);
		int deaths = stats.writeStat(killedBy);
		if (kills > 0 || deaths > 0) {
			rows.add(new MobRow(I18n.format("entity." + name + ".name"), kills, deaths));
		}
	}

	private class MobRow extends Row {

		private final String name;
		private final String kills;
		private final String deaths;
		private final int killsColor;
		private final int deathsColor;

		private MobRow(String name, int kills, int deaths) {
			super(ROW_HEIGHT);
			this.name = name;
			this.kills = kills == 0 ? I18n.format("stat_type.minecraft.killed.none", name) : I18n.format("stat_type.minecraft.killed", kills, name);
			this.deaths = deaths == 0 ? I18n.format("stat_type.minecraft.killed_by.none", name) : I18n.format("stat_type.minecraft.killed_by", name, deaths);
			killsColor = kills == 0 ? NO_VALUE_TEXT : GuiStatistics.DARK_TEXT;
			deathsColor = deaths == 0 ? NO_VALUE_TEXT : GuiStatistics.DARK_TEXT;
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			mc.fontRenderer.drawStringWithShadow(name, x + 2, y + 1, 0xFFFFFF);
			mc.fontRenderer.drawStringWithShadow(kills, x + 12, y + 11, killsColor);
			mc.fontRenderer.drawStringWithShadow(deaths, x + 12, y + 20, deathsColor);
		}
	}
}
