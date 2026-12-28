package ganymedes01.etfuturum.client.chat;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.client.gui.modern.IPlayerMessage;
import ganymedes01.etfuturum.client.gui.modern.ModernGuis;
import ganymedes01.etfuturum.client.options.ModernOption;
import ganymedes01.etfuturum.client.options.TextBackground;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * What players write waits here if there should be some time between the messages. A line below the chat says how many there are.
 */
public final class ChatQueue {

	private static final int TICK_TIME = 50;
	private static final int DELAY_UNIT = 100;
	private static final int LEFT = -2;
	private static final int RIGHT = 4;

	private static final Deque<IChatComponent> MESSAGES = new ArrayDeque<>();
	/** When a message was shown */
	private static long lastTime;

	private ChatQueue() {
	}

	public static void register() {
		FMLCommonHandler.instance().bus().register(new ChatQueue());
	}

	/**
	 * @return If it has to wait
	 */
	public static boolean add(IChatComponent message) {
		if (!ModernGuis.areActive() || !ModernOption.CHAT_DELAY.isOn() || !IPlayerMessage.isFromPlayer(message)) {
			return false;
		}
		MESSAGES.add(message);
		return true;
	}

	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.START || MESSAGES.isEmpty()) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.theWorld == null) {
			MESSAGES.clear();
		} else if (mc.isGamePaused()) {
			lastTime += TICK_TIME;
		} else if (!ModernOption.CHAT_DELAY.isOn()) {
			while (!MESSAGES.isEmpty()) {
				showNext();
			}
		} else if (Minecraft.getSystemTime() >= lastTime + ModernOption.CHAT_DELAY.get() * DELAY_UNIT) {
			showNext();
		}
	}

	private static void showNext() {
		Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(MESSAGES.remove());
		lastTime = Minecraft.getSystemTime();
	}

	private static String getText() {
		return I18n.format("chat.queue", MESSAGES.size());
	}

	/**
	 * @param width Of the chat
	 */
	public static void draw(int width) {
		if (MESSAGES.isEmpty()) {
			return;
		}
		Gui.drawRect(LEFT, 0, width + RIGHT, ChatLayout.LINE_HEIGHT, TextBackground.getChatColor(1F));
		GL11.glEnable(GL11.GL_BLEND);
		int alpha = (int) (0.5F * ChatLayout.getTextOpacity() * 255F);
		Minecraft.getMinecraft().fontRenderer.drawStringWithShadow(getText(), 0, 1, alpha << 24 | 0xFFFFFF);
		GL11.glColor4f(1F, 1F, 1F, 1F);
	}

	/**
	 * @param screenHeight Like the position, in the units of the screens
	 */
	public static boolean isAt(int x, int y, int screenHeight) {
		if (MESSAGES.isEmpty()) {
			return false;
		}
		Minecraft mc = Minecraft.getMinecraft();
		GuiNewChat chat = mc.ingameGUI.getChatGUI();
		float scale = chat.func_146244_h/*getChatScale*/();
		int chatX = MathHelper.floor_float(x / scale) - ChatLayout.TEXT_X;
		int chatY = MathHelper.floor_float((y - screenHeight + ChatLayout.BOTTOM) / scale);
		return chatX >= 0 && chatX < mc.fontRenderer.getStringWidth(getText()) && chatY >= 0 && chatY < ChatLayout.LINE_HEIGHT;
	}

	/**
	 * @return If there was a message to show
	 */
	public static boolean press(int x, int y, int screenHeight) {
		if (!isAt(x, y, screenHeight)) {
			return false;
		}
		showNext();
		return true;
	}
}
