package ganymedes01.etfuturum.client.gui.inventory;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.client.renderer.tileentity.SignTextRenderer;
import ganymedes01.etfuturum.core.utils.WoodVariant;
import ganymedes01.etfuturum.network.HangingSignOpenMessage;
import ganymedes01.etfuturum.network.HangingSignUpdateMessage;
import ganymedes01.etfuturum.tileentities.SignContents;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelSign;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Edits hanging signs, and one side of the other signs after they were placed.
 */
public class GuiEditHangingSign extends GuiScreen {

	/** With this size the text of signs that don't hang is as large as other text. */
	private static final float MODEL_SCALE = 60;
	/** From the middle of the screen, so that the text is in the middle of the board. */
	private static final int MODEL_Y = 4;
	private static final int DEPTH = 50;
	private static final int TEXT_DEPTH = 100;
	private static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
	private static final ModelSign MODEL = new ModelSign();

	private final HangingSignOpenMessage sign;
	private final SignEditor editor;
	private final boolean isHanging;
	private final boolean isStanding;
	/** For signs that have no picture, or null. */
	private final ResourceLocation modelTexture;

	public GuiEditHangingSign(HangingSignOpenMessage sign) {
		this.sign = sign;
		isHanging = sign.wood != HangingSignOpenMessage.NOT_HANGING;
		Block block = Minecraft.getMinecraft().theWorld.getBlock(sign.x, sign.y, sign.z);
		isStanding = SignEditor.isStanding(block);
		ResourceLocation texture = isHanging ? new ResourceLocation("textures/gui/hanging_sign_" + WoodVariant.values()[sign.wood].getName() + ".png") : SignEditor.getSignTexture(block);
		if (texture == null) {
			modelTexture = block instanceof BlockWoodSign woodSign ? new ResourceLocation(woodSign.signTexture + ".png") : SIGN_TEXTURE;
		} else {
			modelTexture = null;
		}
		editor = new SignEditor(sign.lines, texture, isHanging, isStanding, SignTextRenderer.getTextColor(sign.color, sign.glowing), false);
	}

	public boolean isEditing(int x, int y, int z) {
		return sign.x == x && sign.y == y && sign.z == z;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		buttonList.add(editor.init(fontRendererObj, width, height));
	}

	@Override
	public void onGuiClosed() {
		editor.close();
		if (!isHanging && sign.side == SignContents.FRONT && mc.getNetHandler() != null) {
			mc.getNetHandler().addToSendQueue(new C12PacketUpdateSign(sign.x, sign.y, sign.z, sign.lines));
		}
		EtFuturum.networkWrapper.sendToServer(new HangingSignUpdateMessage(sign.x, sign.y, sign.z, sign.side, sign.lines));
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == 0) {
			mc.displayGuiScreen(null);
		}
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode) {
		editor.keyTyped(typedChar, keyCode);
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		editor.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean doesGuiPauseGame() {
		return false;
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		GL11.glPushMatrix();
		if (modelTexture != null) {
			drawModel();
			GL11.glTranslatef(0, 0, TEXT_DEPTH);
		}
		editor.draw();
		GL11.glPopMatrix();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	private void drawModel() {
		GL11.glPushMatrix();
		GL11.glTranslatef(width / 2F, height / 2F + MODEL_Y, DEPTH);
		GL11.glScalef(MODEL_SCALE, MODEL_SCALE, -MODEL_SCALE);
		GL11.glColor4f(1, 1, 1, 1);
		GL11.glDisable(GL11.GL_CULL_FACE);
		mc.getTextureManager().bindTexture(modelTexture);
		MODEL.signStick.showModel = isStanding;
		MODEL.renderSign();
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glPopMatrix();
	}
}
