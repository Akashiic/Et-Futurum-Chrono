package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.entities.MobConversion;
import ganymedes01.etfuturum.entities.ZombifiedPiglinMind;
import ganymedes01.etfuturum.gamerule.ModernGameRule;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.ZombieEvent;

import java.util.List;

/**
 * What happens to zombified piglins from outside.
 */
public class ZombifiedPiglinEventHandler {

	public static final ZombifiedPiglinEventHandler INSTANCE = new ZombifiedPiglinEventHandler();

	private static final double OLD_SPEED = 0.5D;
	private static final int FORGIVE_RANGE = 32;
	private static final int FORGIVE_HEIGHT = 10;

	private ZombifiedPiglinEventHandler() {
	}

	/**
	 * They are saved with their speed, which is too slow for how they walk without the option.
	 */
	@SubscribeEvent
	public void onJoinWorld(EntityJoinWorldEvent event) {
		if (!ConfigEntities.enableModernZombifiedPiglins && !event.world.isRemote && event.entity.getClass() == EntityPigZombie.class) {
			IAttributeInstance speed = ((EntityPigZombie) event.entity).getEntityAttribute(SharedMonsterAttributes.movementSpeed);
			if (speed.getBaseValue() == ZombifiedPiglinMind.SPEED) {
				speed.setBaseValue(OLD_SPEED);
			}
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	@SuppressWarnings("unchecked")
	public void onDeath(LivingDeathEvent event) {
		if (!ConfigEntities.enableModernZombifiedPiglins || event.entity.worldObj.isRemote || !(event.entity instanceof EntityPlayer player)
				|| !ModernGameRule.FORGIVE_DEAD_PLAYERS.isEnabled(player.worldObj)) {
			return;
		}
		for (EntityPigZombie mob : (List<EntityPigZombie>) player.worldObj.getEntitiesWithinAABB(EntityPigZombie.class, player.boundingBox.expand(FORGIVE_RANGE, FORGIVE_HEIGHT, FORGIVE_RANGE))) {
			ZombifiedPiglinMind mind = ZombifiedPiglinMind.get(mob);
			if (mind != null) {
				mind.onDeathOf(player);
			}
		}
	}

	/**
	 * Pigs keep their name and age. In peaceful it only burns them.
	 */
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onLightning(EntityStruckByLightningEvent event) {
		World world = event.entity.worldObj;
		if (!ConfigEntities.enableModernZombifiedPiglins || world.isRemote || event.entity.getClass() != EntityPig.class || event.entity.isDead) {
			return;
		}
		event.setCanceled(true);
		if (world.difficultySetting == EnumDifficulty.PEACEFUL) {
			event.entity.attackEntityFrom(DamageSource.inFire, 5);
			event.entity.setFire(8);
			return;
		}
		EntityPig pig = (EntityPig) event.entity;
		EntityPigZombie mob = new EntityPigZombie(world);
		if (pig.isChild()) {
			mob.setChild(true);
		}
		if (MobConversion.convert(pig, mob, null)) {
			mob.setCurrentItemOrArmor(0, ZombifiedPiglinMind.getRandomWeapon(mob.getRNG()));
			mob.func_110163_bv/*enablePersistence*/();
		}
	}

	/**
	 * They call each other, not zombies.
	 */
	@SubscribeEvent
	public void onSummonAid(ZombieEvent.SummonAidEvent event) {
		if (event.getResult() != Event.Result.DEFAULT || !(event.getSummoner() instanceof EntityPigZombie mob) || ZombifiedPiglinMind.get(mob) == null) {
			return;
		}
		if (event.attacker != null && event.world.difficultySetting == EnumDifficulty.HARD && event.world.rand.nextFloat() < event.summonChance) {
			event.customSummonedAid = new EntityPigZombie(event.world);
			event.setResult(Event.Result.ALLOW);
		} else {
			event.setResult(Event.Result.DENY);
		}
	}
}
