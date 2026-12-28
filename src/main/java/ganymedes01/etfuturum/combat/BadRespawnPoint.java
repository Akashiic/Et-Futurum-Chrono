package ganymedes01.etfuturum.combat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;

/**
 * The explosion of a bed or a respawn anchor in a wrong dimension.
 */
public final class BadRespawnPoint extends DamageSource {

	private static final String ISSUE = "MCPE-28723";

	private static final DamageSource INSTANCE = new BadRespawnPoint().setDifficultyScaled().setExplosion();

	private static boolean isExploding;

	private BadRespawnPoint() {
		super("badRespawnPoint");
	}

	public static void explode(Runnable explosion) {
		isExploding = true;
		try {
			explosion.run();
		} finally {
			isExploding = false;
		}
	}

	/**
	 * @return The source of the damage if such an explosion happens now, or null
	 */
	public static DamageSource getCurrent() {
		return isExploding ? INSTANCE : null;
	}

	@Override
	public IChatComponent func_151519_b/*getDeathMessage*/(EntityLivingBase victim) {
		String key = "death.attack." + damageType;
		IChatComponent link = new ChatComponentText("[").appendSibling(new ChatComponentTranslation(key + ".link")).appendText("]");
		link.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://bugs.mojang.com/browse/" + ISSUE));
		link.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(ISSUE)));
		return new ChatComponentTranslation(key + ".message", victim.func_145748_c_(), link);
	}
}
