package ganymedes01.etfuturum.world.end.fight;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.stats.AchievementList;

import java.util.ArrayList;
import java.util.List;

/**
 * Players who have seen the credits go home without them the next time.
 */
public final class EndCredits {

	private static final String TAG = "EtFuturumSeenCredits";

	private static final List<EntityPlayerMP> LEAVING = new ArrayList<>();

	private EndCredits() {
	}

	/**
	 * @return If the player goes home soon, instead of now with the credits
	 */
	public static boolean skip(EntityPlayerMP player) {
		NBTTagCompound data = player.getEntityData();
		if (!data.hasKey(EntityPlayer.PERSISTED_NBT_TAG)) {
			data.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
		}
		NBTTagCompound persisted = data.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
		if (!persisted.getBoolean(TAG)) {
			persisted.setBoolean(TAG, true);
			return false;
		}
		if (!LEAVING.contains(player)) {
			LEAVING.add(player);
		}
		return true;
	}

	/**
	 * Not while players move, as each of them gets replaced by a new one.
	 */
	static void tick() {
		if (LEAVING.isEmpty()) {
			return;
		}
		List<EntityPlayerMP> players = new ArrayList<>(LEAVING);
		LEAVING.clear();
		for (EntityPlayerMP player : players) {
			if (player.isEntityAlive() && player.dimension == 1 && player.playerNetServerHandler.playerEntity == player
					&& player.playerNetServerHandler.func_147362_b/*getNetworkManager*/().isChannelOpen()) {
				// The same as if the client had closed the credits
				player.triggerAchievement(AchievementList.theEnd2);
				player.worldObj.removeEntity(player);
				player.playerConqueredTheEnd = true;
				player.playerNetServerHandler.processClientStatus(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
			}
		}
	}
}
