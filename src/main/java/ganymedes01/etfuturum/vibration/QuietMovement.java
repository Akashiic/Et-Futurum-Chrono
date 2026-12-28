package ganymedes01.etfuturum.vibration;

import ganymedes01.etfuturum.entities.EntityAllay;
import ganymedes01.etfuturum.entities.EntityBee;
import ganymedes01.etfuturum.entities.EntityNewBoat;
import ganymedes01.etfuturum.entities.EntityParrot;
import ganymedes01.etfuturum.entities.EntityPhantom;
import ganymedes01.etfuturum.entities.EntityShulker;
import ganymedes01.etfuturum.entities.EntityVex;
import ganymedes01.etfuturum.entities.ModernMobs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.player.EntityPlayer;

/**
 * What can be heard by sculk sensors although the game has no steps for it.
 */
public final class QuietMovement {

	private static final int BEE_FLAP_TICKS = 2;
	private static final int VEX_FLAP_TICKS = 4;
	private static final int PHANTOM_FLAP_TICKS = 25;
	private static final int BAT_FLAP_TICKS = 10;

	private QuietMovement() {
	}

	/**
	 * Sneaking players have no steps in 1.7.10. Sculk doesn't hear them, but there is an advancement for not being heard.
	 */
	public static boolean isQuietWalker(Entity entity, boolean hasSteps) {
		if (entity instanceof EntityPlayer) {
			return entity.isSneaking();
		}
		if (hasSteps) {
			return false;
		}
		return entity instanceof EntityLiving ? !(entity instanceof EntityShulker) && ModernMobs.isKnown(entity)
				: entity instanceof EntityMinecart || entity instanceof EntityBoat || entity instanceof EntityNewBoat;
	}

	public static boolean canFlap(Entity entity) {
		return entity instanceof EntityChicken || entity instanceof EntityBat || entity instanceof EntityBee || entity instanceof EntityParrot
				|| entity instanceof EntityAllay || entity instanceof EntityVex || entity instanceof EntityPhantom;
	}

	/**
	 * @param hasFlownFar If it is time for the next flap of a bird
	 */
	public static boolean isFlapping(Entity entity, boolean hasFlownFar) {
		int ticks = entity.ticksExisted;
		if (entity instanceof EntityBat bat) {
			return !bat.getIsBatHanging() && ticks % BAT_FLAP_TICKS == 0;
		} else if (entity instanceof EntityBee) {
			return !entity.onGround && ticks % BEE_FLAP_TICKS == 0;
		} else if (entity instanceof EntityAllay) {
			return !entity.onGround;
		} else if (entity instanceof EntityVex) {
			return ticks % VEX_FLAP_TICKS == 0;
		} else if (entity instanceof EntityPhantom) {
			return (entity.getEntityId() * 3 + ticks) % PHANTOM_FLAP_TICKS == 0;
		}
		return hasFlownFar && (entity instanceof EntityChicken || entity instanceof EntityParrot);
	}
}
