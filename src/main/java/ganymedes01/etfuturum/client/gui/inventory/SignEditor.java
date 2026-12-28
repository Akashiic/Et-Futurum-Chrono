package ganymedes01.etfuturum.client.gui.inventory;

import com.gtnewhorizon.gtnhlib.util.font.FontRendering;
import cpw.mods.fml.common.Loader;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.renderer.tileentity.SignTextRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityHangingSignRenderer;
import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

/**
 * The part that all screens for writing on signs have in common, like in newer versions: a flat picture of the sign, with a text field for each
 * line.
 */
public class SignEditor {

	private static final int LINE_WIDTH = 90;
	private static final int FIELD_HEIGHT = 10;
	private static final int TITLE_Y = 12;
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;
	private static final int FOOTER_HEIGHT = 33;
	private static final int CURSOR_BLINK = 300;
	private static final int MAX_SHORT_LINE = 15;
	private static final int MAX_LINE_WITH_CODES = 90;

	private final String[] lines;
	private final boolean isHanging;
	private final int color;
	private final ResourceLocation texture;
	private final int textureWidth;
	private final int textureHeight;
	private final int shownHeight;
	private final float scale;
	private final int spacing;
	private final int textY;
	private final boolean hasCodes;
	private final GuiTextField[] fields;

	private FontRenderer font;
	private int width;
	private int height;
	private int editLine;
	private long focusTime;

	/**
	 * @param lines   Changed while the player writes
	 * @param texture The picture of the sign, or null if the screen draws it
	 */
	public SignEditor(String[] lines, ResourceLocation texture, boolean isHanging, boolean isStanding, int color, boolean hasCodes) {
		this.lines = lines;
		this.texture = texture;
		this.isHanging = isHanging;
		this.color = 0xFF000000 | color;
		this.hasCodes = hasCodes;
		textureWidth = isHanging ? 16 : 24;
		textureHeight = isHanging ? 16 : 26;
		shownHeight = isHanging || isStanding ? textureHeight : 12;
		scale = isHanging ? 4.5F : 3.9F;
		spacing = isHanging ? TileEntityHangingSignRenderer.LINE_HEIGHT : SignTextRenderer.LINE_HEIGHT;
		textY = isHanging ? -22 : -26;
		fields = new GuiTextField[lines.length];
	}

	/**
	 * @return The picture of a sign that doesn't hang, or null if there is none, such as for the signs of other mods
	 */
	public static ResourceLocation getSignTexture(Block block) {
		if (!ModernGuis.areActive()) {
			return null;
		}
		String wood = "oak";
		if (block instanceof BlockWoodSign sign) {
			wood = sign.signTexture.substring(sign.signTexture.lastIndexOf('/') + 1);
		} else if (block != Blocks.standing_sign && block != Blocks.wall_sign) {
			return null;
		}
		ResourceLocation texture = new ResourceLocation("textures/gui/signs/" + wood + ".png");
		try {
			Minecraft.getMinecraft().getResourceManager().getResource(texture).getInputStream().close();
			return texture;
		} catch (IOException e) {
			return null;
		}
	}

	public static boolean isStanding(Block block) {
		return block != Blocks.wall_sign && !(block instanceof BlockWoodSign sign && !sign.standing);
	}

	/**
	 * Whether the text of the signs of the game can be longer than its packet allows in 1.7.10, because of color codes.
	 */
	public static boolean canHaveCodes(Block block) {
		return block instanceof BlockWoodSign || Loader.isModLoaded("hodgepodge");
	}

	public GuiButton init(FontRenderer font, int width, int height) {
		this.font = font;
		this.width = width;
		this.height = height;
		Keyboard.enableRepeatEvents(true);
		for (int i = 0; i < fields.length; i++) {
			//As wide as the screen, so that it never hides a part of the text
			GuiTextField field = new GuiTextField(font, 0, getLineY(i), width, FIELD_HEIGHT);
			field.setMaxStringLength(SignContents.MAX_LINE_LENGTH);
			field.setEnableBackgroundDrawing(false);
			field.setText(lines[i]);
			field.setCursorPositionEnd();
			if (fields[i] != null) {
				fields[i].setFocused(false);
			}
			fields[i] = field;
		}
		focus(editLine);
		return new GuiButton(0, (width - BUTTON_WIDTH) / 2, height - FOOTER_HEIGHT + (FOOTER_HEIGHT - BUTTON_HEIGHT + 1) / 2, BUTTON_WIDTH, BUTTON_HEIGHT, I18n.format("gui.done"));
	}

	public void close() {
		Keyboard.enableRepeatEvents(false);
		for (GuiTextField field : fields) {
			if (field != null) {
				field.setFocused(false);
			}
		}
	}

	private int getLineY(int line) {
		return height / 2 - lines.length * spacing / 2 + textY + line * spacing;
	}

	private int getTextX(int line) {
		int textWidth = font.getStringWidth(lines[line]);
		int boxWidth = Math.max(textWidth, getMaxWidth());
		return (width - boxWidth) / 2 + (boxWidth - textWidth) / 2;
	}

	private int getMaxWidth() {
		return isHanging ? TileEntityHangingSignRenderer.MAX_LINE_WIDTH : LINE_WIDTH;
	}

	private void focus(int line) {
		//The other one first, as this is how some mods know which one gets the text of the keyboard
		if (line != editLine) {
			fields[editLine].setFocused(false);
			fields[editLine].setCursorPositionEnd();
		}
		editLine = line;
		fields[line].setFocused(true);
		focusTime = Minecraft.getSystemTime();
	}

