package ganymedes01.etfuturum.client.gui.advancements;

import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import net.minecraft.client.gui.Gui;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A page of achievements. An achievement whose parent is on another page is a root, and each root has its own tree below the one before.
 */
class AdvancementTab {

	static final int INSIDE_WIDTH = 234;
	static final int INSIDE_HEIGHT = 113;
	private static final int TILE_SIZE = 16;

	final String title;
	private final ResourceLocation background;
	private final Map<Achievement, AdvancementNode> nodes = new LinkedHashMap<>();
	private AdvancementWidget first;
	private AdvancementWidget hovered;
	private int width;
	private int height;
	private double scrollX;
	private double scrollY;
	private float fade;

	AdvancementTab(String title, String background, Collection<Achievement> achievements, StatFileWriter stats) {
		this.title = title;
		this.background = new ResourceLocation("textures/gui/modern/advancements/" + background + ".png");
		for (Achievement achievement : achievements) {
			if (achievement != null) {
				nodes.put(achievement, new AdvancementNode(new AdvancementWidget(achievement, stats)));
			}
		}
		for (AdvancementNode node : nodes.values()) {
			AdvancementNode parent = nodes.get(node.widget.achievement.parentAchievement);
			if (parent != null) {
				parent.addChild(node);
				node.widget.setParent(parent.widget);
			}
		}
		float row = 0;
		for (AdvancementNode node : nodes.values()) {
			if (!nodes.containsKey(node.widget.achievement.parentAchievement)) {
				row = node.place(row);
				first = first == null ? node.widget : first;
			}
		}
		for (AdvancementNode node : nodes.values()) {
			width = Math.max(width, node.widget.getX() + AdvancementWidget.WIDTH);
			height = Math.max(height, node.widget.getY() + AdvancementWidget.HEIGHT);
		}
		scrollX = canScrollX() ? 0 : INSIDE_WIDTH / 2 - width / 2;
		scrollY = canScrollY() ? Math.min(0, Math.max(INSIDE_HEIGHT - height, INSIDE_HEIGHT / 2 - height / 2)) : INSIDE_HEIGHT / 2 - height / 2;
		if (first != null && canScrollY()) {
			scrollY = MathHelper.clamp_double(INSIDE_HEIGHT / 2 - AdvancementWidget.HEIGHT / 2 - first.getY(), INSIDE_HEIGHT - height, 0);
		}
	}

	boolean isEmpty() {
		return first == null;
	}

	ItemStack getIcon() {
		return first.achievement.theItemStack;
	}

	private boolean canScrollX() {
		return width > INSIDE_WIDTH;
	}

	private boolean canScrollY() {
		return height > INSIDE_HEIGHT;
	}

	void scroll(double x, double y) {
		if (canScrollX()) {
			scrollX = MathHelper.clamp_double(scrollX + x, INSIDE_WIDTH - width, 0);
		}
		if (canScrollY()) {
			scrollY = MathHelper.clamp_double(scrollY + y, INSIDE_HEIGHT - height, 0);
		}
	}

	/**
	 * @param mouseX Counted from the inside of the window, as mouseY
	 */
	void update(int mouseX, int mouseY) {
		hovered = null;
		if (mouseX > 0 && mouseX < INSIDE_WIDTH && mouseY > 0 && mouseY < INSIDE_HEIGHT) {
			for (AdvancementNode node : nodes.values()) {
				if (node.widget.isMouseOver(MathHelper.floor_double(scrollX), MathHelper.floor_double(scrollY), mouseX, mouseY)) {
					hovered = node.widget;
					break;
				}
			}
		}
		fade = hovered != null ? Math.min(fade + 0.06F, 0.3F) : Math.max(fade - 0.12F, 0F);
	}

	void drawContents(int left, int top, int screenHeight) {
		int x = MathHelper.floor_double(scrollX);
		int y = MathHelper.floor_double(scrollY);
		MenuBackground.startClipping(left, top, INSIDE_WIDTH, INSIDE_HEIGHT, screenHeight);
		GL11.glPushMatrix();
		GL11.glTranslatef(left, top, 0F);
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawPart(background, 0, 0, INSIDE_WIDTH, INSIDE_HEIGHT, -x, -y, INSIDE_WIDTH, INSIDE_HEIGHT, TILE_SIZE, TILE_SIZE);
		for (AdvancementNode node : nodes.values()) {
			node.widget.drawLines(x, y, true);
		}
		for (AdvancementNode node : nodes.values()) {
			node.widget.drawLines(x, y, false);
		}
		for (AdvancementNode node : nodes.values()) {
			int widgetX = x + node.widget.getX();
			int widgetY = y + node.widget.getY();
			if (widgetX > -AdvancementWidget.WIDTH - 1 && widgetX < INSIDE_WIDTH && widgetY > -AdvancementWidget.HEIGHT && widgetY < INSIDE_HEIGHT) {
				node.widget.draw(x, y);
			}
		}
		GL11.glPopMatrix();
		MenuBackground.stopClipping();
	}

	void drawHovered(int left, int top, int screenWidth) {
		GL11.glPushMatrix();
		GL11.glTranslatef(left, top, 0F);
		Gui.drawRect(0, 0, INSIDE_WIDTH, INSIDE_HEIGHT, MathHelper.floor_float(fade * 255F) << 24);
		if (hovered != null) {
			hovered.drawHovered(MathHelper.floor_double(scrollX), MathHelper.floor_double(scrollY), left, screenWidth);
		}
		GL11.glPopMatrix();
	}
}
