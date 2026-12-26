package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import ganymedes01.etfuturum.entities.EntityNewBoatWithChest;
import ganymedes01.etfuturum.entities.EntityPiglin;
import ganymedes01.etfuturum.entities.PiglinItems;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Tells piglins when a player takes gold or looks into chests.
 */
public class PiglinEventHandler {

	public static final PiglinEventHandler INSTANCE = new PiglinEventHandler();

	/** What has to be checked at the end of the tick, when the player has done it. */
	private final List<Runnable> pending = new ArrayList<>();

	private PiglinEventHandler() {
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onBreak(BlockEvent.BreakEvent event) {
		if (event.getPlayer() != null && !event.world.isRemote && PiglinItems.isGuarded(event.block, event.blockMetadata)) {
			EntityPiglin.angerNearby(event.getPlayer(), false);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onOpenBlock(PlayerInteractEvent event) {
		if (!event.world.isRemote && event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && event.useBlock != Event.Result.DENY
				&& PiglinItems.isContainer(event.world.getBlock(event.x, event.y, event.z))) {
			expectOpening(event.entityPlayer);
		}
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onOpenEntity(EntityInteractEvent event) {
		if (!event.entityPlayer.worldObj.isRemote && (event.target instanceof EntityMinecartChest || event.target instanceof EntityNewBoatWithChest)) {
			expectOpening(event.entityPlayer);
		}
	}

	/**
	 * Something can be in the way of the lid, so they only get angry if it is really open afterwards.
	 */
	private void expectOpening(EntityPlayer player) {
		Container oldContainer = player.openContainer;
		pending.add(() -> {
			if (player.openContainer != oldContainer && player.openContainer != player.inventoryContainer) {
				EntityPiglin.angerNearby(player, true);
			}
		});
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onAttack(AttackEntityEvent event) {
		if (!event.entityPlayer.worldObj.isRemote && (event.target instanceof EntityMinecartContainer || event.target instanceof EntityNewBoatWithChest)) {
			pending.add(() -> {
				if (event.target.isDead) {
					EntityPiglin.angerNearby(event.entityPlayer, true);
				}
			});
		}
	}

	@SubscribeEvent
	public void onTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END && !pending.isEmpty()) {
			pending.forEach(Runnable::run);
			pending.clear();
		}
	}
}
