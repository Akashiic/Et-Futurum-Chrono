package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.compat.CompatBelowCore;
import ganymedes01.etfuturum.configuration.configs.ConfigBlocksItems;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourPowderSnow;
import ganymedes01.etfuturum.lib.Reference;
import ganymedes01.etfuturum.vibration.VibrationEvent;
import ganymedes01.etfuturum.vibration.VibrationManager;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemPowderSnowBucket extends BaseItem {

	public ItemPowderSnowBucket() {
		super("powder_snow_bucket");
		setMaxStackSize(1);
		setContainerItem(Items.bucket);
		if (ConfigBlocksItems.enablePowderSnow) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourPowderSnow());
		}
	}

	/**
	 * @return If there was space for the snow
	 */
	public static boolean place(World world, int x, int y, int z, EntityPlayer player) {
		if (y < CompatBelowCore.getMinY(world) || y >= world.getHeight() || !world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			return false;
		}
		if (!world.isRemote) {
			world.setBlock(x, y, z, ModBlocks.POWDER_SNOW.get(), 0, 3);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.bucket.empty_powder_snow", 1, 1);
			VibrationManager.emit(world, VibrationEvent.BLOCK_PLACE, x + 0.5D, y + 0.5D, z + 0.5D, player, ModBlocks.POWDER_SNOW.get());
		}
		return true;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (!world.getBlock(x, y, z).isReplaceable(world, x, y, z)) {
			ForgeDirection direction = ForgeDirection.getOrientation(side);
			x += direction.offsetX;
			y += direction.offsetY;
			z += direction.offsetZ;
		}
		if (!player.canPlayerEdit(x, y, z, side, stack) || !place(world, x, y, z, player)) {
			return false;
		}
		if (!player.capabilities.isCreativeMode) {
			player.inventory.setInventorySlotContents(player.inventory.currentItem, new ItemStack(Items.bucket));
		}
		return true;
	}
}
