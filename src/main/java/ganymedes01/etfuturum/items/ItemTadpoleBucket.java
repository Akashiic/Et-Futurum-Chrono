package ganymedes01.etfuturum.items;

import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.configuration.configs.ConfigEntities;
import ganymedes01.etfuturum.dispenser.DispenserBehaviourTadpoleBucket;
import ganymedes01.etfuturum.entities.EntityTadpole;
import ganymedes01.etfuturum.lib.Reference;
import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemTadpoleBucket extends ItemBucket {

	public ItemTadpoleBucket() {
		super(Blocks.flowing_water);
		setUnlocalizedName(Reference.MOD_ID + ".tadpole_bucket");
		setTextureName("tadpole_bucket");
		setContainerItem(Items.bucket);
		setCreativeTab(EtFuturum.creativeTabItems);
		if (ConfigEntities.enableFrogs) {
			BlockDispenser.dispenseBehaviorRegistry.putObject(this, new DispenserBehaviourTadpoleBucket());
		}
	}

	/**
	 * @return If there was space for the water
	 */
	public boolean empty(World world, int x, int y, int z, ItemStack stack) {
		if (y < 0 || y >= world.getHeight() || !tryPlaceContainedLiquid(world, x, y, z)) {
			return false;
		}
		if (!world.isRemote) {
			EntityTadpole.release(world, x + 0.5D, y, z + 0.5D, stack);
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, Reference.MCAssetVer + ":item.bucket.empty_tadpole", 1, 1);
		}
		return true;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		MovingObjectPosition hit = getMovingObjectPositionFromPlayer(world, player, false);
		if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || !world.canMineBlock(player, hit.blockX, hit.blockY, hit.blockZ)) {
			return stack;
		}
		ForgeDirection side = ForgeDirection.getOrientation(hit.sideHit);
		int x = hit.blockX + side.offsetX;
		int y = hit.blockY + side.offsetY;
		int z = hit.blockZ + side.offsetZ;
		if (!player.canPlayerEdit(x, y, z, hit.sideHit, stack) || !empty(world, x, y, z, stack)) {
			return stack;
		}
		return player.capabilities.isCreativeMode ? stack : new ItemStack(Items.bucket);
	}
}
