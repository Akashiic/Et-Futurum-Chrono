package ganymedes01.etfuturum.client.gui.inventory;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;

/**
 * The screen for a sign that was just placed, instead of the ones that show the sign in 3D.
 */
public class GuiEditPlacedSign extends GuiScreen {

	private final TileEntitySign sign;
	private final SignEditor editor;

	/**
	 * @param texture From {@link SignEditor#getSignTexture}
	 */
	public GuiEditPlacedSign(TileEntitySign sign, ResourceLocation texture) {
		this.sign = sign;
		Block block = sign.getBlockType();
		editor = new SignEditor(sign.signText, texture, false, SignEditor.isStanding(block), 0, SignEditor.canHaveCodes(block));
	}

	@Override
	@SuppressWarnings("unchecked")
	public void initGui() {
		buttonList.clear();
		buttonList.add(editor.init(fontRendererObj, width, height));
		sign.setEditable(false);
	}

	@Override
	public void onGuiClosed() {
		editor.close();
		NetHandlerPlayClient connection = mc.getNetHandler();
		if (connection != null) {
			connection.addToSendQueue(new C12PacketUpdateSign(sign.xCoord, sign.yCoord, sign.zCoord, sign.signText));
		}
		sign.setEditable(true);
	}

	@Override
	protected void actionPerformed(GuiButton button) {
		if (button.id == 0) {
			sign.markDirty();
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
		editor.draw();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}
}
