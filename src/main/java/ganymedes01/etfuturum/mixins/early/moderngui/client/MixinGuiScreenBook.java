package ganymedes01.etfuturum.mixins.early.moderngui.client;

import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.gui.modern.PageEditor;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Books look like in newer versions, and the player can write in the middle of the text. Letters still go through the methods of 1.7.10,
 * because mods that help to write in other alphabets use them.
 */
@Mixin(GuiScreenBook.class)
public abstract class MixinGuiScreenBook extends GuiScreen {

	@Unique
	private static final int IMAGE_SIZE = 192;
	@Unique
	private static final int TOP = 2;
	@Unique
	private static final int TEXT_WIDTH = 114;
	@Unique
	private static final int TEXT_LEFT = 36;
	@Unique
	private static final int TEXT_TOP = 32;
	@Unique
	private static final int MAX_LINES = 14;
	@Unique
	private static final int MAX_LENGTH = 1024;
	@Unique
	private static final int MAX_PAGES = 100;
	/** What fits in the packet that saves the book, in bytes */
	@Unique
	private static final int MAX_SIZE = 30000;
	@Unique
	private static final int MAX_TITLE_LENGTH = 15;
	@Unique
	private static final int TITLE_LEFT = 36;
	@Unique
	private static final int TITLE_TOP = 50;
	@Unique
	private static final int NEXT_BUTTON = 1;
	@Unique
	private static final int PREVIOUS_BUTTON = 2;

	@Shadow
	@Final
	private static ResourceLocation bookGuiTextures;
	@Shadow
	@Final
	private EntityPlayer editingPlayer;
	@Shadow
	@Final
	private boolean bookIsUnsigned;
	@Shadow
	private boolean field_146481_r/*isModified*/;
	@Shadow
	private boolean field_146480_s/*isSigning*/;
	@Shadow
	private int bookTotalPages;
	@Shadow
	public int currPage;
	@Shadow
	private NBTTagList bookPages;
	@Shadow
	private String bookTitle;

	@Unique
	private PageEditor etfuturum$page;
	@Unique
	private PageEditor etfuturum$title;
	/** The page that the editor has */
	@Unique
	private int etfuturum$editedPage;

	@Shadow
	private void updateButtons() {
	}

	@Shadow
	private String func_146456_p/*getPageText*/() {
		return null;
	}

	@Shadow
	private void func_146457_a/*setPageText*/(String text) {
	}

	@Unique
	private int etfuturum$getLeft() {
		return (width - IMAGE_SIZE) / 2;
	}

	@Unique
	private GuiButton etfuturum$getButton(int id) {
		for (Object button : buttonList) {
			if (((GuiButton) button).id == id) {
				return (GuiButton) button;
			}
		}
		return null;
	}

