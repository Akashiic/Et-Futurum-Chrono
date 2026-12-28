package ganymedes01.etfuturum.advancement;

import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatFileWriter;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/**
 * What achievements don't know about themselves if they are advancements of newer versions. Works with all achievements.
 */
public final class Advancements {

	private static final Map<StatBase, AdvancementAchievement> ALL = new IdentityHashMap<>();
	/** The ones of vanilla, which have others in their place in newer versions */
	private static final Set<StatBase> VANILLA = Collections.newSetFromMap(new IdentityHashMap<>());

	private Advancements() {
	}

	static void add(AdvancementAchievement advancement) {
		ALL.put(advancement.achievement, advancement);
	}

	/**
	 * @return If it is one of newer versions
	 */
	public static boolean isModern(StatBase achievement) {
		return ALL.containsKey(achievement);
	}

	public static AdvancementFrame getFrame(Achievement achievement) {
		AdvancementAchievement advancement = ALL.get(achievement);
		return advancement != null ? advancement.frame : achievement.getSpecial() ? AdvancementFrame.CHALLENGE : AdvancementFrame.TASK;
	}

	/**
	 * @return If players only see it once they have it
	 */
	public static boolean isHidden(Achievement achievement) {
		AdvancementAchievement advancement = ALL.get(achievement);
		return advancement != null && advancement.isHidden;
	}

	/**
	 * @return How many steps the player has done
	 */
	public static int getDone(Achievement achievement, StatFileWriter stats) {
		AdvancementAchievement advancement = ALL.get(achievement);
		return advancement == null ? 0 : advancement.getDone(stats);
	}

	/**
	 * @return 0 if it has only one step, or if the player hasn't done any
	 */
	public static int getSteps(Achievement achievement, StatFileWriter stats) {
		AdvancementAchievement advancement = ALL.get(achievement);
		return advancement == null ? 0 : advancement.getSteps(stats);
	}

	/**
	 * Players still get them, because other mods can need that, but there are no messages.
	 *
	 * @return If it is an achievement of vanilla that isn't in newer versions
	 */
	public static synchronized boolean isReplaced(StatBase achievement) {
		if (!ConfigFunctions.enableModernAdvancements) {
			return false;
		}
		if (VANILLA.isEmpty()) {
			for (Field field : AchievementList.class.getFields()) {
				if (field.getType() == Achievement.class) {
					try {
						VANILLA.add((StatBase) field.get(null));
					} catch (IllegalAccessException e) {
						throw new IllegalStateException(e); //They are all public
					}
				}
			}
		}
		return VANILLA.contains(achievement);
	}
}
