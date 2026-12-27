package ganymedes01.etfuturum.api.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.List;

/**
 * Players have summoned the Ender dragon with End crystals. Only on the server.
 */
public class DragonSummonedEvent extends Event {

	public final EntityDragon dragon;
	/** Those who fight it, up to 192 blocks around the middle of the End. */
	public final List<EntityPlayerMP> players;

	public DragonSummonedEvent(EntityDragon dragon, List<EntityPlayerMP> players) {
		this.dragon = dragon;
		this.players = players;
	}
}
