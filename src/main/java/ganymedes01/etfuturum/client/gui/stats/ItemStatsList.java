package ganymedes01.etfuturum.client.gui.stats;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.MenuList;
import ganymedes01.etfuturum.client.gui.modern.TabBar;
import ganymedes01.etfuturum.core.handlers.StatsHandler;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatList;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayList;
import java.util.List;

class ItemStatsList extends MenuList<MenuList.Row> {

	private static final int ROW_HEIGHT = 22;
	private static final int SLOT_SIZE = 18;
	private static final RenderItem ITEM_RENDER = new RenderItem();

	private final StatFileWriter stats;
	private final List<ItemRow> items = new ArrayList<>();
	private Column sortColumn;
	/** 1 when the smallest number is first, and -1 when it is the last one */
	private int sortOrder;
	private String tooltip;

	ItemStatsList(Minecraft mc, StatFileWriter stats, int width, int bottom) {
		super(mc, width, TabBar.HEIGHT, bottom, GuiStatistics.ROW_WIDTH, ROW_HEIGHT, false);
		this.stats = stats;
		for (Object object : Item.itemRegistry) {
			Item item = (Item) object;
			for (Column column : Column.values()) {
				if (item != null && getValue(column, item) > 0) {
					items.add(new ItemRow(item));
					break;
				}
			}
		}
		if (!items.isEmpty()) {
			rows.add(new HeaderRow());
			rows.addAll(items);
		}
	}

	private int getValue(Column column, Item item) {
		StatBase stat = column.getStat(item);
		return stat == null ? 0 : stats.writeStat(stat);
	}

	/**
	 * The first time that a column is pressed its biggest numbers are first, then its smallest ones, and then the items are not sorted by it.
	 */
	private void sort(Column column) {
		if (column != sortColumn) {
			sortColumn = column;
			sortOrder = -1;
		} else if (sortOrder == -1) {
			sortOrder = 1;
		} else {
			sortColumn = null;
			sortOrder = 0;
		}
		List<ItemRow> sorted = new ArrayList<>(items);
		if (sortColumn != null) {
			sorted.sort((one, two) -> {
				int difference = Integer.compare(getSortValue(one.item), getSortValue(two.item));
				return sortOrder * (difference == 0 ? Integer.compare(Item.getIdFromItem(one.item), Item.getIdFromItem(two.item)) : difference);
			});
		}
		rows.subList(1, rows.size()).clear();
		rows.addAll(sorted);
	}

	private int getSortValue(Item item) {
		return sortColumn == Column.MINED && !(item instanceof ItemBlock) ? -1 : getValue(sortColumn, item);
	}

	private static int getColumnX(int column) {
		return 75 + 40 * column;
	}

	void drawTooltip(GuiStatistics screen, int mouseX, int mouseY) {
		if (tooltip != null) {
			screen.drawText(tooltip, mouseX, mouseY);
			tooltip = null;
		}
	}

	private static boolean isInSlot(int x, int y, int mouseX, int mouseY) {
		return mouseX >= x && mouseX < x + SLOT_SIZE && mouseY >= y && mouseY < y + SLOT_SIZE;
	}

	private enum Column {
		MINED("mined", "block_mined"),
		BROKEN("broken", "item_broken"),
		CRAFTED("crafted", "item_crafted"),
		USED("used", "item_used"),
		PICKED_UP("picked_up", "item_picked_up"),
		DROPPED("dropped", "item_dropped");

		private final String name;
		private final String sprite;

		Column(String name, String sprite) {
			this.name = "stat_type.minecraft." + name;
			this.sprite = "statistics/" + sprite;
		}

		private StatBase getStat(Item item) {
			int id = Item.getIdFromItem(item);
			switch (this) {
				case MINED:
					int block = item instanceof ItemBlock ? Block.getIdFromBlock(Block.getBlockFromItem(item)) : -1;
					return block < 0 || block >= StatList.mineBlockStatArray.length ? null : StatList.mineBlockStatArray[block];
				case BROKEN:
					return StatList.objectBreakStats[id];
				case CRAFTED:
					return StatList.objectCraftStats[id];
				case USED:
					return StatList.objectUseStats[id];
				case PICKED_UP:
					return StatsHandler.INSTANCE.getPickedUp(item);
				default:
					return StatsHandler.INSTANCE.getDropped(item);
			}
		}
	}

	private class HeaderRow extends Row {

		private int x;
		private int y;

		private HeaderRow() {
			super(ROW_HEIGHT);
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			this.x = x;
			this.y = y + 1;
			GL11.glColor4f(1F, 1F, 1F, 1F);
			for (Column column : Column.values()) {
				int buttonX = x + getColumnX(column.ordinal()) - SLOT_SIZE;
				boolean isButtonHovered = isInSlot(buttonX, this.y, mouseX, mouseY);
				GuiSprites.draw(isButtonHovered ? "container/slot" : "statistics/header", buttonX, this.y, SLOT_SIZE, SLOT_SIZE);
				GuiSprites.draw(column.sprite, buttonX, this.y, SLOT_SIZE, SLOT_SIZE);
				if (isButtonHovered) {
					tooltip = I18n.format(column.name);
				}
			}
			if (sortColumn != null) {
				String arrow = sortOrder == 1 ? "statistics/sort_up" : "statistics/sort_down";
				GuiSprites.draw(arrow, x + getColumnX(sortColumn.ordinal()) - SLOT_SIZE * 2, this.y, SLOT_SIZE, SLOT_SIZE);
			}
		}

		@Override
		protected void press(int mouseX, int mouseY) {
			for (Column column : Column.values()) {
				if (isInSlot(x + getColumnX(column.ordinal()) - SLOT_SIZE, y, mouseX, mouseY)) {
					mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1F));
					sort(column);
				}
			}
		}
	}

	private class ItemRow extends Row {

		private final Item item;
		private final ItemStack stack;
		private final String[] values = new String[Column.values().length];

		private ItemRow(Item item) {
			super(ROW_HEIGHT);
			this.item = item;
			stack = new ItemStack(item);
			for (Column column : Column.values()) {
				StatBase stat = column.getStat(item);
				values[column.ordinal()] = stat == null ? I18n.format("stats.none") : stat.func_75968_a(stats.writeStat(stat));
			}
		}

		@Override
		protected void draw(int index, int x, int y, int width, int height, int mouseX, int mouseY, boolean isHovered) {
			GL11.glColor4f(1F, 1F, 1F, 1F);
			GuiSprites.draw("container/slot", x, y, SLOT_SIZE, SLOT_SIZE);
			GL11.glEnable(GL12.GL_RESCALE_NORMAL);
			RenderHelper.enableGUIStandardItemLighting();
			ITEM_RENDER.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x + 1, y + 1);
			RenderHelper.disableStandardItemLighting();
			GL11.glDisable(GL12.GL_RESCALE_NORMAL);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			int textY = y + height / 2 - 4;
			int color = index % 2 == 0 ? 0xFFFFFF : GuiStatistics.DARK_TEXT;
			for (int column = 0; column < values.length; column++) {
				String value = values[column];
				mc.fontRenderer.drawStringWithShadow(value, x + getColumnX(column) - mc.fontRenderer.getStringWidth(value), textY, color);
			}
			if (isInSlot(x, y, mouseX, mouseY)) {
				tooltip = stack.getDisplayName();
			}
		}
	}
}