	@Inject(method = "initGui", at = @At("TAIL"))
	private void moveButtons(CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			etfuturum$page = null;
			etfuturum$title = null;
			return;
		}
		GuiButton next = etfuturum$getButton(NEXT_BUTTON);
		GuiButton previous = etfuturum$getButton(PREVIOUS_BUTTON);
		if (next != null && previous != null) {
			next.xPosition = etfuturum$getLeft() + 116;
			previous.xPosition = etfuturum$getLeft() + 43;
			next.yPosition = previous.yPosition = TOP + 157;
		}
		if (bookIsUnsigned && etfuturum$page == null) {
			etfuturum$page = new PageEditor(fontRendererObj, TEXT_WIDTH, MAX_LENGTH, MAX_LINES);
			etfuturum$title = new PageEditor(fontRendererObj, TEXT_WIDTH, MAX_TITLE_LENGTH, 1);
			etfuturum$title.setText(bookTitle);
			etfuturum$editedPage = -1;
		}
	}

	@Inject(method = "updateButtons", at = @At("TAIL"))
	private void hideNextButton(CallbackInfo ci) {
		if (ModernGuis.areActive() && bookIsUnsigned && currPage >= MAX_PAGES - 1) {
			etfuturum$getButton(NEXT_BUTTON).visible = false;
		}
	}

	@ModifyConstant(method = "addNewPage", constant = @Constant(intValue = 50))
	private int allowMorePages(int pages) {
		return ModernGuis.areActive() ? MAX_PAGES : pages;
	}

	/**
	 * Every way to change the page ends here before the next letter is written.
	 */
	@Unique
	private void etfuturum$updateEditor() {
		if (etfuturum$editedPage != currPage) {
			etfuturum$page.setText(func_146456_p());
			etfuturum$editedPage = currPage;
		}
	}

	@Unique
	private void etfuturum$savePage() {
		String text = etfuturum$page.getText();
		if (text.equals(func_146456_p())) {
			return;
		}
		int size = text.getBytes(StandardCharsets.UTF_8).length;
		for (int i = 0; i < bookPages.tagCount(); i++) {
			size += i == currPage ? 0 : bookPages.getStringTagAt(i).getBytes(StandardCharsets.UTF_8).length;
		}
		if (size > MAX_SIZE && text.length() > func_146456_p().length()) {
			etfuturum$page.setText(func_146456_p());
		} else {
			func_146457_a(text);
		}
	}

	@Inject(method = "keyTyped", at = @At("HEAD"), cancellable = true)
	private void turnPage(char character, int key, CallbackInfo ci) {
		if (!ModernGuis.areActive() || field_146480_s || key != Keyboard.KEY_PRIOR && key != Keyboard.KEY_NEXT) {
			return;
		}
		GuiButton button = etfuturum$getButton(key == Keyboard.KEY_NEXT ? NEXT_BUTTON : PREVIOUS_BUTTON);
		if (button != null && button.visible) {
			actionPerformed(button);
		}
		ci.cancel();
	}

	@Inject(method = "keyTypedInBook", at = @At("HEAD"), cancellable = true)
	private void editPage(char character, int key, CallbackInfo ci) {
		if (etfuturum$page != null) {
			etfuturum$updateEditor();
			if (etfuturum$page.keyTyped(character, key)) {
				etfuturum$savePage();
				ci.cancel();
			}
		}
	}

	@Inject(method = "func_146459_b", at = @At("HEAD"), cancellable = true)
	private void insertText(String text, CallbackInfo ci) {
		if (etfuturum$page != null) {
			ci.cancel();
			if (!field_146480_s) {
				etfuturum$updateEditor();
				etfuturum$page.insert(text);
				etfuturum$savePage();
			}
		}
	}

	@Inject(method = "func_146460_c", at = @At("HEAD"), cancellable = true)
	private void editTitle(char character, int key, CallbackInfo ci) {
		if (etfuturum$title == null || key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
			return;
		}
		if (!etfuturum$title.keyTyped(character, key)) {
			etfuturum$title.insert(Character.toString(character));
		}
		if (!bookTitle.equals(etfuturum$title.getText())) {
			bookTitle = etfuturum$title.getText();
			field_146481_r = true;
			updateButtons();
		}
		ci.cancel();
	}

	@Unique
	private boolean etfuturum$isInPage(int x, int y) {
		return x >= -4 && x < TEXT_WIDTH + 4 && y >= -4 && y < 130;
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		if (etfuturum$page == null || button != 0 || mc.currentScreen != this) {
			return;
		}
		int x = mouseX - etfuturum$getLeft() - TEXT_LEFT;
		if (field_146480_s) {
			if (x >= 0 && x < TEXT_WIDTH && mouseY >= TITLE_TOP && mouseY < TITLE_TOP + 20) {
				etfuturum$title.mouseClicked(x, 0);
			}
		} else if (etfuturum$isInPage(x + 1, mouseY - TEXT_TOP)) {
			etfuturum$updateEditor();
			etfuturum$page.mouseClicked(x + 1, mouseY - TEXT_TOP);
		}
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
		super.mouseClickMove(mouseX, mouseY, button, time);
		if (etfuturum$page == null || button != 0) {
			return;
		}
		int x = mouseX - etfuturum$getLeft() - TEXT_LEFT;
		if (field_146480_s) {
			if (mouseY >= TITLE_TOP && mouseY < TITLE_TOP + 20) {
				etfuturum$title.mouseDragged(x, 0);
			}
		} else if (etfuturum$isInPage(x + 1, mouseY - TEXT_TOP)) {
			etfuturum$page.mouseDragged(x + 1, mouseY - TEXT_TOP);
		}
	}

	@Unique
	private void etfuturum$drawCentered(String text, int y) {
		fontRendererObj.drawString(text, etfuturum$getLeft() + TEXT_LEFT + (TEXT_WIDTH - fontRendererObj.getStringWidth(text)) / 2, y, 0);
	}

	@Unique
	@SuppressWarnings("unchecked")
	private void etfuturum$drawLines(String text, int y) {
		List<String> lines = fontRendererObj.listFormattedStringToWidth(text, TEXT_WIDTH);
		for (int i = 0; i < Math.min(lines.size(), MAX_LINES); i++) {
			fontRendererObj.drawString(lines.get(i), etfuturum$getLeft() + TEXT_LEFT, y + i * PageEditor.LINE_HEIGHT, 0);
		}
	}

	@Inject(method = "drawScreen", at = @At("HEAD"), cancellable = true)
	private void drawModernBook(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
		if (!ModernGuis.areActive()) {
			return;
		}
		drawDefaultBackground();
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(bookGuiTextures);
		drawTexturedModalRect(etfuturum$getLeft(), TOP, 0, 0, IMAGE_SIZE, IMAGE_SIZE);
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (field_146480_s) {
			etfuturum$drawCentered(I18n.format("book.editTitle"), 34);
			etfuturum$drawCentered(EnumChatFormatting.DARK_GRAY + I18n.format("book.byAuthor", editingPlayer.getCommandSenderName()), 60);
			etfuturum$drawLines(I18n.format("book.finalizeWarning"), 82);
			if (etfuturum$title != null) {
				etfuturum$title.draw(etfuturum$getLeft() + TITLE_LEFT, TITLE_TOP);
			}
		} else {
			String number = I18n.format("book.pageIndicator", currPage + 1, bookTotalPages);
			fontRendererObj.drawString(number, etfuturum$getLeft() + 148 - fontRendererObj.getStringWidth(number), TOP + 16, 0);
			if (etfuturum$page != null) {
				etfuturum$updateEditor();
				etfuturum$page.draw(etfuturum$getLeft() + TEXT_LEFT - 1, TEXT_TOP);
			} else {
				etfuturum$drawLines(func_146456_p(), TEXT_TOP);
			}
		}
		ci.cancel();
	}
}
