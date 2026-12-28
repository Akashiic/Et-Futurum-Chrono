package ganymedes01.etfuturum.client.hud;

import com.google.common.collect.ImmutableSet;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.client.event.ClientChatReceivedEvent;

import java.util.Set;

/**
 * Shows the messages above the hotbar that 1.7.10 has in the chat.
 */
public class ActionBarMessages {

	private static final Set<String> KEYS = ImmutableSet.of("tile.bed.occupied", "tile.bed.noSleep", "tile.bed.notSafe", "message.etfuturum.bed_obstructed",
			"message.etfuturum.bed_too_far", "sleep.players_sleeping", "sleep.skipping_night", "build.tooHigh", "item.etfuturum.debug_stick.update");

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onMessage(ClientChatReceivedEvent event) {
		if (event.message instanceof ChatComponentTranslation && KEYS.contains(((ChatComponentTranslation) event.message).getKey())) {
			Minecraft.getMinecraft().ingameGUI.func_110326_a/*setRecordPlaying*/(event.message.getFormattedText(), false);
			event.setCanceled(true);
		}
	}
}
