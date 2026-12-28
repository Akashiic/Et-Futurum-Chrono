package ganymedes01.etfuturum.client.options;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import java.util.regex.Pattern;

/**
 * Takes the lines about where the player is out of the debug screen.
 */
public final class ReducedDebugInfo {

	/** The position, the direction, the chunk with its biome and light, and the height of the ground */
	private static final Pattern PLACE = Pattern.compile("(x|y|z|f|lc|ws): .*");

	private ReducedDebugInfo() {
	}

	public static void register() {
		MinecraftForge.EVENT_BUS.register(new ReducedDebugInfo());
	}

	@SubscribeEvent
	public void onDrawText(RenderGameOverlayEvent.Text event) {
		if (ModernOption.REDUCED_DEBUG_INFO.isOn()) {
			event.left.removeIf(line -> line != null && PLACE.matcher(line).matches());
		}
	}
}
