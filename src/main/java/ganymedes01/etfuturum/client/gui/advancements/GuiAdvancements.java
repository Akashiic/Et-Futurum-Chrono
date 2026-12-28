package ganymedes01.etfuturum.client.gui.advancements;

import ganymedes01.etfuturum.advancement.Advancements;
import ganymedes01.etfuturum.client.gui.modern.GuiSprites;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.AchievementPage;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * The screen of the advancements in newer versions, with the achievements of 1.7.10 and of other mods. Each page of achievements is a tab.
 */
public class GuiAdvancements extends GuiScreen implements IProgressMeter {

	static final int WINDOW_WIDTH = 252;
	static final int WINDOW_HEIGHT = 140;
	private static final int INSIDE_X = 9;
	private static final int INSIDE_Y = 18;
	private static final int SCROLL_SPEED = 16;
	private static final ResourceLocation WINDOW = new ResourceLocation("textures/gui/modern/advancements/window.png");
	private static final int DONE = 0;
	private static final int PREVIOUS = 1;
	private static final int NEXT = 2;

	/** Title of the tab that was open the last time */
	private static String lastTab;

	private final GuiScreen parent;
	private final StatFileWriter stats;
	private final List<AdvancementTab> tabs = new ArrayList<>();
	private AdvancementTab selectedTab;
	/** Each page has as many tabs as fit around the window */
	private int page;
	private int windowX;
	private int windowY;
	private boolean isLoaded;
	private boolean isDragging;
	private int lastMouseX;
	private int lastMouseY;

	public GuiAdvancements(GuiScreen parent, StatFileWriter stats) {
		this.parent = parent;
		this.stats = stats;
		List<Achievement> withoutPage = new ArrayList<>();
		for (Object achievement : AchievementList.achievementList) {
			if (!AchievementPage.isAchievementInPages((Achievement) achievement) && !Advancements.isReplaced((Achievement) achievement)) {
				withoutPage.add((Achievement) achievement);
			}
		}
		//The set doesn't keep the order in which the pages were registered
		List<AchievementPage> modernPages = new ArrayList<>();
		List<AchievementPage> otherPages = new ArrayList<>();
		for (int i = 0; i < AchievementPage.getAchievementPages().size(); i++) {
			AchievementPage achievementPage = AchievementPage.getAchievementPage(i);
			(isModern(achievementPage) ? modernPages : otherPages).add(achievementPage);
		}
		if (ConfigFunctions.enableModernAdvancements) {
			modernPages.forEach(this::addTab);
			otherPages.forEach(this::addTab);
			//Only what other mods added without a page is left
			addTab(I18n.format("key.categories.misc"), "stone", withoutPage);
		} else {
			addTab(AchievementPage.getTitle(-1), "stone", withoutPage);
			modernPages.forEach(this::addTab);
			otherPages.forEach(this::addTab);
		}
		if (!tabs.isEmpty()) {
			selectedTab = tabs.get(0);
			for (AdvancementTab tab : tabs) {
				if (tab.title.equals(lastTab)) {
					selectedTab = tab;
				}
			}
			page = tabs.indexOf(selectedTab) / AdvancementTabSide.TABS;
		}
	}

	private static boolean isModern(AchievementPage page) {
		return page.getAchievements().stream().anyMatch(Advancements::isModern);
	}

	private void addTab(AchievementPage achievementPage) {
		String background = switch (achievementPage.getName()) {
			case "Nether" -> "nether";
			case "The End" -> "end";
			case "Story" -> "stone";
			case "Husbandry" -> "husbandry";
			default -> "adventure";
		};
		addTab(getTitle(achievementPage), background, achievementPage.getAchievements());
	}

	/**
	 * Names of pages can't be translated, but advancements have the name of the first one.
	 */
	private static String getTitle(AchievementPage page) {
		for (Achievement achievement : page.getAchievements()) {
			if (Advancements.isModern(achievement)) {
				return achievement.func_150951_e().getUnformattedText();
			}
		}
		return page.getName();
	}

	private void addTab(String title, String background, Collection<Achievement> achievements) {
		AdvancementTab tab = new AdvancementTab(title, background, achievements, stats);
		if (!tab.isEmpty()) {
			tabs.add(tab);
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		mc.getNetHandler().addToSendQueue(new C16PacketClientStatus(C16PacketClientStatus.EnumState.REQUEST_STATS));
		windowX = (width - WINDOW_WIDTH) / 2;
		windowY = (height - WINDOW_HEIGHT) / 2;
		buttonList.clear();
		buttonList.add(new GuiButton(DONE, width / 2 - 100, height - 26, 200, 20, I18n.format("gui.done")));
		if (tabs.size() > AdvancementTabSide.TABS) {
			buttonList.add(new GuiButton(PREVIOUS, width / 2 - 124, height - 26, 20, 20, "<"));
			buttonList.add(new GuiButton(NEXT, width / 2 + 104, height - 26, 20, 20, ">"));
		}
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == DONE) {
			mc.displayGuiScreen(parent);
			return;
		}
		int pages = (tabs.size() - 1) / AdvancementTabSide.TABS + 1;
		page = (page + (button.id == NEXT ? 1 : pages - 1)) % pages;
		select(getVisibleTabs().get(0));
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		if (keyCode == Keyboard.KEY_ESCAPE || AdvancementsKey.INSTANCE.is(keyCode)) {
			mc.displayGuiScreen(parent);
		} else if (keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
			mc.displayGuiScreen(null);
		}
	}

