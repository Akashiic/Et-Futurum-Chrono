package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.entities.EntityNewBoatWithChest;
import ganymedes01.etfuturum.entities.EntityPiglin;
import ganymedes01.etfuturum.entities.PiglinItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;

/**
 * Tells piglins when a player takes gold or looks into chests.
 */
public class PiglinEventHandler {

	public static final PiglinEventHandler INSTANCE = new PiglinEventHandler();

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
		if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.useBlock == Event.Result.DENY) {
			return;
		}
		EntityPlayer player = event.entityPlayer;
		Block block = event.world.getBlock(event.x, event.y, event.z);
		boolean usesItem = player.isSneaking() && player.getHeldItem() != null;
		if (!usesItem && PiglinItems.isContainer(block) && !isBlocked(event.world, block, event.x, event.y, event.z)) {
			EntityPiglin.angerNearby(player, true);
		}
	}

	private static boolean isBlocked(World world, Block block, int x, int y, int z) {
		return block instanceof BlockChest && world.isSideSolid(x, y + 1, z, ForgeDirection.DOWN);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public void onOpenEntity(EntityInteractEvent event) {
		if (!event.entityPlayer.worldObj.isRemote && (event.target instanceof EntityMinecartChest || event.target instanceof EntityNewBoatWithChest && event.entityPlayer.isSneaking())) {
			EntityPiglin.angerNearby(event.entityPlayer, true);
		}
	}
}