	private boolean fits(String line) {
		if (isHanging) {
			return line.length() <= SignContents.MAX_LINE_LENGTH && font.getStringWidth(line) <= getMaxWidth();
		}
		return hasCodes ? line.length() <= MAX_LINE_WITH_CODES && FontRendering.countVisibleChars(line) <= MAX_SHORT_LINE : line.length() <= MAX_SHORT_LINE;
	}

	public void keyTyped(char typedChar, int keyCode) {
		switch (keyCode) {
			case Keyboard.KEY_ESCAPE -> Minecraft.getMinecraft().displayGuiScreen(null);
			case Keyboard.KEY_UP -> focus((editLine + lines.length - 1) % lines.length);
			case Keyboard.KEY_DOWN, Keyboard.KEY_RETURN, Keyboard.KEY_NUMPADENTER -> focus((editLine + 1) % lines.length);
			case Keyboard.KEY_TAB -> focus((editLine + (GuiScreen.isShiftKeyDown() ? lines.length - 1 : 1)) % lines.length);
			default -> {
				GuiTextField field = fields[editLine];
				int cursor = field.getCursorPosition();
				int selection = field.getSelectionEnd();
				field.textboxKeyTyped(typedChar, keyCode);
				String text = field.getText();
				if (text.length() > lines[editLine].length() && !fits(text)) {
					field.setText(lines[editLine]);
					field.setCursorPosition(cursor);
					field.setSelectionPos(selection);
				} else {
					lines[editLine] = text;
				}
			}
		}
	}

	public void mouseClicked(int mouseX, int mouseY, int button) {
		for (int i = 0; i < lines.length; i++) {
			int boxWidth = Math.max(font.getStringWidth(lines[i]), getMaxWidth());
			int x = mouseX - (width - boxWidth) / 2;
			if (button == 0 && x >= 0 && x < boxWidth && mouseY >= getLineY(i) && mouseY < getLineY(i) + spacing) {
				if (i != editLine) {
					focus(i);
				}
				int position = font.trimStringToWidth(lines[i], Math.max(0, mouseX - getTextX(i))).length();
				if (GuiScreen.isShiftKeyDown()) {
					fields[i].setSelectionPos(position);
				} else {
					fields[i].setCursorPosition(position);
				}
				return;
			}
		}
	}

	/**
	 * Draws everything but the button and the darker background.
	 */
	public void draw() {
		if (texture != null) {
			GL11.glPushMatrix();
			GL11.glTranslatef(width / 2F, height / 2F, 0);
			GL11.glScalef(scale, scale, 1);
			GL11.glColor4f(1, 1, 1, 1);
			GL11.glEnable(GL11.GL_BLEND);
			Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
			Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(-textureWidth / 2, isHanging ? -16 : -13, 0, 0, textureWidth, shownHeight, textureWidth, textureHeight);
			GL11.glPopMatrix();
		}
		String title = I18n.format(isHanging ? "hanging_sign.edit" : "sign.edit");
		font.drawStringWithShadow(title, (width - font.getStringWidth(title)) / 2, TITLE_Y, 0xFFFFFF);
		for (int i = 0; i < lines.length; i++) {
			drawLine(i);
		}
	}

	private void drawLine(int index) {
		String line = lines[index];
		int x = getTextX(index);
		int y = getLineY(index);
		GuiTextField field = fields[index];
		//Mods that help to write in other alphabets look for the text there
		field.xPosition = x;
		if (index != editLine) {
			font.drawString(line, x, y, color);
			return;
		}
		//The part after the cursor is drawn on its own, as in all text fields
		int cursor = Math.min(field.getCursorPosition(), line.length());
		boolean isInside = cursor < line.length() || line.length() >= SignContents.MAX_LINE_LENGTH;
		int cursorX = x;
		if (!line.isEmpty()) {
			String before = line.substring(0, cursor);
			font.drawString(before, x, y, color);
			cursorX += font.getStringWidth(before) + (isInside ? 0 : 1);
			if (isInside) {
				font.drawString(line.substring(cursor), cursorX, y, color);
			}
		}
		int selection = Math.min(field.getSelectionEnd(), line.length());
		if (selection != cursor) {
			drawSelection(cursorX, y - 1, x + font.getStringWidth(line.substring(0, selection)) - 1, y + 10);
		}
		if ((Minecraft.getSystemTime() - focusTime) / CURSOR_BLINK % 2 == 0) {
			if (isInside) {
				Gui.drawRect(cursorX, y - 1, cursorX + 1, y + 10, color);
			} else {
				font.drawString("_", cursorX, y, color);
			}
		}
	}

	private static void drawSelection(int x0, int y0, int x1, int y1) {
		Tessellator tessellator = Tessellator.instance;
		int left = Math.min(x0, x1);
		int right = Math.max(x0, x1);
		GL11.glColor4f(0, 0, 1, 1);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
		GL11.glLogicOp(GL11.GL_OR_REVERSE);
		tessellator.startDrawingQuads();
		tessellator.addVertex(left, y1, 0);
		tessellator.addVertex(right, y1, 0);
		tessellator.addVertex(right, y0, 0);
		tessellator.addVertex(left, y0, 0);
		tessellator.draw();
		GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glColor4f(1, 1, 1, 1);
	}
}
