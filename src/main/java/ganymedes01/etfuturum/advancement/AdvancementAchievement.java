package ganymedes01.etfuturum.advancement;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.AchievementEvent;

import java.util.Collections;

/**
 * An advancement of newer versions as an achievement. Unlike other achievements these don't need the one before them.
 */
final class AdvancementAchievement {

	private static final int PROGRESS_UNIT = 1000;

	final Achievement achievement;
	final AdvancementFrame frame;
	final boolean isHidden;
	private final boolean isRoot;
	private final int experience;
	/** How much of it is done, null if it has only one step. The value also tells how much there is to do, because the client can't know it. */
	private final StatBase progress;

	/**
	 * @param name     With the page, for example {@code nether.root}
	 * @param parent   Null for the first one of a page
	 * @param isHidden If nobody can see it before getting it
	 * @param hasSteps If there is progress to show
	 */
	AdvancementAchievement(String name, int column, int row, ItemStack icon, AdvancementAchievement parent, AdvancementFrame frame, boolean isHidden, boolean hasSteps, int experience) {
		String id = "etfuturum." + name;
		achievement = new Achievement("achievement." + id, id, column, row, icon, parent == null ? null : parent.achievement);
		isRoot = parent == null;
		this.frame = frame;
		this.isHidden = isHidden;
		this.experience = experience;
		if (isRoot) {
			achievement.initIndependentStat();
		}
		if (frame == AdvancementFrame.CHALLENGE) {
			achievement.setSpecial();
		}
		achievement.registerStat();
		progress = hasSteps ? new StatBase("etfuturum.progress." + name, new ChatComponentTranslation(achievement.statId)).initIndependentStat().registerStat() : null;
		Advancements.add(this);
	}

	int getDone(StatFileWriter stats) {
		return progress == null ? 0 : stats.writeStat(progress) / PROGRESS_UNIT;
	}

	int getSteps(StatFileWriter stats) {
		return progress == null ? 0 : stats.writeStat(progress) % PROGRESS_UNIT;
	}

	/**
	 * Also gives it to the player if all is done.
	 */
	void setProgress(EntityPlayer player, int done, int steps) {
		if (!canGetAdvancements(player)) {
			return;
		}
		EntityPlayerMP playerMP = (EntityPlayerMP) player;
		StatisticsFile stats = playerMP.func_147099_x/*getStatFile*/();
		int value = done * PROGRESS_UNIT + steps;
		if (progress != null && stats.writeStat(progress) != value) {
			stats.func_150873_a/*unlockAchievement*/(player, progress, value);
			playerMP.playerNetServerHandler.sendPacket(new S37PacketStatistics(Collections.singletonMap(progress, value)));
		}
		if (done >= steps) {
			award(player);
		}
	}

	private static boolean canGetAdvancements(EntityPlayer player) {
		return player instanceof EntityPlayerMP playerMP && !(player instanceof FakePlayer) && playerMP.playerNetServerHandler != null;
	}

	boolean isMissing(EntityPlayerMP player) {
		return !player.func_147099_x/*getStatFile*/().hasAchievementUnlocked(achievement);
	}

	void award(EntityPlayer player) {
		if (!canGetAdvancements(player)) {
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
