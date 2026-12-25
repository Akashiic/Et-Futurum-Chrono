package ganymedes01.etfuturum.gamerule;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.blocks.BlockPowderSnow;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;

public class GameRuleEventHandler {

	public static final GameRuleEventHandler INSTANCE = new GameRuleEventHandler();

	private GameRuleEventHandler() {
	}

	@SubscribeEvent
	public void onWorldLoad(WorldEvent.Load event) {
		if (!event.world.isRemote) {
			ModernGameRule.registerAll(event.world);
		}
	}

	@SubscribeEvent
	public void onAttack(LivingAttackEvent event) {
		if (event.entity.worldObj.isRemote || !(event.entity instanceof EntityPlayer)) {
			return;
		}
		ModernGameRule rule = getRule(event.source, event.entity);
		if (rule != null && !rule.isEnabled(event.entity.worldObj)) {
			event.setCanceled(true);
		}
	}

	private static ModernGameRule getRule(DamageSource source, Object player) {
		if (source.getEntity() instanceof EntityPlayer && source.getEntity() != player) {
			return ModernGameRule.PVP;
		}
		if (source == DamageSource.drown) {
			return ModernGameRule.DROWNING_DAMAGE;
		}
		if (source == BlockPowderSnow.FREEZE) {
			return ModernGameRule.FREEZE_DAMAGE;
		}
		if (source == DamageSource.fall) {
			return ModernGameRule.FALL_DAMAGE;
		}
		return source.isFireDamage() ? ModernGameRule.FIRE_DAMAGE : null;
	}

	@SubscribeEvent
	public void onSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (event.entity instanceof IMob && !event.world.isRemote && !ModernGameRule.SPAWN_MONSTERS.isEnabled(event.world)) {
			event.setResult(Event.Result.DENY);
		}
	}

	/**
	 * Not during the tick of the player, because the game sends the health of the dead one after that.
	 */
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		for (Object object : MinecraftServer.getServer().getConfigurationManager().playerEntityList.toArray()) {
			EntityPlayerMP player = (EntityPlayerMP) object;
			if (player.getHealth() <= 0 && player.deathTime > 0 && !player.worldObj.getWorldInfo().isHardcoreModeEnabled()
					&& ModernGameRule.IMMEDIATE_RESPAWN.isEnabled(player.worldObj)) {
				player.playerNetServerHandler.processClientStatus(new C16PacketClientStatus(C16PacketClientStatus.EnumState.PERFORM_RESPAWN));
			}
		}
	}
}
