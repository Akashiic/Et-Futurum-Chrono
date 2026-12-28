package ganymedes01.etfuturum.client.hud;

import ganymedes01.etfuturum.entities.AirSupply;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

/**
 * Shows the bubbles until all of them are back, and an empty one in the place of each one that is gone.
 */
public final class AirBar {

	private static final ResourceLocation FULL = getSprite("air");
	private static final ResourceLocation BURSTING = getSprite("air_bursting");
	private static final ResourceLocation EMPTY = getSprite("air_empty");
	private static final int BUBBLES = 10;
	private static final int SIZE = 9;
	private static final int DISTANCE = 8;
	/** For how many ticks a bubble bursts. */
	private static final int BURST_TIME = 2;

	private AirBar() {
	}

	private static ResourceLocation getSprite(String name) {
		return new ResourceLocation("textures/gui/sprites/hud/" + name + ".png");
	}

	/**
	 * @return If the bar is there
	 */
	public static boolean draw(EntityPlayer player, boolean underWater, int right, int top, int ticks, Random rand) {
		int air = MathHelper.clamp_int(player.getAir(), 0, AirSupply.FULL);
		if (!underWater && air >= AirSupply.FULL) {
			return false;
		}
		int full = getBubbles(air - BURST_TIME);
		int bursting = getBubbles(air);
		int empty = BUBBLES - getBubbles(air + (air != 0 && underWater ? 1 : 0));
		for (int bubble = 1; bubble <= BUBBLES; bubble++) {
			int x = right - (bubble - 1) * DISTANCE - SIZE;
			if (bubble <= full) {
				draw(FULL, x, top);
			} else if (full != bursting && bubble == bursting && underWater) {
				draw(BURSTING, x, top);
			} else if (bubble > BUBBLES - empty) {
				draw(EMPTY, x, top + (empty == BUBBLES && ticks % 2 == 0 ? rand.nextInt(2) : 0));
			}
		}
		Minecraft.getMinecraft().getTextureManager().bindTexture(Gui.icons);
		return true;
	}

	private static int getBubbles(int air) {
		return MathHelper.ceiling_float_int((float) (air * BUBBLES) / AirSupply.FULL);
	}

	private static void draw(ResourceLocation sprite, int x, int y) {
		Minecraft.getMinecraft().getTextureManager().bindTexture(sprite);
		Gui.func_146110_a/*drawModalRectWithCustomSizedTexture*/(x, y, 0, 0, SIZE, SIZE, SIZE, SIZE);
	}
}
