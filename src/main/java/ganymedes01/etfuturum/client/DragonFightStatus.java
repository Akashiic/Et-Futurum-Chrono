package ganymedes01.etfuturum.client;

import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

/**
 * If the player is in a fight against the dragon, which has its own fog and music, and a bar that can be seen no matter where the dragon is.
 */
public final class DragonFightStatus {

	public static final DragonFightStatus INSTANCE = new DragonFightStatus();

	private static final int SEARCH_INTERVAL = 10;
	/** In frames. What another boss shows is left alone until it has less than this left. */
	private static final int BAR_TIME = 50;

	/** What the server said, null as long as it said nothing. Set by the network thread. */
	private volatile Status status;
	private World world;
	private int ticks;
	private boolean hasOtherDragon;
	private boolean isActive;
	/** What the bar said last, null if there was none */
	private String title;

	private DragonFightStatus() {
	}

	/**
	 * @param health From 0 to 1
	 * @param name   Empty if the dragon has no name of its own
	 */
	public void update(boolean isFighting, float health, String name) {
		status = new Status(isFighting, health, name);
	}

	public boolean isActive() {
		return isActive;
	}

	public void tick(World newWorld) {
		if (newWorld != world) {
			world = newWorld;
			status = null;
			ticks = 0;
			title = null;
		}
		if (!EndAmbience.isEnd(world)) {
			isActive = false;
			return;
		}
		Status current = status;
		if (ticks++ % SEARCH_INTERVAL == 0) {
			hasOtherDragon = hasOtherDragon(current != null);
		}
		boolean isFighting = current != null && current.isFighting;
		isActive = isFighting || hasOtherDragon;
		if (isFighting) {
			showBar(current);
		} else if (title != null) {
			if (title.equals(BossStatus.bossName)) {
				BossStatus.statusBarTime = 0;
			}
			title = null;
		}
	}

	/**
	 * The server only knows about the dragon of its fight. Those of other mods count as soon as they are there, like any dragon if the server has no fight.
	 */
	private boolean hasOtherDragon(boolean hasFight) {
		for (Object entity : world.loadedEntityList) {
			if (entity instanceof EntityDragon dragon && !dragon.isDead && !(hasFight && DragonBrain.canHave(dragon))) {
				return true;
			}
		}
		return false;
	}

	private void showBar(Status current) {
		//The renderer of the dragon has it like this too
		title = new ChatComponentText(current.name.isEmpty() ? StatCollector.translateToLocal("entity.EnderDragon.name") : current.name).getFormattedText();
		if (BossStatus.statusBarTime < BAR_TIME || title.equals(BossStatus.bossName)) {
			BossStatus.bossName = title;
			BossStatus.healthScale = current.health;
			BossStatus.statusBarTime = Math.max(BossStatus.statusBarTime, BAR_TIME * 2);
		}
	}

	private static final class Status {

		private final boolean isFighting;
		private final float health;
		private final String name;

		private Status(boolean isFighting, float health, String name) {
			this.isFighting = isFighting;
			this.health = health;
			this.name = name;
		}
	}
}
