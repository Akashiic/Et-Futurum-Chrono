package ganymedes01.etfuturum.client.gui.modern;

import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * The logo of the title screen, with the name of the edition below it.
 */
public final class TitleLogo {

	private static final ResourceLocation LOGO = new ResourceLocation("textures/gui/modern/title.png");
	private static final ResourceLocation EDITION = new ResourceLocation("textures/gui/modern/edition.png");
	private static final int TOP = 30;

	private TitleLogo() {
	}

	public static void draw(int screenWidth) {
		draw(screenWidth, TOP);
	}

	public static void draw(int screenWidth, int top) {
		GL11.glColor4f(1F, 1F, 1F, 1F);
		GuiSprites.drawPart(LOGO, screenWidth / 2 - 128, top, 256, 44, 0, 0, 256, 44, 256, 64);
		GuiSprites.drawPart(EDITION, screenWidth / 2 - 64, top + 37, 128, 14, 0, 0, 128, 14, 128, 16);
	}
}