	private List<AdvancementTab> getVisibleTabs() {
		if (tabs.isEmpty()) {
			return Collections.emptyList();
		}
		int start = page * AdvancementTabSide.TABS;
		return tabs.subList(start, Math.min(start + AdvancementTabSide.TABS, tabs.size()));
	}

	private void select(AdvancementTab tab) {
		selectedTab = tab;
		lastTab = tab.title;
	}

	private AdvancementTab getTabAt(int mouseX, int mouseY) {
		if (tabs.size() > 1) {
			List<AdvancementTab> visible = getVisibleTabs();
			for (int i = 0; i < visible.size(); i++) {
				if (AdvancementTabSide.get(i).isMouseOver(windowX, windowY, i, mouseX, mouseY)) {
					return visible.get(i);
				}
			}
		}
		return null;
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		AdvancementTab tab = button == 0 ? getTabAt(mouseX, mouseY) : null;
		if (tab != null) {
			select(tab);
		}
		if (button == 0) {
			isDragging = true;
			lastMouseX = mouseX;
			lastMouseY = mouseY;
		}
		super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
		if (isDragging && selectedTab != null) {
			selectedTab.scroll(mouseX - lastMouseX, mouseY - lastMouseY);
			lastMouseX = mouseX;
			lastMouseY = mouseY;
		}
	}

	@Override
	protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
		super.mouseMovedOrUp(mouseX, mouseY, button);
		if (button == 0) {
			isDragging = false;
		}
	}

	@Override
	public void handleMouseInput() {
		super.handleMouseInput();
		int wheel = Integer.signum(Mouse.getEventDWheel());
		if (wheel != 0 && selectedTab != null) {
			if (isShiftKeyDown()) {
				selectedTab.scroll(wheel * SCROLL_SPEED, 0);
			} else {
				selectedTab.scroll(0, wheel * SCROLL_SPEED);
			}
		}
	}

	@Override
	public void updateScreen() {
		if (selectedTab != null) {
			int mouseX = Mouse.getX() * width / mc.displayWidth;
			int mouseY = height - Mouse.getY() * height / mc.displayHeight - 1;
			selectedTab.update(mouseX - windowX - INSIDE_X, mouseY - windowY - INSIDE_Y);
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format("gui.advancements"), width / 2, 12, 0xFFFFFF);
		super.drawScreen(mouseX, mouseY, partialTicks);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		int insideX = windowX + INSIDE_X;
		int insideY = windowY + INSIDE_Y;
		if (selectedTab == null) {
			drawRect(insideX, insideY, insideX + AdvancementTab.INSIDE_WIDTH, insideY + AdvancementTab.INSIDE_HEIGHT, 0xFF000000);
			int middle = insideX + AdvancementTab.INSIDE_WIDTH / 2;
			drawCenteredString(fontRendererObj, I18n.format("advancements.empty"), middle, insideY + 52, 0xFFFFFF);
			drawCenteredString(fontRendererObj, I18n.format("advancements.sad_label"), middle, insideY + 104, 0xFFFFFF);
		} else {
			selectedTab.drawContents(insideX, insideY, height);
		}
		drawWindow();
		if (selectedTab != null) {
			selectedTab.drawHovered(insideX, insideY, width);
		}
		AdvancementTab tab = getTabAt(mouseX, mouseY);
		if (tab != null) {
			drawHoveringText(Collections.singletonList(tab.title), mouseX, mouseY, fontRendererObj);
		}
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
	}

	private void drawWindow() {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawPart(WINDOW, windowX, windowY, WINDOW_WIDTH, WINDOW_HEIGHT, 0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, 256, 256);
		if (tabs.size() > 1) {
			List<AdvancementTab> visible = getVisibleTabs();
			for (int i = 0; i < visible.size(); i++) {
				AdvancementTabSide.get(i).draw(windowX, windowY, i, visible.get(i) == selectedTab);
			}
			for (int i = 0; i < visible.size(); i++) {
				if (visible.get(i).getIcon() != null) {
					AdvancementTabSide.get(i).drawIcon(windowX, windowY, i, visible.get(i).getIcon());
				}
			}
		}
		fontRendererObj.drawString(selectedTab == null ? I18n.format("gui.advancements") : selectedTab.title, windowX + 8, windowY + 6, 0x404040);
	}

	static void drawItem(ItemStack stack, int x, int y, int depth) {
		Minecraft mc = Minecraft.getMinecraft();
		RenderHelper.enableGUIStandardItemLighting();
		GL11.glEnable(GL12.GL_RESCALE_NORMAL);
		GL11.glEnable(GL11.GL_COLOR_MATERIAL);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		itemRender.zLevel = depth;
		itemRender.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), stack, x, y);
		itemRender.zLevel = 0;
		GL11.glDisable(GL11.GL_DEPTH_TEST);
		GL11.glDisable(GL12.GL_RESCALE_NORMAL);
		RenderHelper.disableStandardItemLighting();
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	/**
	 * Called when the server sends the achievements. MCP name: {@code onStatsUpdated}
	 */
	@Override
	public void func_146509_g() {
		isLoaded = true;
	}

	/**
	 * The world can only stop after sending the achievements.
	 */
	@Override
	public boolean doesGuiPauseGame() {
		return isLoaded;
	}
}
