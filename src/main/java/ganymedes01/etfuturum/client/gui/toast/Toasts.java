package ganymedes01.etfuturum.client.gui.toast;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Shows up to five messages below each other, the others wait until there is space.
 */
public final class Toasts {

	public static final Toasts INSTANCE = new Toasts();

	private static final int SLOTS = 5;
	private static final float SLIDE_TIME = 600F;
	/** The hint about the inventory is still shown by the game, in the first place */
	private static final long HINT_TIMEOUT = 200L;
	/** In front of the open screen and its items */
	private static final float DEPTH = 500F;

	private final Slot[] slots = new Slot[SLOTS];
	private final Deque<Toast> waiting = new ArrayDeque<>();

	private Toasts() {
	}

	public void add(Toast toast) {
		waiting.add(toast);
	}

	/**
	 * @return If it is waiting or on the screen, and not leaving
	 */
	public boolean isShown(Toast toast) {
		for (Slot slot : slots) {
			if (slot != null && slot.toast == toast && !slot.isLeaving) {
				return true;
			}
		}
		return waiting.contains(toast);
	}

	@SubscribeEvent
	public void onRenderTick(TickEvent.RenderTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.thePlayer == null) {
			clear();
			return;
		}
		long time = Minecraft.getSystemTime();
		if (update(time) && !mc.gameSettings.hideGUI) {
			draw(mc, time);
		}
	}

	private void clear() {
		waiting.clear();
		for (int i = 0; i < SLOTS; i++) {
			slots[i] = null;
		}
	}

	/**
	 * @return If there is something to show
	 */
	private boolean update(long time) {
		boolean isAnyShown = false;
		boolean isAnyLeaving = false;
		boolean isAnyNew = false;
		for (int i = 0; i < SLOTS; i++) {
			Slot slot = slots[i];
			if (slot != null) {
				isAnyLeaving |= slot.update(time);
				if (slot.isGone(time)) {
					slots[i] = null;
				}
			}
			if (slots[i] == null && !waiting.isEmpty()) {
				slots[i] = new Slot(waiting.poll(), time);
				if (!isAnyNew) {
					playSound("in");
				}
				isAnyNew = true;
				slots[i].toast.onShown();
			}
			isAnyShown |= slots[i] != null;
		}
		if (isAnyLeaving) {
			playSound("out");
		}
		return isAnyShown;
	}

	private void draw(Minecraft mc, long time) {
		ScaledResolution resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
		int top = time - ModernGuis.achievementTime < HINT_TIMEOUT ? Toast.HEIGHT : 0;
		mc.entityRenderer.setupOverlayRendering();
		for (int i = 0; i < SLOTS; i++) {
			if (slots[i] == null) {
				continue;
			}
			GL11.glPushMatrix();
			GL11.glTranslatef(resolution.getScaledWidth() - Toast.WIDTH * slots[i].getVisiblePart(time), top + i * Toast.HEIGHT, DEPTH);
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glColor4f(1F, 1F, 1F, 1F);
			slots[i].toast.draw(mc, slots[i].getVisibleTime(time));
			GL11.glPopMatrix();
		}
	}

	static void playSound(String name) {
		Minecraft.getMinecraft().thePlayer.playSound(Reference.MCAssetVer + ":ui.toast." + name, 1F, 1F);
	}

	private static final class Slot {

		private final Toast toast;
		/** Of the movement in or out */
		private long startTime;
		private boolean isLeaving;

		private Slot(Toast toast, long time) {
			this.toast = toast;
			startTime = time;
		}

		/**
		 * @return If it has just begun to leave
		 */
		private boolean update(long time) {
			if (isLeaving || !toast.isDone(getVisibleTime(time))) {
				return false;
			}
			isLeaving = true;
			startTime = time;
			return true;
		}

		private long getVisibleTime(long time) {
			return isLeaving ? Toast.getDisplayTime() : Math.max(0L, time - startTime - (long) SLIDE_TIME);
		}

		private float getVisiblePart(long time) {
			float progress = Math.min(1F, (time - startTime) / SLIDE_TIME);
			return isLeaving ? 1F - progress * progress : progress * progress;
		}

		private boolean isGone(long time) {
			return isLeaving && time - startTime > SLIDE_TIME;
		}
	}
}
