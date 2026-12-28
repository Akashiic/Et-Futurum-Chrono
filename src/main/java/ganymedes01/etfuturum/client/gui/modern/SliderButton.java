package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

/**
 * A slider with any size, for a value between 0 and 1.
 */
public abstract class SliderButton extends GuiButton {

	private static final int HANDLE_WIDTH = 8;
	private static final int TEXTURE_HEIGHT = 20;
	private static final int TEXT_MARGIN = 2;

	private float value;
	private boolean isDragged;

	protected SliderButton(int id, int x, int y, int width, int height, float value) {
		super(id, x, y, width, height, "");
		this.value = value;
		displayString = getText(value);
	}

	protected abstract String getText(float value);

	protected abstract void onChanged(float value);

	/**
	 * Without the highlight and the text for buttons that are off.
	 */
	@Override
	public int getHoverState(boolean isMouseOver) {
		return 0;
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY) {
		if (!visible) {
			return;
		}
		field_146123_n = mouseX >= xPosition && mouseY >= yPosition && mouseX < xPosition + width && mouseY < yPosition + height;
		mouseDragged(mc, mouseX, mouseY);
		int handleX = xPosition + (int) (value * (width - HANDLE_WIDTH));
		GL11.glColor4f(1, 1, 1, 1);
		if (ModernGuis.areActive()) {
			GuiSprites.drawNineSlice("widget/slider", xPosition, yPosition, width, height, 200, TEXTURE_HEIGHT, 1);
			GuiSprites.draw(field_146123_n || isDragged ? "widget/slider_handle_highlighted" : "widget/slider_handle", handleX, yPosition, HANDLE_WIDTH, height);
		} else {
			mc.getTextureManager().bindTexture(buttonTextures);
			GL11.glEnable(GL11.GL_BLEND);
			OpenGlHelper.glBlendFunc(770, 771, 1, 0);
			drawTexturedModalRect(xPosition, yPosition, 0, 46, width / 2, height);
			drawTexturedModalRect(xPosition + width / 2, yPosition, 200 - width / 2, 46, width / 2, height);
			drawTexturedModalRect(handleX, yPosition, 0, 66, HANDLE_WIDTH / 2, height);
			drawTexturedModalRect(handleX + HANDLE_WIDTH / 2, yPosition, 196, 66, HANDLE_WIDTH / 2, height);
		}
		int textY = yPosition + (height - 8) / 2;
		if (!ScrollingText.draw(mc.fontRenderer, displayString, xPosition + TEXT_MARGIN, xPosition + width - TEXT_MARGIN, textY, 0xFFFFFF)) {
			drawCenteredString(mc.fontRenderer, displayString, xPosition + width / 2, textY, 0xFFFFFF);
		}
	}

	protected final void setValue(float value) {
		this.value = value;
	}

	private void setFromMouse(int mouseX) {
		value = Math.max(0, Math.min(1, (mouseX - xPosition - HANDLE_WIDTH / 2) / (float) (width - HANDLE_WIDTH)));
		displayString = getText(value);
		onChanged(value);
	}

	@Override
	protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
		if (isDragged) {
			setFromMouse(mouseX);
		}
	}

	@Override
	public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
		if (!super.mousePressed(mc, mouseX, mouseY)) {
			return false;
		}
		setFromMouse(mouseX);
		isDragged = true;
		return true;
	}

	@Override
	public void mouseReleased(int mouseX, int mouseY) {
		if (isDragged) {
			isDragged = false;
			onReleased();
		}
	}

	/**
	 * After the value was chosen.
	 */
	protected void onReleased() {
	}
}
