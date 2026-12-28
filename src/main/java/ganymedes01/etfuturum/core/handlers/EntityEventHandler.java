package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModItems;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.configuration.configs.ConfigFunctions;
import ganymedes01.etfuturum.core.utils.SkinOptions;
import ganymedes01.etfuturum.entities.dragon.DragonBrain;
import ganymedes01.etfuturum.storage.EtFuturumPlayer;
import ganymedes01.etfuturum.world.end.fight.EndDragonFight;
import ganymedes01.etfuturum.world.end.gen.WorldGenEndGateway;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldProviderEnd;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.UUID;

public final class EntityEventHandler {
	public static final EntityEventHandler INSTANCE = new EntityEventHandler();

	private EntityEventHandler() {
		// NO-OP
	}

	@SubscribeEvent
	public void onEntityConstruct(EntityEvent.EntityConstructing event) {
		if (event.entity instanceof EntityPlayer) {
			EtFuturumPlayer.register(((EntityPlayer) event.entity));
		}
	}

	@SubscribeEvent
	public void onPlayerClone(PlayerEvent.Clone event) {
		EtFuturumPlayer.clone(event.original, event.entityPlayer);
		SkinOptions.copy(event.original, event.entityPlayer);
		if (event.wasDeath) {
			EtFuturumPlayer.get(event.entityPlayer).setTimeSinceRest(0);
		}
	}

	@SubscribeEvent
	public void onZombieDeath(LivingDeathEvent event) {
		if (!ConfigBlocksItems.enableLavaChicken) return;
		if (!(event.entity instanceof EntityZombie zombie)) return;
        if (zombie.worldObj.isRemote) return;
		if (!zombie.isChild()) return;
		if (!(zombie.ridingEntity instanceof EntityChicken)) return;
		var source = event.source;
		boolean validKiller = false;
		if (source.getEntity() instanceof EntityPlayer) {
			validKiller = true;
		} else if (source.getEntity() instanceof EntityWolf wolf) {
            if (wolf.isTamed()) validKiller = true;
		}
		if (!validKiller) return;
		EntityItem drop = new EntityItem(
				zombie.worldObj,
				zombie.posX,
				zombie.posY,
				zombie.posZ,
				ModItems.LAVA_CHICKEN_RECORD.newItemStack()
		);
		drop.delayBeforeCanPickup = 10;
		zombie.worldObj.spawnEntityInWorld(drop);
	}

	/** Also while its phases are turned off, so that what is saved doesn't get lost. */
	@SubscribeEvent
	public void onDragonConstructing(EntityEvent.EntityConstructing event) {
		if (event.entity instanceof EntityDragon dragon && DragonBrain.canHave(dragon)) {
			DragonBrain.register(dragon);
		}
	}

	@SubscribeEvent
	public void onDragonNearUnloadedChunks(EntityEvent.CanUpdate event) {
		if (event.entity instanceof EntityDragon dragon && !dragon.worldObj.isRemote && !dragon.worldObj.playerEntities.isEmpty()) {
			DragonBrain brain = DragonBrain.get(dragon);
			if (brain != null && brain.loadChunks()) {
				event.canUpdate = true;
			}
		}
	}

	@SubscribeEvent
	public void onDragonDeath(LivingDeathEvent event) {
		if (ModBlocks.END_GATEWAY.isEnabled() && event.entity instanceof EntityDragon && !event.entity.worldObj.isRemote && event.entity.worldObj.provider instanceof WorldProviderEnd
				&& !EndDragonFight.isActive(event.entity.worldObj)) {
			WorldGenEndGateway.generateNextInRing(event.entity.worldObj);
		}
	}

	@SubscribeEvent
	public void onGhastDeath(LivingDeathEvent event) {
		if (!ConfigBlocksItems.enableTears) return;
		if (!(event.entity instanceof EntityGhast ghast)) return;
		if (ghast.worldObj.isRemote) return;
		var source = event.source;
		if ("fireball".equals(source.getDamageType()) && source.getEntity() instanceof EntityPlayer) {
			EntityItem drop = new EntityItem(
					ghast.worldObj,
					ghast.posX,
					ghast.posY,
					ghast.posZ,
					ModItems.TEARS_RECORD.newItemStack()
			);
			drop.delayBeforeCanPickup = 10;
			ghast.worldObj.spawnEntityInWorld(drop);
		}
	}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void announcePetDeath(LivingDeathEvent event) {
        if (!ConfigFunctions.petDeathMessages) return;
        if (event.isCanceled() || event.entity.worldObj.isRemote) return;

        String ownerUUID;
        if (event.entityLiving instanceof IEntityOwnable ownable) {
            ownerUUID = ownable.func_152113_b();
        } else if (event.entityLiving instanceof EntityHorse horse) {
            // Horses don't implement IEntityOwnable for some reason
            ownerUUID = horse.func_152119_ch();
        } else {
            return;
        }

        if (ownerUUID.isEmpty()) return;

        UUID uuid;
        try {
            uuid = UUID.fromString(ownerUUID);
        } catch (IllegalArgumentException e) {
            return;
        }

        for (EntityPlayerMP player : MinecraftServer.getServer().getConfigurationManager().playerEntityList) {
            if (uuid.equals(player.getPersistentID())) {
                // func_110142_aN = getCombatTracker
                // func_151521_b  = generateDeathMessage
                player.addChatMessage(event.entityLiving.func_110142_aN().func_151521_b());
                break;
            }
        }
    }
}
