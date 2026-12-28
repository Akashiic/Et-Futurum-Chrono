package ganymedes01.etfuturum.entities;

import com.google.common.collect.ImmutableSet;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Set;

/**
 * What makes mobs run. In vanilla only attackers and burning do.
 */
public final class PanicCauses {

	public static final PanicCauses INSTANCE = new PanicCauses();

	private static final int MEMORY = 40;
	private static final int LONG_MEMORY = 110;
	private static final Set<Class<? extends EntityCreature>> LONG_REMEMBERING = ImmutableSet.of(EntityAllay.class, EntityCamel.class, EntityCamelHusk.class, EntityCopperGolem.class, EntityFrog.class,
			EntityGoat.class, EntityHappyGhast.class, EntityNautilus.class, EntitySniffer.class);
	private static final Set<String> ENVIRONMENT = ImmutableSet.of("inFire", "onFire", "lava", "cactus", "hotFloor", "sulfurCubeHot", "etfuturum.freeze", "lightningBolt");
	private static final String WITHER = "wither";
	private static final String THORNS = "thorns";

	private PanicCauses() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onHurt(LivingHurtEvent event) {
		if (!(event.entity instanceof IPanicMemory) || event.entity.worldObj.isRemote) {
			return;
		}
		boolean isEnvironment = ENVIRONMENT.contains(event.source.damageType);
		if (isEnvironment || isAttack(event.source)) {
			((IPanicMemory) event.entity).etfuturum$rememberDanger(isEnvironment);
		}
	}

	private static boolean isAttack(DamageSource source) {
		return !source.damageType.equals(THORNS)
				&& (source.getEntity() != null || source.isMagicDamage() || source.isExplosion() || source.isProjectile() || source.damageType.equals(WITHER));
	}

	/**
	 * @return How many ticks a mob runs from an attacker
	 */
	public static int getMemory(EntityCreature mob) {
		return LONG_REMEMBERING.contains(mob.getClass()) ? LONG_MEMORY : MEMORY;
	}

	/**
	 * @return If something hurt the mob a moment ago that it runs from
	 */
	public static boolean isAlarmed(EntityCreature mob) {
		return mob.isBurning() || mob instanceof IPanicMemory && ((IPanicMemory) mob).etfuturum$remembersDanger(getMemory(mob), false);
	}

	/**
	 * For mobs that defend themselves.
	 */
	public static boolean isInDangerousPlace(EntityCreature mob) {
		return mob.isBurning() || mob instanceof IPanicMemory && ((IPanicMemory) mob).etfuturum$remembersDanger(getMemory(mob), true);
	}
}
