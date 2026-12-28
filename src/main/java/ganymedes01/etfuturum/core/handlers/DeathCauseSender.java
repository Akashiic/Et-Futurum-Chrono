package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.DeathCauseMessage;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.IChatComponent;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * Newer versions say why the player died in the screen of the deaths, and not only in the chat.
 */
public final class DeathCauseSender {

	public static final DeathCauseSender INSTANCE = new DeathCauseSender();

	private static final int MAX_LENGTH = 16384;

	private DeathCauseSender() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onDeath(LivingDeathEvent event) {
		if (event.entityLiving instanceof EntityPlayerMP player && !(player instanceof FakePlayer) && player.playerNetServerHandler != null) {
			String cause = "";
			if (player.worldObj.getGameRules().getGameRuleBooleanValue("showDeathMessages")) {
				cause = IChatComponent.Serializer.func_150696_a(player.func_110142_aN/*getCombatTracker*/().func_151521_b/*getDeathMessage*/());
			}
			EtFuturum.networkWrapper.sendTo(new DeathCauseMessage(cause.length() > MAX_LENGTH ? "" : cause), player);
		}
	}
}
