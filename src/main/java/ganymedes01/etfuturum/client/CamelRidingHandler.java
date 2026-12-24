package ganymedes01.etfuturum.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityCamel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import org.lwjgl.opengl.GL11;

/**
 * What the game doesn't do for a player on a camel.
 */
public class CamelRidingHandler {

	private static final int START_SPRINTING = 4;
	private static final int STOP_SPRINTING = 5;
	private static final int BAR_WIDTH = 182;
	private static final int BAR_HEIGHT = 5;
	private static final int BAR_DISTANCE = 29;
	/** The background of the boss bar, newer versions had it here before they got a sprite for each bar. */
	private static final int COOLDOWN_BAR_Y = 74;

	private boolean toldSprinting;

	/**
	 * Players don't tell the server about sprinting as long as they ride something.
	 */
	@SubscribeEvent
	public void onClientTick(TickEvent.ClientTickEvent event) {
		EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		if (player == null) {
			toldSprinting = false;
			return;
		}
		boolean sprinting = player.isSprinting() && player.ridingEntity instanceof EntityCamel;
		if (sprinting != toldSprinting) {
			toldSprinting = sprinting;
			if (!sprinting && player.isSprinting()) {
				//It got off and still sprints
				return;
			}
			player.sendQueue.addToSendQueue(new C0BPacketEntityAction(player, sprinting ? START_SPRINTING : STOP_SPRINTING));
		}
	}

	@SubscribeEvent
	public void onRenderJumpBar(RenderGameOverlayEvent.Pre event) {
		Minecraft minecraft = Minecraft.getMinecraft();
		if (event.type != RenderGameOverlayEvent.ElementType.JUMPBAR || !(minecraft.thePlayer.ridingEntity instanceof EntityCamel camel) || camel.getDashCooldown() <= 0) {
			return;
		}
		event.setCanceled(true);
		minecraft.getTextureManager().bindTexture(Gui.icons);
		GL11.glColor4f(1, 1, 1, 1);
		minecraft.ingameGUI.drawTexturedModalRect((event.resolution.getScaledWidth() - BAR_WIDTH) / 2, event.resolution.getScaledHeight() - BAR_DISTANCE, 0, COOLDOWN_BAR_Y, BAR_WIDTH, BAR_HEIGHT);
	}
}
