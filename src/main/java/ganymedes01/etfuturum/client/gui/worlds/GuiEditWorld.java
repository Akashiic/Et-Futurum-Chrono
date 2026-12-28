package ganymedes01.etfuturum.client.gui.worlds;

import ganymedes01.etfuturum.client.gui.modern.MenuBackground;
import ganymedes01.etfuturum.client.gui.modern.ModernTextField;
import ganymedes01.etfuturum.client.gui.modern.SystemToast;
import ganymedes01.etfuturum.core.utils.Logger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraft.world.storage.WorldInfo;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.io.IOException;

/**
 * Changes the name of a world, and does what newer versions can do with its files. There are no old worlds to optimize in 1.7.10.
 */
public class GuiEditWorld extends GuiScreen {

	private static final int SAVE = 0;
	private static final int CANCEL = 1;
	private static final int RESET_ICON = 2;
	private static final int OPEN_FOLDER = 3;
	private static final int BACK_UP = 4;
	private static final int OPEN_BACKUPS = 5;

	private static final int WIDTH = 200;
	private static final int SPACING = 5;
	private static final int SPACER = 20;
	private static final int ROW_HEIGHT = 20 + SPACING;
	private static final int HEIGHT = SPACER + SPACING + 9 + SPACING + ROW_HEIGHT * 5 + SPACER + SPACING + 20;
	private static final double MEGABYTE = 1024D * 1024D;

	private final GuiScreen parent;
	private final String world;
	private final File folder;
	private ModernTextField name;
	private GuiButton save;

	/**
	 * @param world The name of its folder
	 */
	public GuiEditWorld(GuiScreen parent, String world) {
		this.parent = parent;
		this.world = world;
		folder = WorldFiles.getFolder(world);
	}

	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		int left = (width - WIDTH) / 2;
		int y = getLabelY() + 9 + SPACING;
		String text;
		if (name == null) {
			WorldInfo info = mc.getSaveLoader().getWorldInfo(world);
			text = info == null ? world : info.getWorldName();
		} else {
			text = name.getText();
		}
		name = new ModernTextField(fontRendererObj, left, y, WIDTH, 20);
		name.setText(text);
		name.setFocused(true);
		buttonList.clear();
		y += ROW_HEIGHT;
		addButton(RESET_ICON, left, y, WIDTH, "selectWorld.edit.resetIcon").enabled = folder != null && getIcon().isFile();
		y += ROW_HEIGHT;
		addButton(OPEN_FOLDER, left, y, WIDTH, "selectWorld.edit.openFolder").enabled = folder != null;
		y += ROW_HEIGHT;
		addButton(BACK_UP, left, y, WIDTH, "selectWorld.edit.backup").enabled = folder != null;
		y += ROW_HEIGHT;
		addButton(OPEN_BACKUPS, left, y, WIDTH, "selectWorld.edit.backupFolder");
		y += ROW_HEIGHT + SPACER + SPACING;
		save = addButton(SAVE, left, y, 98, "selectWorld.edit.save");
		addButton(CANCEL, left + 102, y, 98, "gui.cancel");
		updateSave();
	}

	@SuppressWarnings("unchecked")
	private GuiButton addButton(int id, int x, int y, int buttonWidth, String key) {
		GuiButton button = new GuiButton(id, x, y, buttonWidth, 20, I18n.format(key));
		buttonList.add(button);
		return button;
	}

	private int getLabelY() {
		return (height - HEIGHT) / 2 + SPACER + SPACING;
	}

	private File getIcon() {
		return new File(folder, "icon.png");
	}

	private void updateSave() {
		save.enabled = !name.getText().trim().isEmpty();
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	public void updateScreen() {
		name.updateCursorCounter();
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (!button.enabled) {
			return;
		}
		switch (button.id) {
			case SAVE:
				mc.getSaveLoader().renameWorld(world, name.getText().trim());
				mc.displayGuiScreen(parent);
				break;
			case CANCEL:
				mc.displayGuiScreen(parent);
				break;
			case RESET_ICON:
				if (!getIcon().delete()) {
					Logger.error("Could not delete " + getIcon());
				}
				button.enabled = false;
				break;
			case OPEN_FOLDER:
				WorldFiles.open(folder);
				break;
			case BACK_UP:
				backUp();
				break;
			case OPEN_BACKUPS:
				File backups = WorldFiles.getBackupsFolder();
				if (backups.isDirectory() || backups.mkdirs()) {
					WorldFiles.open(backups);
				}
				break;
			default:
				break;
		}
	}

	/**
	 * Without stopping the game, because it can take long.
	 */
	private void backUp() {
		mc.displayGuiScreen(new GuiWaiting(I18n.format("selectWorld.waitingForBackup.title"), I18n.format("selectWorld.waitingForBackup.message")));
		Thread thread = new Thread(() -> {
			try {
				int size = MathHelper.ceiling_double_int(WorldFiles.backUp(folder) / MEGABYTE);
				finishBackup(true, I18n.format("selectWorld.edit.backupCreated", world), I18n.format("selectWorld.edit.backupSize", size));
			} catch (IOException | RuntimeException e) {
				Logger.error("Could not back up " + world + ": " + e);
				finishBackup(false, I18n.format("selectWorld.edit.backupFailed"), String.valueOf(e.getMessage()));
			}
		}, "World backup");
		thread.start();
	}

	private void finishBackup(boolean isDone, String title, String message) {
		Minecraft.getMinecraft().func_152344_a(() -> {
			Minecraft.getMinecraft().displayGuiScreen(isDone ? parent : this);
			SystemToast.INSTANCE.show(title, message);
		});
	}

	@Override
	protected void keyTyped(char character, int key) {
		if (key == Keyboard.KEY_ESCAPE) {
			mc.displayGuiScreen(parent);
		} else if (key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
			actionPerformed(save);
		} else {
			name.textboxKeyTyped(character, key);
			updateSave();
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		name.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		MenuBackground.draw(width, height);
		drawCenteredString(fontRendererObj, I18n.format("selectWorld.edit.title"), width / 2, 15, 0xFFFFFF);
		fontRendererObj.drawStringWithShadow(I18n.format("selectWorld.enterName"), (width - WIDTH) / 2, getLabelY(), 0xAAAAAA);
		name.drawTextBox();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
