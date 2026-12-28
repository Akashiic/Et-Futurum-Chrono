package ganymedes01.etfuturum.core.handlers;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.blocks.BlockCopperDoor;
import ganymedes01.etfuturum.blocks.IDegradable;
import ganymedes01.etfuturum.configuration.configs.ConfigMixins;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.spectator.SpectatorMode;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemRedstone;
import net.minecraft.item.ItemReed;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.UseHoeEvent;

/**
 * What hoes, axes and honeycombs do to blocks in the newest version (BlockTransformers there). The shovel is in ServerEventHandler.
 */
public class ModernToolUse {

	private static final int COARSE = 1;
	private static final int PODZOL = 2;
	private static final int UPPER_DOOR = 8;

	@SubscribeEvent(priority = EventPriority.LOW)
	public void onUse(PlayerInteractEvent event) {
		EntityPlayer player = event.entityPlayer;
		ItemStack held = player.getHeldItem();
		if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || held == null || SpectatorMode.isSpectator(player)
				|| !player.canPlayerEdit(event.x, event.y, event.z, event.face, held)) {
			return;
		}
		if (player.isSneaking() && changeCopper(event, player) || held.getItem() instanceof ItemHoe && till(event, player, held)) {
			player.swingItem();
			if (!event.world.isRemote) { //The server isn't told about the click if it is canceled for the client
				event.setCanceled(true);
			}
		}
	}

	/**
	 * Some blocks take every click, except with an item that places a block.
	 */
	public static boolean isNoBlock(ItemStack held) {
		return held == null || !(held.getItem() instanceof ItemBlock || held.getItem() instanceof ItemReed || held.getItem() instanceof ItemRedstone
				|| held.getItem() instanceof ItemSign || held.getItem() instanceof ItemSkull);
	}

	/**
	 * The game doesn't tell a block when a sneaking player clicks on it with an item.
	 */
	private static boolean changeCopper(PlayerInteractEvent event, EntityPlayer player) {
		World world = event.world;
		Block block = world.getBlock(event.x, event.y, event.z);
		if (!(block instanceof IDegradable copper)) {
			return false;
		}
		int y = event.y;
		if (block instanceof BlockCopperDoor && world.getBlockMetadata(event.x, y, event.z) < UPPER_DOOR) {
			y++;
		}
		return copper.tryWaxOnWaxOff(world, event.x, y, event.z, player);
	}

	private static boolean till(PlayerInteractEvent event, EntityPlayer player, ItemStack hoe) {
		World world = event.world;
		int x = event.x;
		int y = event.y;
		int z = event.z;
		Block block = world.getBlock(x, y, z);
		boolean rooted = block == ModBlocks.ROOTED_DIRT.get();
		Block result;
		if (rooted || block == ModBlocks.COARSE_DIRT.get() || block == Blocks.dirt && world.getBlockMetadata(x, y, z) == COARSE) {
			result = Blocks.dirt;
		} else if (block == ModBlocks.GRASS_PATH.get()) {
			result = Blocks.farmland;
		} else {
			return false;
		}
		if (!rooted && (event.face == 0 || world.getBlock(x, y + 1, z).getMaterial() != Material.air)) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlock(x, y, z, result);
			if (rooted && ModBlocks.HANGING_ROOTS.isEnabled()) {
				ForgeDirection side = ForgeDirection.getOrientation(event.face);
				dropRoots(world, x + side.offsetX, y + side.offsetY, z + side.offsetZ);
			}
			if (ConfigMixins.hoeTilling) {
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.hoe.till", 1, 1);
			} else {
				world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, result.stepSound.getStepResourcePath(), 1, 0.8F);
			}
			hoe.damageItem(1, player);
		}
		return true;
	}

	private static void dropRoots(World world, int x, int y, int z) {
		EntityItem item = new EntityItem(world, x + 0.5D, y + 0.25D, z + 0.5D, ModBlocks.HANGING_ROOTS.newItemStack());
		item.delayBeforeCanPickup = 10;
		world.spawnEntityInWorld(item);
	}

	@SubscribeEvent
	public void onHoe(UseHoeEvent event) {
		if (event.world.getBlock(event.x, event.y, event.z) == Blocks.dirt && event.world.getBlockMetadata(event.x, event.y, event.z) == PODZOL) {
			event.setCanceled(true);
		}
	}
}
