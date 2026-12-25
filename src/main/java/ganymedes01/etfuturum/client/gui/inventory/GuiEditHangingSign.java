package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.client.renderer.tileentity.SignTextRenderer;
import ganymedes01.etfuturum.client.renderer.tileentity.TileEntityHangingSignRenderer;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import ganymedes01.etfuturum.network.HangingSignUpdateMessage;
import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/**
 * Edits hanging signs, and one side of the other signs after they were placed.
 */
public class GuiEditHangingSign extends GuiScreen {

	private static final int TEXTURE_SIZE = 16;
	private static final float TEXTURE_SCALE = 4.5F;
	private static final int SIGN_Y = 125;
	private static final int TEXT_Y = -22;
	/** With this size the text of signs that don't hang is as large as other text. */
	private static final float MODEL_SCALE = 60;
	private static final int BOARD_Y = -30;
	private static final int DEPTH = 50;
	private static final int MAX_SHORT_LINE = 15;
	private static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
	private static final ModelSign MODEL = new ModelSign();

	private final HangingSignOpenMessage sign;
	private final ResourceLocation texture;
	private final boolean isHanging;
	private final boolean isStanding;
	private int updateCounter;
	private int editLine;

	public GuiEditHangingSign(HangingSignOpenMessage sign) {
		this.sign = sign;
		isHanging = sign.wood != HangingSignOpenMessage.NOT_HANGING;
		Block block = Minecraft.getMinecraft().theWorld.getBlock(sign.x, sign.y, sign.z);
		isStanding = block != Blocks.wall_sign && !(block instanceof BlockWoodSign woodSign && !woodSign.standing);
		if (isHanging) {
			texture = new ResourceLocation("textures/gui/hanging_sign_" + WoodVariant.values()[sign.wood].getName() + ".png");
		} else {
			texture = block instanceof BlockWoodSign woodSign ? new ResourceLocation(woodSign.signTexture + ".png") : SIGN_TEXTURE;
		}
	}

	public boolean isEditing(int x, int y, int z) {
		return sign.x == x && sign.y == y && sign.z == z;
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
		if (!isHanging && sign.side == SignContents.FRONT && mc.getNetHandler() != null) {
			mc.getNetHandler().addToSendQueue(new C12PacketUpdateSign(sign.x, sign.y, sign.z, sign.lines));
		}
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
				if (ChatAllowedCharacters.isAllowedCharacter(typedChar) && fits(line + typedChar)) {
					sign.lines[editLine] = line + typedChar;
				}
			}
		}
	}

	private boolean fits(String line) {
		if (isHanging) {
			return line.length() <= SignContents.MAX_LINE_LENGTH && fontRendererObj.getStringWidth(line) <= TileEntityHangingSignRenderer.MAX_LINE_WIDTH;
		}
		return line.length() <= MAX_SHORT_LINE;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRendererObj, I18n.format(isHanging ? "hanging_sign.edit" : "sign.edit"), width / 2, 40, 0xFFFFFF);

		GL11.glPushMatrix();
		GL11.glTranslatef(width / 2.0F, SIGN_Y, 0);
		if (isHanging) {
			drawHangingSign();
		} else {
			drawSign();
		}
		SignTextRenderer.drawText(fontRendererObj, sign.lines, isHanging ? TileEntityHangingSignRenderer.LINE_HEIGHT : SignTextRenderer.LINE_HEIGHT, sign.color, sign.glowing, updateCounter / 6 % 2 == 0 ? editLine : -1);
		GL11.glPopMatrix();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	private void drawHangingSign() {
		GL11.glPushMatrix();
		GL11.glScalef(TEXTURE_SCALE, TEXTURE_SCALE, 1);
		GL11.glColor4f(1, 1, 1, 1);
		mc.getTextureManager().bindTexture(texture);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(-TEXTURE_SIZE / 2, -TEXTURE_SIZE, 0, 0, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE, TEXTURE_SIZE);
		GL11.glPopMatrix();
		GL11.glTranslatef(0, TEXT_Y, 0);
	}

	private void drawSign() {
		GL11.glPushMatrix();
		GL11.glTranslatef(0, 0, DEPTH);
		GL11.glScalef(MODEL_SCALE, MODEL_SCALE, -MODEL_SCALE);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_CULL_FACE);
		mc.getTextureManager().bindTexture(texture);
		MODEL.signStick.showModel = isStanding;
		MODEL.renderSign();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
		GL11.glTranslatef(0, BOARD_Y, DEPTH * 2);
	}
}
