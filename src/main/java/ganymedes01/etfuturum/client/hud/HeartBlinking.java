package ganymedes01.etfuturum.client.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

/**
 * The hearts blink when some of them are lost or come back, and show for a second how many there were before.
 */
public final class HeartBlinking {

	private static final int HURT_TIME = 20;
	private static final int HEAL_TIME = 10;
	private static final int BLINK_TIME = 3;
	private static final int SHOW_TIME = 20;

	private static int ticks;
	private static int blinkEnd;
	private static int lastChange;
	private static int lastHealth;
	private static int shownHealth;

	private HeartBlinking() {
	}

	public static void tick() {
		ticks++;
		EntityPlayer player = Minecraft.getMinecraft().thePlayer;
		if (player == null) {
			return;
		}
		int health = MathHelper.ceiling_float_int(player.getHealth());
		if (health != lastHealth && player.hurtResistantTime > 0) {
			blinkEnd = ticks + (health < lastHealth ? HURT_TIME : HEAL_TIME);
			lastChange = ticks;
		}
		if (ticks - lastChange > SHOW_TIME) {
			shownHealth = health;
			lastChange = ticks;
		}
		lastHealth = health;
	}

	public static boolean areWhite() {
		return blinkEnd > ticks && (blinkEnd - ticks) / BLINK_TIME % 2 == 1;
	}

	/**
	 * @return What the player had before the last changes
	 */
	public static int getShownHealth() {
		return shownHealth;
	}
}
