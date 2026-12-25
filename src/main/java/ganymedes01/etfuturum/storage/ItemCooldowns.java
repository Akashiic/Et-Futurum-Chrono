package ganymedes01.etfuturum.storage;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.network.ItemCooldownMessage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraftforge.common.util.FakePlayer;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Items that a player can't use for some time. They are not saved.
 */
public final class ItemCooldowns {

	private final Map<Item, Cooldown> cooldowns = new IdentityHashMap<>();

	/**
	 * On the server this also tells the client.
	 */
	public static void start(EntityPlayer player, Item item, int ticks) {
		long time = player.worldObj.getTotalWorldTime();
		EtFuturumPlayer.get(player).getCooldowns().cooldowns.put(item, new Cooldown(time, ticks));
		if (player instanceof EntityPlayerMP playerMP && !(player instanceof FakePlayer) && playerMP.playerNetServerHandler != null) {
			IMessage message = new ItemCooldownMessage(Item.getIdFromItem(item), ticks);
			EtFuturum.networkWrapper.sendTo(message, playerMP);
		}
	}

	public static boolean isActive(EntityPlayer player, Item item) {
		return getRemaining(player, item, 0) > 0;
	}

	/**
	 * @return From 1 at the start to 0 at the end
	 */
	public static float getRemaining(EntityPlayer player, Item item, float partialTicks) {
		Map<Item, Cooldown> cooldowns = EtFuturumPlayer.get(player).getCooldowns().cooldowns;
		if (cooldowns.isEmpty()) {
			return 0;
		}
		Cooldown cooldown = cooldowns.get(item);
		if (cooldown == null) {
			return 0;
		}
		float passed = player.worldObj.getTotalWorldTime() - cooldown.start + partialTicks;
		//A time before the start comes from another world, a client can be a second behind
		if (passed >= cooldown.duration || passed < -20) {
			cooldowns.remove(item);
			return 0;
		}
		return Math.min(1 - passed / cooldown.duration, 1);
	}

	private static final class Cooldown {

		private final long start;
		private final int duration;

		private Cooldown(long start, int duration) {
			this.start = start;
			this.duration = duration;
		}
	}
}
