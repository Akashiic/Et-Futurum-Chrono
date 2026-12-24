package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityHangingSignRenderer;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import ganymedes01.etfuturum.network.HangingSignUpdateMessage;
import ganymedes01.etfuturum.tileentities.TileEntityHangingSign;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class GuiEditHangingSign extends GuiScreen {

	private static final int TEXTURE_SIZE = 16;
	private static final float TEXTURE_SCALE = 4.5F;
	private static final int SIGN_Y = 125;
	private static final int TEXT_Y = -22;

	private final HangingSignOpenMessage sign;
	private final ResourceLocation texture;
	private int updateCounter;
	private int editLine;

	public GuiEditHangingSign(HangingSignOpenMessage sign) {
		this.sign = sign;
		texture = new ResourceLocation("textures/gui/hanging_sign_" + WoodVariant.values()[sign.wood].getName() + ".png");
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		Keyboard.enableRepeatEvents(true);
		buttonList.add(new GuiButton(0, width / 2 - 100, height / 4 + 144, I18n.format("gui.done")));
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
		EtFuturum.networkWrapper.sendToServer(new HangingSignUpdateMessage(sign.x, sign.y, sign.z, sign.side, sign.lines));
	}

	@Override
	public void updateScreen() {
		updateCounter++;
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		mc.displayGuiScreen(null);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		String line = sign.lines[editLine];
		switch (keyCode) {
			case Keyboard.KEY_ESCAPE -> mc.displayGuiScreen(null);
			case Keyboard.KEY_UP -> editLine = editLine - 1 & 3;
			case Keyboard.KEY_DOWN, Keyboard.KEY_RETURN, Keyboard.KEY_NUMPADENTER -> editLine = editLine + 1 & 3;
			case Keyboard.KEY_BACK -> {
				if (!line.isEmpty()) {
					sign.lines[editLine] = line.substring(0, line.length() - 1);
				}
			}
			default -> {
				if (ChatAllowedCharacters.isAllowedCharacter(typedChar) && line.length() < TileEntityHangingSign.MAX_LINE_LENGTH
						&& fontRendererObj.getStringWidth(line + typedChar) <= TileEntityHangingSignRenderer.MAX_LINE_WIDTH) {
					sign.lines[editLine] = line + typedChar;
				}
			}
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format("hanging_sign.edit"), width / 2, 40, 0xFFFFFF);

		GL11.glPushMatrix();
		GL11.glTranslatef(width / 2.0F, SIGN_Y, 0);
		GL11.glPushMatrix();
		GL11.glScalef(TEXTURE_SCALE, TEXTURE_SCALE, 1);
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(texture);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(-TEXTURE_SIZE / 2, -TEXTURE_SIZE, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
		GL11.glPopMatrix();
		GL11.glTranslatef(0, TEXT_Y, 0);
		TileEntityHangingSignRenderer.drawText(fontRendererObj, sign.lines, sign.color, sign.glowing, updateCounter / 6 % 2 == 0 ? editLine : -1);
		GL11.glPopMatrix();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
