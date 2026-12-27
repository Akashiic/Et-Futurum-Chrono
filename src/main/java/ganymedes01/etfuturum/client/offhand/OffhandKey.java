package ganymedes01.etfuturum.client.offhand;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.OffhandSwapMessage;
import ganymedes01.etfuturum.offhand.Offhand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Swaps what is in the hands, or a slot of a screen with the off hand.
 */
@SideOnly(Side.CLIENT)
public final class OffhandKey {

	public static final OffhandKey INSTANCE = new OffhandKey();

	/** Mouse buttons have negative key codes. */
	private static final int FIRST_MOUSE_BUTTON = -100;

	private final KeyBinding key = new KeyBinding("key.etfuturum.swapOffhand", Keyboard.KEY_F, "key.categories.inventory");

	private OffhandKey() {
	}

	public void register() {
		ClientRegistry.registerKeyBinding(key);
	}

	/**
	 * @return If the key is this one, also if another key binding has the same
	 */
	public boolean is(int keyCode) {
		return keyCode != Keyboard.KEY_NONE && keyCode == key.getKeyCode();
	}

	@SubscribeEvent
	public void onKey(InputEvent.KeyInputEvent event) {
		if (Keyboard.getEventKeyState() && !Keyboard.isRepeatEvent()) {
			press(Keyboard.getEventKey());
		}
	}

	@SubscribeEvent
	public void onMouse(InputEvent.MouseInputEvent event) {
		if (Mouse.getEventButtonState()) {
			press(Mouse.getEventButton() + FIRST_MOUSE_BUTTON);
		}
	}

	private void press(int keyCode) {
		Minecraft mc = Minecraft.getMinecraft();
		if (is(keyCode) && mc.currentScreen == null && Offhand.isAvailable(mc.thePlayer)) {
			OffhandRefill.INSTANCE.pause();
			mc.thePlayer.clearItemInUse();
			EtFuturum.networkWrapper.sendToServer(new OffhandSwapMessage());
		}
	}
}
