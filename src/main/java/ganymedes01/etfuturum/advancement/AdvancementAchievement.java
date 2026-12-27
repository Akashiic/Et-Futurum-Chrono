package ganymedes01.etfuturum.advancement;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatisticsFile;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.AchievementEvent;

import java.util.Collections;

/**
 * An advancement of newer versions as an achievement. Unlike other achievements these don't need the one before them.
 */
final class AdvancementAchievement {

	final Achievement achievement;
	private final boolean isRoot;
	private final int experience;

	/**
	 * @param name   With the page, for example {@code nether.root}
	 * @param parent Null for the first one of a page
	 */
	AdvancementAchievement(String name, int column, int row, ItemStack icon, AdvancementAchievement parent, boolean isChallenge, int experience) {
		String id = "etfuturum." + name;
		achievement = new Achievement("achievement." + id, id, column, row, icon, parent == null ? null : parent.achievement);
		isRoot = parent == null;
		this.experience = experience;
		if (isRoot) {
			achievement.initIndependentStat();
		}
		if (isChallenge) {
			achievement.setSpecial();
		}
		achievement.registerStat();
	}

	boolean isMissing(EntityPlayerMP player) {
		return !player.func_147099_x/*getStatFile*/().hasAchievementUnlocked(achievement);
	}

	void award(EntityPlayer player) {
		if (!(player instanceof EntityPlayerMP) || player instanceof FakePlayer || ((EntityPlayerMP) player).playerNetServerHandler == null) {
			return;
		}
		EntityPlayerMP playerMP = (EntityPlayerMP) player;
		if (!isMissing(playerMP) || MinecraftForge.EVENT_BUS.post(new AchievementEvent(player, achievement))) {
			return;
		}
		StatisticsFile stats = playerMP.func_147099_x/*getStatFile*/();
		if (isRoot) {
			//Nobody gets told about this one. There is only a message if the value was 0 before, on the client as well.
			stats.func_150873_a/*unlockAchievement*/(player, achievement, -1);
			playerMP.playerNetServerHandler.sendPacket(new S37PacketStatistics(Collections.singletonMap(achievement, -1)));
		}
		//EntityPlayerMP.addStat would refuse it without the one before
		stats.func_150873_a/*unlockAchievement*/(player, achievement, 1);
		stats.func_150876_a/*sendStats*/(playerMP);
		if (experience > 0) {
			player.addExperience(experience);
		}
	}
}
